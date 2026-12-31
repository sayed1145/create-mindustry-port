package cfilm;

import arc.*;
import arc.math.*;
import arc.util.*;
import create.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.mod.Mod;
import mindustry.world.*;
import mindustry.world.blocks.environment.Floor;

import static mindustry.Vars.*;

/** 录制宣传片用：在真实客户端中搭建场景并逐帧保存画面 */
public class DemoFilm extends Mod{
    static final int W = 200, H = 130, WARMUP = 420;
    int frame = -1, shotStart, shot = 0, boot = 0;
    boolean loaded;
    arc.files.Fi out;

    /** 每个镜头：时长(帧)，起点 x,y,缩放，终点 x,y,缩放 */
    final float[][] shots = {
        {150, 27, 24, 7.5f,  27, 24, 6.2f},   //0 开场
        {210, 23, 22, 10f,   33, 25, 9f},     //1 齿轮
        {300, 57, 43, 8.5f,  75, 42, 8.5f},   //2 生产线
        {210, 107, 42, 6.8f, 114, 42, 7.4f},  //3 搅拌装配
        {150, 146, 44, 7f,   150, 44, 6f},    //4 风车发电
        {210, 26, 88, 9.5f,  26, 88, 9.5f},   //5 过载
        {240, 74, 88, 6.2f,  80, 88, 6.8f},   //6 炮塔
        {150, 65, 43, 6f,    65, 43, 6f},     //7 建造菜单
        {150, 65, 43, 6f,    65, 43, 6f},     //8 百科
    };

    public DemoFilm(){
        Events.run(Trigger.update, this::update);
        Events.run(Trigger.preDraw, this::camera);
        Events.run(Trigger.uiDrawEnd, this::capture);
    }

    Building put(int x, int y, Block b){ return put(x, y, b, 0); }

    Building put(int x, int y, Block b, int rot){
        world.tile(x, y).setBlock(b, Team.sharded, rot);
        return world.build(x, y);
    }

    void water(int x1, int y1, int x2, int y2){
        for(int x = x1; x <= x2; x++) for(int y = y1; y <= y2; y++) world.tile(x, y).setFloor((Floor)Blocks.water);
    }

    void cogs(int x1, int x2, int y){
        for(int x = x1; x <= x2; x++) put(x, y, CBlocks.cogwheel);
    }

    Building mixer, deployer, mill, steam, press1, press2, harvester1, harvester2, overWheel;

    void build(){
        Floor metal = (Floor)Blocks.metalFloor, stone = (Floor)Blocks.darksand;
        world.loadGenerator(W, H, tiles -> {
            for(int i = 0; i < W * H; i++){
                Tile t = new Tile(i % W, i / W);
                tiles.set(t.x, t.y, t);
                t.setFloor(stone);
                if(t.x >= 60 && t.x <= 61 && t.y >= 40 && t.y <= 41) t.setOverlay(Blocks.oreCopper);
                if((t.x * 7 + t.y * 13) % 31 == 0) t.setOverlay(Blocks.pebbles);
            }
        });
        state.rules = new Rules();
        state.rules.canGameOver = false;
        state.rules.waves = false;
        state.rules.lighting = false;
        state.rules.fog = false;
        state.rules.infiniteResources = false;
        state.rules.teams.get(Team.crux).unitDamageMultiplier = 0.02f;
        //建造菜单里只展示本模组的方块
        for(Block b : content.blocks()){
            if(b.minfo.mod == null && b.category == mindustry.type.Category.power) state.rules.bannedBlocks.add(b);
        }
        state.rules.hideBannedBlocks = true;
        logic.play();

        //场景一：水车、大小齿轮、齿轮箱、传动杆
        water(19, 17, 24, 19);
        put(20, 20, CBlocks.waterWheel);
        put(22, 20, CBlocks.largeCogwheel);
        cogs(23, 27, 21);
        put(28, 21, CBlocks.gearbox);
        for(int x = 29; x <= 33; x++) put(x, 21, CBlocks.shaft, 0);
        put(34, 21, CBlocks.gearbox);
        for(int y = 22; y <= 25; y++) put(34, y, CBlocks.shaft, 1);
        put(34, 26, CBlocks.largeCogwheel);
        put(33, 27, CBlocks.cogwheel);
        cogs(29, 32, 27);
        put(28, 27, CBlocks.stressometer);
        put(24, 22, CBlocks.largeCogwheel);
        put(23, 23, CBlocks.cogwheel);
        put(25, 23, CBlocks.cogwheel);

        //场景二：钻头 → 粉碎轮 → 鼓风机清洗 → 压力机
        water(52, 44, 58, 45);
        put(53, 42, CBlocks.waterWheel);
        put(55, 42, CBlocks.waterWheel);
        put(57, 43, CBlocks.largeCogwheel);
        cogs(58, 74, 42);
        put(60, 40, CBlocks.drill);
        put(62, 40, Blocks.conveyor); put(63, 40, Blocks.conveyor);
        put(64, 40, CBlocks.crushingWheel);
        put(66, 40, Blocks.conveyor); put(67, 40, Blocks.conveyor);
        put(68, 40, CBlocks.encasedFan);
        put(68, 41, CBlocks.cogwheel);
        put(69, 40, Blocks.conveyor); put(70, 40, Blocks.conveyor);
        put(71, 40, CBlocks.press);
        put(73, 40, Blocks.conveyor); put(74, 40, Blocks.conveyor); put(75, 40, Blocks.conveyor);
        put(76, 39, Blocks.container);

        //场景三：蒸汽引擎、搅拌器、序列装配、石磨、机械臂
        steam = put(100, 43, CBlocks.steamEngine);
        cogs(102, 122, 43);
        mixer = put(105, 41, CBlocks.mixer);
        for(int y = 40; y <= 42; y++){ put(104, y, CBlocks.cogwheel); put(111, y, CBlocks.cogwheel); }
        put(105, 40, CBlocks.arm, 3);
        put(105, 39, Blocks.conveyor, 0); put(106, 39, Blocks.conveyor, 0); put(107, 39, Blocks.conveyor, 0);
        put(108, 39, Blocks.container);
        deployer = put(112, 41, CBlocks.deployer);
        put(112, 40, CBlocks.arm, 3);
        put(112, 39, Blocks.conveyor, 0); put(113, 39, Blocks.conveyor, 0); put(114, 39, Blocks.conveyor, 0);
        put(115, 39, Blocks.container);
        mill = put(119, 42, CBlocks.millstone);
        put(119, 41, Blocks.conveyor, 3); put(119, 40, Blocks.conveyor, 3);
        put(118, 38, Blocks.container);

        //场景四：风车 → 交流发电机 → 电网 → 电动马达
        put(141, 43, CBlocks.windmill);
        put(143, 43, CBlocks.largeCogwheel);
        put(144, 44, CBlocks.cogwheel);
        cogs(145, 147, 44);
        put(148, 44, CBlocks.alternator);
        put(152, 45, Blocks.powerNodeLarge);
        put(157, 45, CBlocks.electricMotor);
        cogs(158, 162, 45);
        put(152, 39, Blocks.battery);
        put(153, 39, Blocks.battery);
        world.build(152, 45).configureAny(world.build(148, 44).pos());
        world.build(152, 45).configureAny(world.build(157, 45).pos());
        world.build(152, 45).configureAny(world.build(152, 39).pos());
        world.build(157, 45).configureAny(16);

        //场景五：过载演示
        put(21, 88, CBlocks.handCrank);
        cogs(22, 29, 88);
        press1 = put(23, 89, CBlocks.press);
        press2 = put(27, 89, CBlocks.press);
        press1.items.add(Items.copper, 20);
        press2.items.add(Items.titanium, 20);
        water(16, 85, 21, 85);

        //场景六：收割机 → 土豆加农炮
        water(55, 96, 66, 97);
        put(57, 94, CBlocks.waterWheel);
        put(59, 94, CBlocks.waterWheel);
        put(61, 95, CBlocks.largeCogwheel);
        cogs(62, 66, 94);
        harvester1 = put(62, 92, CBlocks.harvester);
        harvester2 = put(64, 80, CBlocks.harvester);
        cogs(62, 66, 82);
        steam2 = put(60, 81, CBlocks.steamEngine);
        for(int x = 64; x <= 69; x++) put(x, 92, Blocks.conveyor, x == 69 ? 3 : 0);
        for(int y = 91; y >= 89; y--) put(69, y, Blocks.conveyor, 3);
        for(int x = 66; x <= 69; x++) put(x, 80, Blocks.conveyor, x == 69 ? 1 : 0);
        for(int y = 81; y <= 85; y++) put(69, y, Blocks.conveyor, 1);
        cannons[0] = put(70, 89, CBlocks.potatoCannon);
        cannons[1] = put(70, 85, CBlocks.potatoCannon);
        cannons[2] = put(70, 87, CBlocks.potatoCannon);
        for(int y = 82; y <= 93; y++) if(y < 84 || y > 91) put(72, y, Blocks.copperWall);

        put(65, 22, Blocks.coreNucleus);
        for(mindustry.type.Item it : content.items()) world.build(65, 22).items.set(it, 2000);

        ui.hudfrag.shown = false;
    }

    Building steam2;
    Building[] cannons = new Building[3];

    /** 持续补给没有用传送带接入的原料 */
    void feed(int tick){
        keep(mixer, Items.lead, 4); keep(mixer, Items.sand, 8);
        keep(deployer, CItems.titaniumSheet, 3); keep(deployer, CItems.andesiteAlloy, 6); keep(deployer, CItems.brass, 3);
        keep(mill, Items.scrap, 3);
        for(Building s : new Building[]{steam, steam2}){
            keep(s, Items.coal, 8);
            s.liquids.add(Liquids.water, 60f - s.liquids.get(Liquids.water));
        }
        for(Building b : new Building[]{world.build(68, 40), harvester1, harvester2}){
            b.liquids.add(Liquids.water, 30f - b.liquids.get(Liquids.water));
        }
        for(Building c : cannons){
            if(tick == 1) c.handleStack(CItems.potato, 0, null);
        }
        if(tick % 30 == 0){
            world.build(21, 88).configureAny(true);
            //电池与传送带末端的容器定期清空
            for(int[] p : new int[][]{{76, 39}, {108, 39}, {115, 39}, {118, 38}}){
                Building b = world.build(p[0], p[1]);
                if(b.items.total() > 200) b.items.clear();
            }
        }
    }

    void keep(Building b, mindustry.type.Item item, int amount){
        if(b.items.get(item) < amount && b.acceptItem(b, item)) b.items.add(item, 1);
    }

    void update(){
        if(!loaded){
            //等客户端完全进入主菜单
            if(clientLoaded && ++boot == 30){
                Core.scene.root.getChildren().each(e -> { if(e instanceof arc.scene.ui.Dialog) ((arc.scene.ui.Dialog)e).hide(); });
                out = Core.files.absolute(System.getProperty("film.out"));
                out.mkdirs();
                build();
                Time.setDeltaProvider(() -> 2f);
                loaded = true;
                frame = -WARMUP;
                Log.info("[FILM] scene built");
            }
            return;
        }
        feed(frame + WARMUP);
        if(frame == start(8)) ui.content.show(CBlocks.encasedFan);
        if(frame == -10 || frame == start(5) + 40 || frame == start(5) + 160){
            for(Building b : Groups.build){
                if(b instanceof Kinetics.Node){
                    Kinetics.Network n = ((Kinetics.Node)b).state().net;
                    if(n == null || n.stopped()) Log.info("[FILM] f@ stopped @ @,@ @", frame, b.block.name, b.tile.x, b.tile.y, n == null ? "idle" : n.jammed ? "jam" : "over");
                }
            }
        }

        //敌人：炮塔镜头前开始刷出
        int t = frame - start(6);
        if(t >= -90 && t < 210 && (t + 90) % 24 == 0){
            Unit u = UnitTypes.dagger.spawn(Team.crux, (90 + Mathf.range(2)) * 8f, (88 + Mathf.range(4)) * 8f);
            u.rotation = 180f;
        }
        for(Unit u : Groups.unit) if(u.team == Team.crux) u.vel.set(-0.55f, 0f);

        //过载镜头中段：接入水车解除过载
        if(frame == start(5) + 100){
            put(19, 86, CBlocks.waterWheel);
            put(21, 87, CBlocks.cogwheel);
        }
    }

    int start(int i){
        int s = 0;
        for(int k = 0; k < i; k++) s += (int)shots[k][0];
        return s;
    }

    void camera(){
        if(!loaded || state.isMenu()) return;
        int f = Math.max(frame, 0), i = 0, s = 0;
        while(i < shots.length - 1 && f >= s + shots[i][0]){ s += (int)shots[i][0]; i++; }
        float[] c = shots[i];
        float a = Interp.smooth.apply(Mathf.clamp((f - s) / c[0]));
        float zoom = Mathf.lerp(c[3], c[6], a) * Core.graphics.getWidth() / 1280f;
        Core.camera.position.set(Mathf.lerp(c[1], c[4], a) * 8f, Mathf.lerp(c[2], c[5], a) * 8f);
        Core.camera.width = Core.graphics.getWidth() / zoom;
        Core.camera.height = Core.graphics.getHeight() / zoom;

        if(i >= 7){
            ui.hudfrag.shown = true;
            control.input.block = CBlocks.waterWheel;
            if(ui.hudfrag.blockfrag.currentCategory != mindustry.type.Category.power){
                ui.hudfrag.blockfrag.currentCategory = mindustry.type.Category.power;
                ui.hudfrag.blockfrag.rebuild();
            }
        }
    }

    void capture(){
        if(!loaded) return;
        if(frame >= 0){
            int total = start(shots.length);
            if(frame >= total){
                Log.info("[FILM] done @", total);
                Core.app.exit();
                return;
            }
            String only = System.getProperty("film.only");
            boolean take = only == null;
            if(only != null) for(int i = 0; i < shots.length; i++) if(frame == start(i) + (int)shots[i][0] * 2 / 3) take = true;
            if(take) ScreenUtils.saveScreenshot(out.child(Strings.format("f@.png", 10000 + frame)));
        }
        frame++;
    }
}
