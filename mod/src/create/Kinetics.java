package create;

import arc.Events;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.Seq;
import mindustry.game.EventType.Trigger;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.gen.Building;
import mindustry.gen.Groups;

import static mindustry.Vars.*;

/**
 * 旋转动力网络（对应 Create 的 Kinetic Network）。
 * 每隔几帧按世界状态整体重算一次：结果只取决于已同步的建筑状态，联机时各端一致。
 */
public class Kinetics{
    public static final float maxRPM = 256f;
    private static final int interval = 6;

    /** 传动部件种类 */
    public enum Kind{ shaft, cog, largeCog, gearbox, clutch, gearshift, controller, source, machine }

    public static class Network{
        public float capacity, stress;
        public boolean jammed;

        public boolean overstressed(){ return stress > capacity + 0.01f; }
        public boolean stopped(){ return jammed || overstressed(); }
    }

    /** 每个动力建筑持有的运行状态 */
    public static class State{
        public float speed;
        public float angle;
        public Network net;
        /** 动力源对外啮合齿轮时使用的棋盘格参照 */
        int parity;
        boolean visited;

        public float rpm(){ return net == null || net.stopped() ? 0f : speed; }
    }

    public interface Node{
        State state();
        Kind kind();
        /** 当前作为动力源输出的转速，0 表示不是动力源 */
        default float generated(){ return 0f; }
        /** 每 1 RPM 提供的应力容量 */
        default float capacityPerRPM(){ return 0f; }
        /** 每 1 RPM 消耗的应力 */
        default float impact(){ return 0f; }
        /** 离合器脱开 / 齿轮箱反转 */
        default boolean toggled(){ return false; }
        /** 转速控制器的目标转速 */
        default float target(){ return 32f; }
        default Building self(){ return (Building)this; }
    }

    private static final Seq<Node> nodes = new Seq<>(), queue = new Seq<>();
    private static int timer = 0;

    public static void load(){
        Events.run(Trigger.update, () -> {
            if(!state.isGame() || state.isPaused()) return;
            if(timer++ % interval == 0) rebuild();
        });
        Events.on(WorldLoadEvent.class, e -> timer = 0);
    }

    public static void rebuild(){
        nodes.clear();
        for(Building b : Groups.build){
            if(b instanceof Node){
                Node n = (Node)b;
                State s = n.state();
                s.visited = false;
                s.speed = 0f;
                s.net = null;
                nodes.add(n);
            }
        }

        //最快的动力源决定网络转速
        Seq<Node> sources = nodes.select(n -> n.generated() != 0f);
        sources.sort((a, b) -> {
            int c = Float.compare(Math.abs(b.generated()), Math.abs(a.generated()));
            return c != 0 ? c : Integer.compare(a.self().pos(), b.self().pos());
        });

        for(Node root : sources){
            if(root.state().visited) continue;
            solve(root);
        }
    }

    private static void solve(Node root){
        Network net = new Network();
        queue.clear();
        visit(root, root.generated(), net);
        root.state().parity = (root.self().tile.x + root.self().tile.y + 1) & 1;

        for(int i = 0; i < queue.size; i++){
            Node node = queue.get(i);
            State s = node.state();

            net.capacity += node.capacityPerRPM() * Math.abs(node.generated());
            net.stress += node.impact() * Math.abs(s.speed);

            //工作机械是传动末端，不再向外传递
            if(node.kind() == Kind.machine) continue;

            Building b = node.self();

            for(Building other : b.proximity){
                if(other instanceof Node && other.team == b.team){
                    link(node, (Node)other, false, net);
                }
            }

            //大小齿轮沿对角线啮合
            if(node.kind() == Kind.cog || node.kind() == Kind.largeCog){
                for(Point2 p : Geometry.d8edge){
                    Building other = world.build(b.tile.x + p.x, b.tile.y + p.y);
                    if(other instanceof Node && other.team == b.team){
                        link(node, (Node)other, true, net);
                    }
                }
            }
        }
    }

    private static void link(Node from, Node to, boolean diagonal, Network net){
        float speed = from.state().speed;
        float out;

        if(diagonal){
            if(from.kind() == Kind.cog && to.kind() == Kind.largeCog) out = -speed / 2f;
            else if(from.kind() == Kind.largeCog && to.kind() == Kind.cog) out = -speed * 2f;
            else return;
        }else{
            boolean fc = from.kind() == Kind.cog || from.kind() == Kind.largeCog;
            boolean tc = to.kind() == Kind.cog || to.kind() == Kind.largeCog;

            if(fc && tc){
                if(from.kind() != to.kind()) return;
                out = -speed;
            }else{
                if(!portOpen(from, to) || !portOpen(to, from)) return;
                out = speed;

                //多格动力源侧面并排的齿轮需要按棋盘格交替方向，否则它们彼此啮合时会互相冲突
                if(from.kind() == Kind.source && tc){
                    Building t = to.self();
                    if(((t.tile.x + t.tile.y) & 1) != from.state().parity) out = -speed;
                }

                if(isFront(from, to)){
                    if(from.kind() == Kind.clutch && from.toggled()) return;
                    if(from.kind() == Kind.gearshift && from.toggled()) out = -out;
                    if(from.kind() == Kind.controller) out = Math.signum(speed) * from.target();
                }else if(isFront(to, from)){
                    if(to.kind() == Kind.clutch && to.toggled()) return;
                    if(to.kind() == Kind.gearshift && to.toggled()) out = -out;
                    //控制器只能单向调速：从输出端反向接入时不传动
                    if(to.kind() == Kind.controller) return;
                }
            }
        }

        State s = to.state();
        if(!s.visited){
            visit(to, out, net);
            s.parity = (from.self().tile.x + from.self().tile.y) & 1;
        }else if(s.net == net && to.kind() != Kind.machine && to.kind() != Kind.source && !Mathf.equal(s.speed, out, 0.01f)){
            //同一部件被要求以两种转速旋转
            net.jammed = true;
        }
    }

    private static void visit(Node node, float speed, Network net){
        State s = node.state();
        s.visited = true;
        s.speed = speed;
        s.net = net;
        if(Math.abs(speed) > maxRPM + 0.01f) net.jammed = true;
        queue.add(node);
    }

    private static boolean axial(Kind k){
        return k == Kind.shaft || k == Kind.clutch || k == Kind.gearshift || k == Kind.controller;
    }

    /** 轴向部件只在前后两面接受传动 */
    private static boolean portOpen(Node self, Node other){
        if(!axial(self.kind())) return true;
        return isFront(self, other) || isBack(self, other);
    }

    private static boolean isFront(Node self, Node other){
        if(!axial(self.kind())) return false;
        Building b = self.self();
        Point2 d = Geometry.d4[b.rotation];
        return world.build(b.tile.x + d.x, b.tile.y + d.y) == other.self();
    }

    private static boolean isBack(Node self, Node other){
        Building b = self.self();
        Point2 d = Geometry.d4[b.rotation];
        return world.build(b.tile.x - d.x, b.tile.y - d.y) == other.self();
    }
}
