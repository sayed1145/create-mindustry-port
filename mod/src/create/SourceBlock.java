package create;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Liquids;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.Tile;

import static mindustry.Vars.*;

/** 手摇曲柄、水车、风车、蒸汽引擎、电动马达 */
public class SourceBlock extends Block{
    public enum Type{ crank, waterWheel, windmill, steam, motor }

    public Type type;
    public float rpm, capacity;
    public TextureRegion spinRegion;
    static final int[] speeds = {16, 32, 64, 128, 256};

    public SourceBlock(String name, Type type){
        super(name);
        this.type = type;
        update = true;
        solid = true;
        destructible = true;
        rotateDraw = false;

        if(type == Type.crank){
            configurable = true;
            config(Boolean.class, (SourceBuild b, Boolean v) -> b.wound = 60f * 30f);
        }
        if(type == Type.motor){
            configurable = true;
            saveConfig = true;
            hasPower = true;
            consumesPower = true;
            //32 RPM 耗电 6/帧（360/秒），高于发电机同等应力的产出 5/帧，避免永动机
            consumePowerDynamic((SourceBuild b) -> b.target / 32f * 6f);
            config(Integer.class, (SourceBuild b, Integer v) -> b.target = Mathf.clamp(v, 16, 256));
        }
        if(type == Type.waterWheel){
            floating = true;
            placeableLiquid = true;
        }
    }

    @Override
    public void load(){
        super.load();
        spinRegion = Core.atlas.find(name + "-spin");
    }

    @Override
    protected TextureRegion[] icons(){
        return new TextureRegion[]{region, spinRegion};
    }

    @Override
    public void setBars(){
        super.setBars();
        KineticUI.bars(this);
    }

    /** 水车：自身占地或外圈一格内有水即可转动 */
    static boolean touchesWater(Tile origin, int size){
        if(origin == null) return false;
        int from = -(size - 1) / 2 - 1, to = size / 2 + 1;
        for(int dx = from; dx <= to; dx++){
            for(int dy = from; dy <= to; dy++){
                Tile t = world.tile(origin.x + dx, origin.y + dy);
                if(t != null && (t.floor().liquidDrop == Liquids.water)) return true;
            }
        }
        return false;
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        if(type == Type.waterWheel){
            drawPlaceText(Core.bundle.get(touchesWater(world.tile(x, y), size) ? "create.water.ok" : "create.water.none"), x, y, valid);
        }
    }

    public class SourceBuild extends Building implements Kinetics.Node{
        public final Kinetics.State kstate = new Kinetics.State();
        public float wound;
        public int target = 64;
        /** 环境系数，定期刷新 */
        float env = -1f, envTimer;

        @Override public Kinetics.State state(){ return kstate; }
        @Override public Kinetics.Kind kind(){ return Kinetics.Kind.source; }
        @Override public float capacityPerRPM(){ return capacity; }

        @Override
        public float generated(){
            if(!enabled) return 0f;
            switch(type){
                case crank: return wound > 0 ? rpm : 0f;
                case waterWheel: return env() > 0 ? rpm : 0f;
                case windmill: return Math.round(rpm * env());
                case steam: return efficiency > 0 ? rpm : 0f;
                case motor: return power != null && power.status > 0.99f ? target : 0f;
                default: return 0f;
            }
        }

        float env(){
            if(env < 0) env = measure();
            return env;
        }

        float measure(){
            if(type == Type.waterWheel) return touchesWater(tile, block.size) ? 1f : 0f;
            if(type == Type.windmill){
                //周围开阔地越多转得越快
                int open = 0, total = 0;
                int r = block.size / 2 + 2;
                for(int dx = -r; dx <= r; dx++){
                    for(int dy = -r; dy <= r; dy++){
                        Tile t = world.tile(tile.x + dx, tile.y + dy);
                        total++;
                        if(t != null && (t.build == null || t.build == this || t.build instanceof Kinetics.Node) && !t.block().isStatic()) open++;
                    }
                }
                return (float)open / total;
            }
            return 1f;
        }

        @Override
        public void updateTile(){
            if((envTimer += Time.delta) > 30f){
                envTimer = 0f;
                env = measure();
            }
            if(wound > 0) wound -= Time.delta;
            if(type == Type.steam){
                //燃料与水齐备时持续消耗
                if(efficiency > 0 && timer.get(0, 90f)) consume();
            }
            KineticUI.spin(kstate);
        }

        @Override
        public void buildConfiguration(Table table){
            if(type == Type.crank){
                table.button("摇动曲柄（30秒）", Styles.flatt, () -> configure(true)).size(200f, 48f);
            }else if(type == Type.motor){
                for(int v : speeds){
                    table.button(v + " 转", Styles.flatTogglet, () -> configure(v)).size(64f, 44f).checked(t -> target == v);
                }
            }
        }

        @Override
        public Object config(){
            return type == Type.motor ? (Object)target : null;
        }

        @Override
        public void draw(){
            Draw.rect(region, x, y);
            Draw.z(Layer.block + 0.12f);
            Draw.rect(spinRegion, x, y, kstate.angle);
            Draw.z(Layer.block);
            KineticUI.warning(this);
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(wound);
            write.s(target);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            wound = read.f();
            target = read.s();
        }
    }
}
