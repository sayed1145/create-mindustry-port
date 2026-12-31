package create;

import arc.graphics.g2d.Draw;
import mindustry.world.blocks.production.Drill;

/** 由旋转驱动的机械钻头 */
public class KineticDrill extends Drill{
    public float impact = 4f;

    public KineticDrill(String name){
        super(name);
        drawMineItem = true;
    }

    @Override
    public void setBars(){
        super.setBars();
        KineticUI.bars(this);
    }

    public class KineticDrillBuild extends DrillBuild implements Kinetics.Node{
        public final Kinetics.State kstate = new Kinetics.State();

        @Override public Kinetics.State state(){ return kstate; }
        @Override public Kinetics.Kind kind(){ return Kinetics.Kind.machine; }
        @Override public float impact(){ return impact; }

        @Override
        public float efficiencyScale(){
            return Math.min(Math.abs(kstate.rpm()) / 32f, 4f);
        }

        @Override
        public void updateTile(){
            KineticUI.spin(kstate);
            super.updateTile();
        }

        @Override
        public void draw(){
            Draw.rect(region, x, y);
            Draw.rect(rotatorRegion, x, y, kstate.angle);
            Draw.rect(topRegion, x, y);
            if(dominantItem != null && drawMineItem){
                Draw.color(dominantItem.color);
                Draw.rect(itemRegion, x, y);
                Draw.color();
            }
            KineticUI.warning(this);
        }
    }
}
