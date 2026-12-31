package create;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.ui.Styles;
import mindustry.world.Block;

/** 传动杆、齿轮、齿轮箱、离合器、反转齿轮箱、转速控制器、应力表 */
public class TransmissionBlock extends Block{
    public Kinetics.Kind kind;
    public TextureRegion spinRegion, onRegion;
    public TextureRegion[] frames;
    static final int[] speeds = {16, 32, 64, 128, 256};

    public TransmissionBlock(String name, Kinetics.Kind kind){
        super(name);
        this.kind = kind;
        update = true;
        solid = true;
        destructible = true;
        rotate = kind == Kinetics.Kind.shaft || kind == Kinetics.Kind.clutch || kind == Kinetics.Kind.gearshift || kind == Kinetics.Kind.controller;
        rotateDraw = rotate;
        drawArrow = rotate && kind != Kinetics.Kind.shaft;

        if(kind == Kinetics.Kind.clutch || kind == Kinetics.Kind.gearshift){
            configurable = true;
            saveConfig = false;
            config(Boolean.class, (TransmissionBuild b, Boolean v) -> b.on = v);
        }
        if(kind == Kinetics.Kind.controller){
            configurable = true;
            saveConfig = true;
            config(Integer.class, (TransmissionBuild b, Integer v) -> b.target = Mathf.clamp(v, 1, 256));
        }
    }

    @Override
    public void load(){
        super.load();
        spinRegion = Core.atlas.find(name + "-spin");
        onRegion = Core.atlas.find(name + "-on");
        if(kind == Kinetics.Kind.shaft){
            frames = new TextureRegion[4];
            for(int i = 0; i < 4; i++) frames[i] = Core.atlas.find(name + "-frame" + i);
        }
    }

    @Override
    protected TextureRegion[] icons(){
        return kind == Kinetics.Kind.cog || kind == Kinetics.Kind.largeCog || kind == Kinetics.Kind.gearbox
            ? new TextureRegion[]{region, spinRegion} : new TextureRegion[]{region};
    }

    @Override
    public void setBars(){
        super.setBars();
        KineticUI.bars(this);
    }

    public class TransmissionBuild extends Building implements Kinetics.Node{
        public final Kinetics.State kstate = new Kinetics.State();
        public boolean on;
        public int target = 64;

        @Override public Kinetics.State state(){ return kstate; }
        @Override public Kinetics.Kind kind(){ return TransmissionBlock.this.kind; }
        @Override public boolean toggled(){ return on; }
        @Override public float target(){ return target; }

        @Override
        public void updateTile(){
            KineticUI.spin(kstate);
        }

        @Override
        public void buildConfiguration(Table table){
            if(kind() == Kinetics.Kind.controller){
                for(int v : speeds){
                    table.button(v + " 转", Styles.flatTogglet, () -> configure(v)).size(64f, 44f).checked(t -> target == v);
                }
            }else{
                table.button(kind() == Kinetics.Kind.clutch ? "接合 / 脱开" : "正转 / 反转", Styles.flatt, () -> configure(!on)).size(160f, 44f);
            }
        }

        @Override
        public Object config(){
            if(kind() == Kinetics.Kind.controller) return target;
            return kind() == Kinetics.Kind.clutch || kind() == Kinetics.Kind.gearshift ? (Object)on : null;
        }

        @Override
        public void draw(){
            float deg = kstate.angle;
            if(kind() == Kinetics.Kind.shaft){
                Draw.rect(region, x, y, rotdeg());
                int f = (int)Mathf.mod(deg / 15f, 4f);
                Draw.rect(frames[f], x, y, rotdeg());
            }else if(kind() == Kinetics.Kind.cog || kind() == Kinetics.Kind.largeCog){
                Draw.rect(region, x, y);
                Draw.z(kind() == Kinetics.Kind.largeCog ? Layer.block + 0.11f : Layer.block + 0.1f);
                //按棋盘格错开半个齿距，让齿轮看起来正确啮合
                float offset = kind() == Kinetics.Kind.cog && ((tile.x + tile.y) & 1) == 1 ? 22.5f : 0f;
                Draw.rect(spinRegion, x, y, deg + offset);
                Draw.z(Layer.block);
            }else if(block.name.endsWith("stressometer")){
                Draw.rect(region, x, y);
                Kinetics.Network n = kstate.net;
                float load = n == null || n.capacity <= 0 ? 0f : Mathf.clamp(n.stress / n.capacity);
                Draw.rect(spinRegion, x, y, 120f - load * 240f);
            }else if(kind() == Kinetics.Kind.gearbox){
                Draw.rect(region, x, y);
                Draw.rect(spinRegion, x, y, deg);
            }else{
                Draw.rect(on && onRegion.found() ? onRegion : region, x, y, rotdeg());
            }
            KineticUI.warning(this);
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.bool(on);
            write.s(target);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            on = read.bool();
            target = read.s();
        }
    }
}
