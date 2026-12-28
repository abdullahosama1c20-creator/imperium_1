package com.imperium.opequipment.recipe;

import com.imperium.opequipment.OPEquipment;
import com.imperium.opequipment.item.ItemFactory;
import com.imperium.opequipment.manager.EventManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import java.util.*;

public final class RecipeManager {
    private final OPEquipment plugin; private final ItemFactory items; private final EventManager events;
    public RecipeManager(OPEquipment plugin, ItemFactory items, EventManager events){this.plugin=plugin;this.items=items;this.events=events;}
    public void registerAll(){
        for(String id:List.of("void_sword","titan_pickaxe","lumberjack_axe","storm_bow","poseidons_trident","infernal_hammer","natures_wrath","excavator","newyear_helmet","newyear_chestplate","newyear_leggings","newyear_boots","santa_helmet","santa_chestplate","santa_leggings","santa_boots","elf_helmet","elf_chestplate","elf_leggings","elf_boots","rare_mace","imperium_sword","imperium_axe","imperium_spear","imperium_shield","imperium_bow","imperium_crossbow")) Bukkit.removeRecipe(new NamespacedKey(plugin,"recipe_"+id));
        recipe("void_sword", "ENE", "ENE", " S ", Map.of('E',Material.ENDER_EYE,'N',Material.NETHERITE_INGOT,'S',Material.STICK));
        recipe("titan_pickaxe", "NBN", " D ", " D ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.NETHER_STAR,'D',Material.DIAMOND));
        recipe("lumberjack_axe", "NBN", "NS ", " S ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.EMERALD_BLOCK,'S',Material.STICK));
        recipe("storm_bow", "DLD", "DSD", " D ", Map.of('D',Material.DIAMOND,'L',Material.LIGHTNING_ROD,'S',Material.STRING));
        recipe("poseidons_trident", "NBN", " P ", " P ", Map.of('N',Material.PRISMARINE_SHARD,'B',Material.HEART_OF_THE_SEA,'P',Material.PRISMARINE_CRYSTALS));
        recipe("infernal_hammer", "BIB", "NIN", " S ", Map.of('B',Material.BLAZE_ROD,'I',Material.BLAZE_POWDER,'N',Material.NETHERITE_INGOT,'S',Material.STICK));
        recipe("natures_wrath", "EAE", " D ", " D ", Map.of('E',Material.EMERALD,'A',Material.AMETHYST_SHARD,'D',Material.DIAMOND));
        recipe("excavator", "NBN", " D ", " D ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.DIAMOND_BLOCK,'D',Material.DIAMOND));
        recipe("rare_mace", "NBN", " E ", " S ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.HEAVY_CORE,'E',Material.BREEZE_ROD,'S',Material.BREEZE_ROD));
        recipe("imperium_sword", "NBN", "NEN", " S ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.NETHER_STAR,'E',Material.END_CRYSTAL,'S',Material.STICK));
        recipe("imperium_axe", "NBN", "N S", "  S", Map.of('N',Material.NETHERITE_INGOT,'B',Material.NETHER_STAR,'S',Material.STICK));
        recipe("imperium_spear", "  N", " B ", "S  ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.HEART_OF_THE_SEA,'S',Material.BREEZE_ROD));
        recipe("imperium_shield", "NBN", "NSN", " N ", Map.of('N',Material.NETHERITE_INGOT,'B',Material.NETHER_STAR,'S',Material.SHIELD));
        recipe("imperium_bow", "NBN", "NSN", "NBN", Map.of('N',Material.NETHERITE_INGOT,'B',Material.STRING,'S',Material.BOW));
        recipe("imperium_crossbow", "NBN", "RSR", "NBN", Map.of('N',Material.NETHERITE_INGOT,'B',Material.STRING,'R',Material.REDSTONE_BLOCK,'S',Material.CROSSBOW));
        if(events.isActive("newyear")) seasonal("newyear",Material.GOLD_BLOCK,Material.FIREWORK_ROCKET,Material.AMETHYST_SHARD);
        if(events.isActive("christmas")) seasonal("santa",Material.RED_DYE,Material.SNOW_BLOCK,Material.GOLD_INGOT);
        if(events.isActive("elf")) seasonal("elf",Material.GREEN_DYE,Material.EMERALD,Material.GOLD_INGOT);
    }
    private void seasonal(String set,Material dye,Material rare,Material gold){
        String[] suffixes={"helmet","chestplate","leggings","boots"}; Material[] bases={Material.LEATHER_HELMET,Material.LEATHER_CHESTPLATE,Material.LEATHER_LEGGINGS,Material.LEATHER_BOOTS};
        for(int i=0;i<4;i++){
            String id=set+"_"+suffixes[i];
            ItemStack result=items.create(id); if(result==null)continue;
            NamespacedKey key=new NamespacedKey(plugin,"recipe_"+id); ShapedRecipe r=new ShapedRecipe(key,result);
            r.shape("DRD","LXL"," D "); r.setIngredient('D',dye);r.setIngredient('R',rare);r.setIngredient('L',gold);r.setIngredient('X',bases[i]); Bukkit.addRecipe(r);
        }
    }
    private void recipe(String id,String a,String b,String c,Map<Character,Material> ingredients){
        ItemStack result=items.create(id); if(result==null)return;
        ShapedRecipe r=new ShapedRecipe(new NamespacedKey(plugin,"recipe_"+id),result);r.shape(a,b,c);ingredients.forEach(r::setIngredient);Bukkit.addRecipe(r);
    }
}
