package create;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.type.Item;
import mindustry.world.Block;

import static mindustry.Vars.*;

/** 机械臂：从背后抓取物品，放到前方。转速越高越快 */
public class ArmBlock extends Block{
    public float impact = 2f;
    public TextureRegion armRegion;

    public ArmBlock(String name){
        super(name);
        update = true;
        solid = true;
        destructible = true;
        rotate = true;
        rotateDraw = false;
        unloadable = false;
    }

    @Override
    public void load(){
        super.load();
        armRegion = Core.atlas.find(name + "-arm");
    }

    @Override
    protected TextureRegion[] icons(){
        return new TextureRegion[]{region, armRegion};
    }

    @Override
    public void setBars(){
        super.setBars();
        KineticUI.bars(this);
    }

    public class ArmBuild extends Building implements Kinetics.Node{
        public final Kinetics.State kstate = new Kinetics.State();
        /** 0 在后方，1 在前方 */
        float swing;
        Item held;

        @Override public Kinetics.State state(){ return kstate; }
        @Override public Kinetics.Kind kind(){ return Kinetics.Kind.machine; }
        @Override public float impact(){ return impact; }

        @Override
        public void updateTile(){
            KineticUI.spin(kstate);
            float step = Math.abs(kstate.rpm()) / 32f / 30f * delta();
            if(step <= 0) return;

            if(held != null){
                swing = Math.min(1f, swing + step);
                Building to = front();
                if(swing >= 1f && to != null && to.team == team && to.acceptItem(this, held)){
                    to.handleItem(this, held);
                    held = null;
                }
            }else{
                swing = Math.max(0f, swing - step);
                if(swing <= 0f) grab();
            }
        }

        void grab(){
            Point2 d = Geometry.d4[rotation];
            Building from = world.build(tile.x - d.x, tile.y - d.y), to = front();
            if(from == null || to == null || from.team != team || from.items == null) return;
            for(Item item : content.items()){
                if(from.items.has(item) && to.acceptItem(this, item)){
                    from.items.remove(item, 1);
                    held = item;
                    return;
                }
            }
        }

        @Override
        public void draw(){
            Draw.rect(region, x, y);
            float angle = rotdeg() + 180f - swing * 180f;
            Draw.z(Layer.blockOver);
            Draw.rect(armRegion, x, y, angle);
            if(held != null){
                Draw.rect(held.fullIcon, x + Angles.trnsx(angle, 6f), y + Angles.trnsy(angle, 6f), 5f, 5f);
            }
            Draw.z(Layer.block);
            KineticUI.warning(this);
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(swing);
            write.s(held == null ? -1 : held.id);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            swing = read.f();
            int id = read.s();
            held = id < 0 ? null : content.item(id);
        }
    }
}
