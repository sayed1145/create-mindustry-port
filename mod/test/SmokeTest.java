package ctest;

import arc.*;
import arc.util.*;
import create.*;
import mindustry.content.*;
import mindustry.core.GameState.State;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.io.SaveIO;
import mindustry.mod.Plugin;
import mindustry.type.*;
import mindustry.world.*;

import static mindustry.Vars.*;

/** 无头服务端冒烟测试：摆放建筑、运行游戏帧、检查结果 */
public class SmokeTest extends Plugin{
    int tick = -1, failed = 0, passed = 0;

    @Override
    public void init(){
        Events.on(ServerLoadEvent.class, e -> Core.app.post(this::setup));
        Events.run(Trigger.update, () -> {
            if(tick < 0) return;
            try{ step(); }catch(Throwable t){ Log.err(t); System.exit(2); }
        });
    }

    Building put(int x, int y, Block b, int rot){
        world.tile(x, y).setBlock(b, Team.sharded, rot);
        return world.build(x, y);
    }

    static float rpm(Building b){ return ((Kinetics.Node)b).state().speed; }
    static Kinetics.Network net(Building b){ return ((Kinetics.Node)b).state().net; }

    void check(String name, boolean ok, Object info){
        if(ok) passed++; else failed++;
        Log.info("[TEST] @ @ (@)", ok ? "PASS" : "FAIL", name, info);
    }

    Building crank, sh, mill, cogA, cogB, big, small, press1, press2, crank2, cogO, wheel, mixer, clutchB, after,
        fan, src, alt, drillB, arm, chestTo, ctrlOut, ctrl, rowWheel, shifted, jam, loopA, motorAlt, farm, cannon, windm, steam, dep;

    void setup(){
        world.loadGenerator(100, 100, tiles -> {
            for(int i = 0; i < 100 * 100; i++){
                Tile t = new Tile(i % 100, i / 100);
                tiles.set(t.x, t.y, t);
                t.setFloor((mindustry.world.blocks.environment.Floor)Blocks.stone);
                //水车水域
                if(t.x >= 9 && t.x <= 12 && t.y == 32) t.setFloor((mindustry.world.blocks.environment.Floor)Blocks.water);
                if(t.x >= 70 && t.x <= 71 && t.y >= 10 && t.y <= 11) t.setOverlay(Blocks.oreCopper);
            }
        });
        state.rules = new Rules();
        state.rules.canGameOver = false;
        logic.play();

        //A 曲柄 → 传动杆 → 石磨
        crank = put(5, 5, CBlocks.handCrank, 0);
        sh = put(6, 5, CBlocks.shaft, 0);
        mill = put(7, 5, CBlocks.millstone, 0);
        crank.configureAny(true);
        for(int i = 0; i < 4; i++) mill.handleItem(mill, Items.scrap);

        //B 齿轮啮合与大小齿轮变速
        crank2 = put(20, 5, CBlocks.handCrank, 0);
        cogA = put(21, 5, CBlocks.cogwheel, 0);
        cogB = put(22, 5, CBlocks.cogwheel, 0);
        big = put(23, 6, CBlocks.largeCogwheel, 0);
        small = put(24, 7, CBlocks.cogwheel, 0);
        crank2.configureAny(true);

        //C 过载
        Building c3 = put(40, 5, CBlocks.handCrank, 0);
        cogO = put(41, 5, CBlocks.cogwheel, 0);
        press1 = put(41, 6, CBlocks.press, 0);
        press2 = put(41, 3, CBlocks.press, 0);
        c3.configureAny(true);

        //D 水车 → 搅拌器
        wheel = put(10, 30, CBlocks.waterWheel, 0);
        Building s2 = put(10, 29, CBlocks.cogwheel, 0);
        put(12, 30, CBlocks.cogwheel, 0);
        mixer = put(13, 30, CBlocks.mixer, 0);
        for(int i = 0; i < 4; i++) mixer.handleItem(mixer, Items.lead);
        for(int i = 0; i < 8; i++) mixer.handleItem(mixer, Items.sand);

        //E 离合器
        Building c4 = put(5, 50, CBlocks.handCrank, 0);
        clutchB = put(6, 50, CBlocks.clutch, 0);
        after = put(7, 50, CBlocks.shaft, 0);
        c4.configureAny(true);
        clutchB.configureAny(true);

        //F 蒸汽引擎 → 齿轮链 → 鼓风机 / 机械臂 / 钻头 / 收割机
        steam = put(60, 10, CBlocks.steamEngine, 0);
        for(int x = 62; x <= 80; x++) put(x, 9 + 0, CBlocks.cogwheel, 0);
        put(61, 9, CBlocks.cogwheel, 0);
        fan = put(64, 8, CBlocks.encasedFan, 0);
        drillB = put(70, 10, CBlocks.drill, 0);
        farm = put(74, 10, CBlocks.harvester, 0);
        for(int i = 0; i < 5; i++) steam.handleItem(steam, Items.coal);
        steam.liquids.add(Liquids.water, 60f);
        fan.liquids.add(Liquids.water, 40f);
        farm.liquids.add(Liquids.water, 40f);
        for(int i = 0; i < 2; i++) fan.handleItem(fan, CItems.crushedCopper);

        //G 转速控制器 + 交流发电机
        Building c5 = put(5, 70, CBlocks.handCrank, 0);
        ctrl = put(6, 70, CBlocks.speedController, 0);
        ctrlOut = put(7, 70, CBlocks.shaft, 0);
        ctrl.configureAny(16);
        c5.configureAny(true);

        Building c6 = put(20, 70, CBlocks.handCrank, 0);
        alt = put(21, 70, CBlocks.alternator, 0);
        c6.configureAny(true);
        put(20, 71, CBlocks.handCrank, 0).configureAny(true);

        //I 水车侧面并排齿轮不应冲突
        for(int x = 30; x <= 31; x++) world.tile(x, 27).setFloor((mindustry.world.blocks.environment.Floor)Blocks.water);
        rowWheel = put(30, 28, CBlocks.waterWheel, 0);
        for(int x = 30; x <= 33; x++) put(x, 30, CBlocks.cogwheel, 0);

        //J 马达与反转齿轮箱
        put(50, 50, Blocks.powerSource, 0);
        Building motor = put(51, 50, CBlocks.electricMotor, 0);
        Building shiftB = put(52, 50, CBlocks.gearshift, 0);
        shifted = put(53, 50, CBlocks.shaft, 0);
        motor.power.links.add(world.build(50, 50).pos());
        world.build(50, 50).configureAny(motor.pos());
        motor.configureAny(128);
        shiftB.configureAny(true);

        //K 冲突：同一传动杆被直接驱动与经大齿轮加速后驱动
        put(80, 80, CBlocks.handCrank, 0).configureAny(true);
        jam = put(81, 80, CBlocks.cogwheel, 0);
        put(82, 81, CBlocks.largeCogwheel, 0);
        put(83, 80, CBlocks.cogwheel, 0);
        put(82, 80, CBlocks.gearbox, 0);

        //H 机械臂
        Building c7 = put(40, 70, CBlocks.handCrank, 0);
        arm = put(41, 70, CBlocks.arm, 0);
        arm.rotation = 1;
        src = put(41, 68, Blocks.container, 0);
        chestTo = put(41, 71, CBlocks.millstone, 0);
        src.items.add(Items.coal, 4);
        c7.configureAny(true);

        tick = 0;
    }

    void step(){
        tick++;
        if(tick == 30){
            check("曲柄带动传动杆 32 转", rpm(sh) == 32f, rpm(sh));
            check("石磨获得动力", rpm(mill) == 32f && mill.efficiency > 0.9f, mill.efficiency);
            check("相邻齿轮反向", rpm(cogA) == 32f && rpm(cogB) == -32f, rpm(cogA) + "," + rpm(cogB));
            check("小带大减半反向", rpm(big) == 16f, rpm(big));
            check("大带小加倍反向", rpm(small) == -32f, rpm(small));
            check("两台压力机过载停机", net(press1).overstressed() && press1.efficiency == 0f, net(press1).stress + "/" + net(press1).capacity);
            check("水车识别水源", Math.abs(rpm(wheel)) == 16f, rpm(wheel));
            check("离合器脱开后下游停转", rpm(after) == 0f, rpm(after));
            check("转速控制器输出 16", rpm(ctrlOut) == 16f, rpm(ctrlOut));
            check("蒸汽引擎 64 转", Math.abs(rpm(fan)) == 64f, rpm(fan));
            check("发电机出力", alt.getPowerProduction() > 4.9f, alt.getPowerProduction());
            check("水车侧面齿轮排不冲突", !net(rowWheel).jammed && Math.abs(rpm(world.build(33, 30))) == 16f, net(rowWheel).jammed);
            check("马达+反转齿轮箱输出 -128", rpm(shifted) == -128f, rpm(shifted));
            check("矛盾传动判定为冲突并停机", net(jam).jammed && ((Kinetics.Node)jam).state().rpm() == 0f, net(jam).jammed);
            clutchB.configureAny(false);
        }
        if(tick == 60) check("离合器接合后下游恢复", rpm(after) == 32f, rpm(after));
        if(tick == 600){
            check("石磨产出沙", mill.items.get(Items.sand) > 0, mill.items.get(Items.sand));
            check("搅拌器产出安山合金", mixer.items.get(CItems.andesiteAlloy) >= 2, mixer.items.get(CItems.andesiteAlloy));
            check("鼓风机清洗出铜", fan.items.get(Items.copper) >= 4, fan.items.get(Items.copper));
            check("收割机产出土豆", farm.items.get(CItems.potato) > 0, farm.items.get(CItems.potato));
            check("机械钻头挖出铜", drillB.items.get(Items.copper) > 0, drillB.items.get(Items.copper));
            check("机械臂搬运煤", chestTo.items.get(Items.coal) + chestTo.items.get(Items.graphite) > 0, src.items.get(Items.coal));

            //存档读档
            arc.files.Fi f = saveDirectory.child("smoke.msav");
            SaveIO.save(f);
            logic.reset();
            SaveIO.load(f);
            state.set(State.playing);
        }
        if(tick == 660){
            Building c = world.build(6, 70);
            check("读档后控制器设定保留", rpm(world.build(7, 70)) == 16f, c.config());
            check("读档后齿轮网络重建", rpm(world.build(22, 5)) == -32f, rpm(world.build(22, 5)));
            Log.info("[TEST] RESULT passed=@ failed=@", passed, failed);
            System.exit(failed == 0 ? 0 : 1);
        }
    }
}
