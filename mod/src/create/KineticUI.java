package create;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.Block;

/** 动力方块共用的信息条、动画与告警绘制 */
public class KineticUI{

    public static <T extends Building> void bars(Block block){
        block.addBar("create-rpm", (Building b) -> {
            Kinetics.State s = ((Kinetics.Node)b).state();
            return new Bar(
                () -> Core.bundle.format("bar.create-rpm", Mathf.round(Math.abs(s.rpm()))),
                () -> Pal.accent,
                () -> Math.abs(s.rpm()) / Kinetics.maxRPM);
        });
        block.addBar("create-stress", (Building b) -> {
            Kinetics.State s = ((Kinetics.Node)b).state();
            return new Bar(
                () -> s.net == null ? Core.bundle.get("bar.create-idle") :
                    s.net.jammed ? Core.bundle.get("bar.create-jammed") :
                    s.net.overstressed() ? Core.bundle.format("bar.create-over", (int)s.net.stress, (int)s.net.capacity) :
                    Core.bundle.format("bar.create-stress", (int)s.net.stress, (int)s.net.capacity),
                () -> s.net != null && s.net.stopped() ? Pal.remove : Pal.heal,
                () -> s.net == null || s.net.capacity <= 0 ? 0f : Mathf.clamp(s.net.stress / s.net.capacity));
        });
    }

    /** 推进旋转角度。RPM × 0.1 = 每帧角度 */
    public static void spin(Kinetics.State s){
        s.angle = (s.angle + s.rpm() * 0.1f * Time.delta) % 3600f;
    }

    public static void warning(Building b){
        Kinetics.State s = ((Kinetics.Node)b).state();
        if(s.net == null || !s.net.stopped()) return;
        Draw.z(Layer.blockOver + 0.5f);
        Draw.color(s.net.jammed ? Pal.accent : Pal.remove, Mathf.absin(Time.time, 6f, 0.6f) + 0.4f);
        Lines.stroke(1.2f);
        Lines.square(b.x, b.y, b.block.size * 4f - 1f);
        Draw.reset();
    }
}
