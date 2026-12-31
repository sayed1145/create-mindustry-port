package cnet;

import arc.*;
import arc.util.*;
import create.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.mod.Plugin;
import mindustry.world.*;
import mindustry.world.blocks.environment.Floor;

import static mindustry.Vars.*;

/** 联机测试（服务端）：开图、开服，定时打印动力网络状态 */
public class NetServerTest extends Plugin{
    int tick = -1;

    @Override
    public void init(){
        Events.on(ServerLoadEvent.class, e -> Core.app.post(() -> {
            world.loadGenerator(60, 60, tiles -> {
                for(int i = 0; i < 3600; i++){
                    Tile t = new Tile(i % 60, i / 60);
                    tiles.set(t.x, t.y, t);
                    t.setFloor((Floor)(t.y == 27 ? Blocks.water : Blocks.stone));
                }
            });
            state.rules = new Rules();
            state.rules.canGameOver = false;
            logic.play();
            put(5, 5, Blocks.coreShard, 0);
            put(20, 28, CBlocks.waterWheel, 0);
            put(22, 28, CBlocks.largeCogwheel, 0);
            put(23, 29, CBlocks.cogwheel, 0);
            put(24, 29, CBlocks.speedController, 0);
            put(25, 29, CBlocks.shaft, 0);
            put(26, 29, CBlocks.gearshift, 0);
            put(27, 29, CBlocks.shaft, 0);
            world.build(24, 29).configureAny(64);
            try{
                net.host(6567);
                Log.info("[NET] hosting");
            }catch(Exception ex){
                Log.err(ex);
            }
            tick = 0;
        }));
        Events.on(PlayerJoin.class, e -> {
            Log.info("[NET] joined @", e.player.name);
            tick = 1;
        });
        Events.run(Trigger.update, () -> {
            if(tick <= 0) return;
            tick++;
            //玩家进入后再改配置，验证运行期同步
            if(tick == 200) world.build(26, 29).configureAny(true);
            if(tick == 500) Log.info("[NET] SERVER @", describe());
        });
    }

    static void put(int x, int y, Block b, int rot){
        world.tile(x, y).setBlock(b, Team.sharded, rot);
    }

    static String describe(){
        StringBuilder s = new StringBuilder();
        for(int[] p : new int[][]{{22, 28}, {23, 29}, {25, 29}, {27, 29}}){
            Building b = world.build(p[0], p[1]);
            s.append(b == null ? "none" : b.block.name + "=" + (int)((Kinetics.Node)b).state().rpm()).append(';');
        }
        return s.toString();
    }
}
