package create;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import mindustry.world.blocks.power.PowerGenerator;

/** 交流发电机：把旋转动力转换为像素工厂电力 */
public class AlternatorBlock extends PowerGenerator{
    public float impact = 16f;
    public TextureRegion spinRegion;

    public AlternatorBlock(String name){
        super(name);
        //32 RPM 时每帧 5 单位（300/秒）
        powerProduction = 5f;
    }

    @Override
    public void load(){
        super.load();
        spinRegion = Core.atlas.find(name + "-spin");
    }

    @Override
    public TextureRegion[] icons(){
        return new TextureRegion[]{region, spinRegion};
    }

    @Override
    public void setBars(){
        super.setBars();
        KineticUI.bars(this);
    }

    public class AlternatorBuild extends GeneratorBuild implements Kinetics.Node{
        public final Kinetics.State kstate = new Kinetics.State();

        @Override public Kinetics.State state(){ return kstate; }
        @Override public Kinetics.Kind kind(){ return Kinetics.Kind.machine; }
        @Override public float impact(){ return impact; }

        @Override
        public void updateTile(){
            KineticUI.spin(kstate);
            productionEfficiency = enabled ? Math.abs(kstate.rpm()) / 32f : 0f;
        }

        @Override
        public void draw(){
            Draw.rect(region, x, y);
            Draw.rect(spinRegion, x, y, kstate.angle);
            KineticUI.warning(this);
        }
    }
}
