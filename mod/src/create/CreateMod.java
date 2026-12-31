package create;

import mindustry.content.Blocks;
import mindustry.content.TechTree.TechNode;
import mindustry.mod.Mod;
import mindustry.world.Block;

public class CreateMod extends Mod{

    public CreateMod(){
        Kinetics.load();
    }

    @Override
    public void loadContent(){
        CItems.load();
        CBlocks.load();
        techTree();
    }

    /** 战役科技树：挂在初代核心下 */
    private void techTree(){
        TechNode root = Blocks.coreShard.techNode;
        if(root == null) return;

        TechNode s = node(root, CBlocks.shaft);
        TechNode cog = node(s, CBlocks.cogwheel);
        TechNode big = node(cog, CBlocks.largeCogwheel);
        TechNode box = node(cog, CBlocks.gearbox);
        node(box, CBlocks.stressometer);
        TechNode clutch = node(box, CBlocks.clutch);
        node(clutch, CBlocks.gearshift);

        TechNode crank = node(s, CBlocks.handCrank);
        TechNode wheel = node(crank, CBlocks.waterWheel);
        node(wheel, CBlocks.windmill);

        TechNode mill = node(crank, CBlocks.millstone);
        TechNode mix = node(mill, CBlocks.mixer);
        TechNode press = node(mix, CBlocks.press);
        node(mill, CBlocks.drill);
        node(mix, CBlocks.arm);
        TechNode fan = node(press, CBlocks.encasedFan);
        node(press, CBlocks.crushingWheel);
        TechNode farm = node(mix, CBlocks.harvester);
        node(farm, CBlocks.potatoCannon);
        TechNode alt = node(press, CBlocks.alternator);
        TechNode dep = node(fan, CBlocks.deployer);
        node(alt, CBlocks.electricMotor);
        node(dep, CBlocks.speedController);
        node(dep, CBlocks.steamEngine);
    }

    private TechNode node(TechNode parent, Block block){
        return new TechNode(parent, block, block.researchRequirements());
    }
}
