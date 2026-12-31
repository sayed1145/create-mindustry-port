package create;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.meta.Stat;

/** 由旋转驱动、按投入材料自动匹配配方的工作机械 */
public class KineticCrafter extends Block{
    public enum Anim{ rotate, press, shake }

    public static class Recipe{
        final ItemStack[] in, out;
        final float time;

        public Recipe(float time, ItemStack[] in, ItemStack[] out){
            this.time = time;
            this.in = in;
            this.out = out;
        }
    }

    public final Seq<Recipe> recipes = new Seq<>();
    public float impact = 4f;
    public Anim anim = Anim.rotate;
    public Liquid liquid;
    public float liquidUse;
    public Effect craftEffect = Fx.smeltsmoke;
    public TextureRegion topRegion;

    public KineticCrafter(String name){
        super(name);
        update = true;
        solid = true;
        destructible = true;
        hasItems = true;
        itemCapacity = 20;
        rotateDraw = false;
    }

    public void recipe(float time, ItemStack[] in, ItemStack[] out){
        recipes.add(new Recipe(time, in, out));
    }

    @Override
    public void init(){
        if(liquid != null){
            hasLiquids = true;
            outputsLiquid = false;
            liquidCapacity = 40f;
        }
        super.init();
    }

    @Override
    public void load(){
        super.load();
        topRegion = Core.atlas.find(name + "-top");
    }

    @Override
    protected TextureRegion[] icons(){
        return new TextureRegion[]{region, topRegion};
    }

    @Override
    public void setBars(){
        super.setBars();
        KineticUI.bars(this);
    }

    @Override
    public void setStats(){
        super.setStats();
        if(recipes.isEmpty()) return;
        stats.add(Stat.output, (Table table) -> {
            table.row();
            for(Recipe r : recipes){
                table.table(Styles.grayPanel, t -> {
                    t.left().defaults().padRight(4f);
                    for(ItemStack s : r.in) t.add(stack(s));
                    t.image(mindustry.gen.Icon.right).size(20f).padRight(6f);
                    for(ItemStack s : r.out) t.add(stack(s));
                    t.add(Core.bundle.format("create.recipe.time", arc.util.Strings.autoFixed(r.time / 60f, 1))).padLeft(10f);
                }).growX().left().pad(3f).margin(6f);
                table.row();
            }
        });
    }

    private static Table stack(ItemStack s){
        Table t = new Table();
        t.image(s.item.uiIcon).size(24f).padRight(3f);
        t.add(s.amount + " " + s.item.localizedName);
        return t;
    }

    public class KineticBuild extends Building implements Kinetics.Node{
        public final Kinetics.State kstate = new Kinetics.State();
        public float progress;
        public Recipe current;

        @Override public Kinetics.State state(){ return kstate; }
        @Override public Kinetics.Kind kind(){ return Kinetics.Kind.machine; }
        @Override public float impact(){ return impact; }

        /** 32 RPM 为标准速度，最高 4 倍 */
        @Override
        public float efficiencyScale(){
            return Math.min(Math.abs(kstate.rpm()) / 32f, 4f);
        }

        Recipe match(){
            for(Recipe r : recipes){
                if(items.has(r.in) && hasRoom(r)) return r;
            }
            return null;
        }

        boolean hasRoom(Recipe r){
            for(ItemStack s : r.out){
                if(items.get(s.item) + s.amount > itemCapacity) return false;
            }
            return true;
        }

        @Override
        public boolean shouldConsume(){
            return enabled && current != null;
        }

        @Override
        public void updateTile(){
            KineticUI.spin(kstate);

            if(current == null || !items.has(current.in) || !hasRoom(current)){
                Recipe next = match();
                if(next != current) progress = 0f;
                current = next;
            }

            if(current != null && efficiency > 0){
                boolean wet = liquid == null || liquids.get(liquid) > 0.1f;
                if(wet){
                    progress += edelta() / current.time;
                    if(liquid != null) liquids.remove(liquid, Math.min(liquidUse * edelta(), liquids.get(liquid)));
                }
                if(progress >= 1f){
                    progress = 0f;
                    for(ItemStack s : current.in) items.remove(s.item, s.amount);
                    for(ItemStack s : current.out){
                        for(int i = 0; i < s.amount; i++) offload(s.item);
                    }
                    craftEffect.at(x, y);
                }
            }

            if(timer(timerDump, dumpTime)){
                for(Recipe r : recipes){
                    for(ItemStack s : r.out) dump(s.item);
                }
            }
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            for(Recipe r : recipes){
                for(ItemStack s : r.in){
                    if(s.item == item) return items.get(item) < Math.min(itemCapacity, s.amount * 4);
                }
            }
            return false;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid l){
            return l == liquid && liquids.get(l) < liquidCapacity;
        }

        @Override
        public boolean canDump(Building to, Item item){
            //不把原料吐出去
            for(Recipe r : recipes){
                for(ItemStack s : r.in) if(s.item == item) return false;
            }
            return true;
        }

        @Override
        public void draw(){
            Draw.rect(region, x, y);
            Draw.z(Layer.block + 0.05f);
            float a = kstate.angle;
            if(anim == Anim.rotate){
                Draw.rect(topRegion, x, y, a);
            }else if(anim == Anim.press){
                float s = current != null && efficiency > 0 ? 1f - 0.25f * Mathf.pow(Mathf.sin(progress * Mathf.pi), 4f) : 1f;
                Draw.rect(topRegion, x, y, topRegion.width * topRegion.scl() * s, topRegion.height * topRegion.scl() * s);
            }else{
                float o = current != null && efficiency > 0 ? Mathf.sinDeg(a * 4f) * 0.8f : 0f;
                Draw.rect(topRegion, x + o, y);
            }
            Draw.z(Layer.block);
            KineticUI.warning(this);
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(progress);
            write.s(current == null ? -1 : recipes.indexOf(current, true));
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            progress = read.f();
            int i = read.s();
            current = i < 0 || i >= recipes.size ? null : recipes.get(i);
        }
    }
}
