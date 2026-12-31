package create;

import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.environment.OreBlock;
import mindustry.world.meta.BuildVisibility;

import static create.CItems.*;
import static mindustry.type.ItemStack.with;

public class CBlocks{
    public static Block
        shaft, cogwheel, largeCogwheel, gearbox, clutch, gearshift, speedController, stressometer,
        handCrank, waterWheel, windmill, steamEngine, electricMotor, alternator,
        millstone, crushingWheel, encasedFan, press, mixer, deployer, harvester, drill, arm, potatoCannon, zincOre;

    public static void load(){
        //传动
        shaft = setup(new TransmissionBlock("shaft", Kinetics.Kind.shaft), Category.power, with(Items.copper, 2), 30);
        cogwheel = setup(new TransmissionBlock("cogwheel", Kinetics.Kind.cog), Category.power, with(Items.copper, 3, Items.lead, 1), 40);
        largeCogwheel = setup(new TransmissionBlock("large-cogwheel", Kinetics.Kind.largeCog), Category.power, with(Items.copper, 6, Items.lead, 3), 60);
        gearbox = setup(new TransmissionBlock("gearbox", Kinetics.Kind.gearbox), Category.power, with(Items.copper, 8, Items.lead, 6), 80);
        clutch = setup(new TransmissionBlock("clutch", Kinetics.Kind.clutch), Category.power, with(andesiteAlloy, 8, Items.copper, 6), 80);
        gearshift = setup(new TransmissionBlock("gearshift", Kinetics.Kind.gearshift), Category.power, with(andesiteAlloy, 8, Items.lead, 6), 80);
        speedController = setup(new TransmissionBlock("speed-controller", Kinetics.Kind.controller), Category.power,
            with(brass, 20, electronTube, 5, precisionMechanism, 2), 160);
        stressometer = setup(new TransmissionBlock("stressometer", Kinetics.Kind.gearbox), Category.power, with(Items.copper, 10, andesiteAlloy, 4), 80);

        //动力源
        SourceBlock crank = new SourceBlock("hand-crank", SourceBlock.Type.crank);
        crank.rpm = 32; crank.capacity = 8;
        handCrank = setup(crank, Category.power, with(Items.copper, 15), 60);

        SourceBlock wheel = new SourceBlock("water-wheel", SourceBlock.Type.waterWheel);
        wheel.size = 2; wheel.rpm = 16; wheel.capacity = 32;
        waterWheel = setup(wheel, Category.power, with(Items.copper, 40, Items.lead, 25), 160);

        SourceBlock wind = new SourceBlock("windmill", SourceBlock.Type.windmill);
        wind.size = 3; wind.rpm = 16; wind.capacity = 128;
        windmill = setup(wind, Category.power, with(andesiteAlloy, 50, Items.lead, 60, Items.copper, 80), 400);

        SourceBlock steam = new SourceBlock("steam-engine", SourceBlock.Type.steam);
        steam.size = 2; steam.rpm = 64; steam.capacity = 128;
        steam.hasItems = true;
        steam.hasLiquids = true;
        steam.liquidCapacity = 60f;
        steam.itemCapacity = 10;
        steam.consumeItems(with(Items.coal, 1));
        steam.consumeLiquid(Liquids.water, 0.15f);
        steamEngine = setup(steam, Category.power, with(brass, 40, copperSheet, 40, andesiteAlloy, 30), 500);

        SourceBlock motor = new SourceBlock("electric-motor", SourceBlock.Type.motor);
        motor.rpm = 64; motor.capacity = 16;
        electricMotor = setup(motor, Category.power, with(brass, 15, copperSheet, 20, electronTube, 4), 160);

        AlternatorBlock alt = new AlternatorBlock("alternator");
        alt.size = 2;
        alternator = setup(alt, Category.power, with(andesiteAlloy, 30, copperSheet, 20, Items.lead, 40), 300);

        //工作机械
        KineticCrafter mill = new KineticCrafter("millstone");
        mill.impact = 4f;
        mill.recipe(60f, with(Items.scrap, 1), with(Items.sand, 2));
        mill.recipe(90f, with(Items.coal, 2), with(Items.graphite, 1));
        millstone = setup(mill, Category.crafting, with(Items.copper, 30, Items.lead, 20), 160);

        KineticCrafter mix = new KineticCrafter("mechanical-mixer");
        mix.size = 2; mix.impact = 4f;
        mix.recipe(90f, with(copperSheet, 1, zinc, 1), with(brass, 2));
        mix.recipe(70f, with(Items.lead, 1, Items.sand, 2), with(andesiteAlloy, 2));
        mix.recipe(80f, with(Items.coal, 1, Items.sand, 3), with(Items.silicon, 2));
        mixer = setup(mix, Category.crafting, with(Items.copper, 60, Items.lead, 40), 260);

        KineticCrafter pr = new KineticCrafter("mechanical-press");
        pr.size = 2; pr.impact = 8f;
        pr.anim = KineticCrafter.Anim.press;
        pr.craftEffect = Fx.pulverizeSmall;
        pr.recipe(45f, with(Items.copper, 1), with(copperSheet, 1));
        pr.recipe(60f, with(Items.titanium, 1), with(titaniumSheet, 1));
        press = setup(pr, Category.crafting, with(andesiteAlloy, 30, Items.lead, 30), 260);

        KineticCrafter crush = new KineticCrafter("crushing-wheel");
        crush.size = 2; crush.impact = 8f;
        crush.craftEffect = Fx.pulverizeMedium;
        crush.recipe(40f, with(Items.copper, 1), with(crushedCopper, 1));
        crush.recipe(40f, with(Items.lead, 1), with(crushedLead, 1));
        crush.recipe(60f, with(Items.titanium, 1), with(crushedTitanium, 1));
        crush.recipe(40f, with(Items.scrap, 1), with(Items.sand, 3));
        crushingWheel = setup(crush, Category.crafting, with(andesiteAlloy, 60, copperSheet, 30, Items.lead, 50), 400);

        KineticCrafter fan = new KineticCrafter("encased-fan");
        fan.impact = 2f;
        fan.liquid = Liquids.water;
        fan.liquidUse = 0.05f;
        fan.craftEffect = Fx.steam;
        fan.recipe(50f, with(crushedCopper, 1), with(Items.copper, 2));
        fan.recipe(50f, with(crushedLead, 1), with(Items.lead, 2));
        fan.recipe(70f, with(crushedTitanium, 1), with(Items.titanium, 2));
        fan.recipe(60f, with(Items.sand, 3), with(zinc, 1));
        encasedFan = setup(fan, Category.crafting, with(andesiteAlloy, 20, copperSheet, 10), 180);

        KineticCrafter dep = new KineticCrafter("deployer");
        dep.size = 2; dep.impact = 8f;
        dep.anim = KineticCrafter.Anim.shake;
        dep.recipe(90f, with(Items.silicon, 1, copperSheet, 1), with(electronTube, 1));
        dep.recipe(180f, with(titaniumSheet, 1, andesiteAlloy, 2, brass, 1), with(precisionMechanism, 1));
        deployer = setup(dep, Category.crafting, with(brass, 30, copperSheet, 30, andesiteAlloy, 40), 360);

        KineticCrafter farm = new KineticCrafter("harvester");
        farm.size = 2; farm.impact = 4f;
        farm.liquid = Liquids.water;
        farm.liquidUse = 0.08f;
        farm.craftEffect = Fx.none;
        farm.recipe(60f, ItemStack.empty, with(potato, 1));
        harvester = setup(farm, Category.production, with(andesiteAlloy, 25, Items.lead, 20), 220);

        KineticDrill dr = new KineticDrill("mechanical-drill");
        dr.size = 2; dr.tier = 3; dr.drillTime = 320; dr.impact = 4f;
        drill = setup(dr, Category.production, with(Items.copper, 30, andesiteAlloy, 10), 200);

        arm = setup(new ArmBlock("mechanical-arm"), Category.distribution, with(andesiteAlloy, 6, Items.copper, 8), 80);

        ItemTurret cannon = new ItemTurret("potato-cannon");
        cannon.size = 2;
        cannon.reload = 28f;
        cannon.range = 170f;
        cannon.rotateSpeed = 6f;
        cannon.inaccuracy = 3f;
        cannon.ammo(
            potato, new BasicBulletType(5f, 24){{
                width = 9f; height = 11f;
                lifetime = 36f;
                knockback = 2f;
                frontColor = potato.color;
                backColor = potato.color.cpy().mul(0.6f);
                ammoMultiplier = 2;
            }}
        );
        potatoCannon = setup(cannon, Category.turret, with(andesiteAlloy, 30, copperSheet, 15, Items.copper, 40), 320);

        zincOre = new OreBlock("ore-zinc", zinc){{
            oreDefault = false;
            oreThreshold = 0.83f;
            oreScale = 24f;
        }};
    }

    private static Block setup(Block b, Category category, ItemStack[] cost, int health){
        b.requirements(category, BuildVisibility.shown, cost);
        b.health = health;
        return b;
    }
}
