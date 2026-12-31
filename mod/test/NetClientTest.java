package cnetc;

import arc.*;
import arc.util.*;
import create.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.mod.Mod;

import static mindustry.Vars.*;

/** 联机测试（客户端）：自动加入本机服务器并打印动力网络状态 */
public class NetClientTest extends Mod{
    int boot, tick;

    public NetClientTest(){
        Events.run(Trigger.update, () -> {
            if(clientLoaded && boot >= 0 && ++boot == 60){
                Core.settings.put("name", "tester");
                player.name = "tester";
                ui.join.connect("localhost", 6567);
                boot = -1;
            }
            if(boot < 0 && net.client() && state.isGame() && world.build(27, 29) != null){
                if(++tick == 600){
                    StringBuilder s = new StringBuilder();
                    for(int[] p : new int[][]{{22, 28}, {23, 29}, {25, 29}, {27, 29}}){
                        Building b = world.build(p[0], p[1]);
                        s.append(b.block.name + "=" + (int)((Kinetics.Node)b).state().rpm()).append(';');
                    }
                    Log.info("[NET] CLIENT @", s);
                    Core.app.exit();
                }
            }
        });
    }
}
