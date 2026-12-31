package create;

import arc.graphics.Color;
import mindustry.type.Item;

public class CItems{
    public static Item andesiteAlloy, zinc, brass, copperSheet, titaniumSheet,
        crushedCopper, crushedLead, crushedTitanium, electronTube, precisionMechanism, potato;

    public static void load(){
        andesiteAlloy = item("andesite-alloy", "a9b0a3", 1);
        zinc = item("zinc", "b9d6c4", 2);
        brass = item("brass", "e8bc58", 3);
        copperSheet = item("copper-sheet", "e59a6f", 1);
        titaniumSheet = item("titanium-sheet", "9fb1ee", 2);
        crushedCopper = item("crushed-copper", "c0785a", 0);
        crushedLead = item("crushed-lead", "7d70a0", 0);
        crushedTitanium = item("crushed-titanium", "7486c4", 0);
        electronTube = item("electron-tube", "ff7d88", 2);
        precisionMechanism = item("precision-mechanism", "ffd27a", 4);
        potato = item("potato", "c9a45c", 0);
        potato.flammability = 0.3f;
    }

    private static Item item(String name, String color, int cost){
        Item i = new Item(name, Color.valueOf(color));
        i.cost = 1f + cost * 0.25f;
        i.hardness = name.equals("zinc") ? 2 : 0;
        return i;
    }
}
