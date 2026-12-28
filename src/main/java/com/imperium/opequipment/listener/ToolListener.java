package com.imperium.opequipment.listener;

import com.imperium.opequipment.OPEquipment;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.entity.Item;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import java.util.*;

public final class ToolListener implements Listener {
    private final OPEquipment plugin; private final Set<UUID> processingPlayers=new HashSet<>();
    public ToolListener(OPEquipment plugin){this.plugin=plugin;org.bukkit.Bukkit.getScheduler().runTaskTimer(plugin,()->{for(Player player:org.bukkit.Bukkit.getOnlinePlayers()){String held=plugin.items().id(player.getInventory().getItemInMainHand());if("titan_pickaxe".equals(held))player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE,80,1,true,false,false));if("poseidons_trident".equals(held)&&player.isInWater())player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE,80,1,true,false,false));}},20L,40L);}
    @EventHandler public void onHeld(PlayerItemHeldEvent e){ItemStack item=e.getPlayer().getInventory().getItem(e.getNewSlot());if("titan_pickaxe".equals(plugin.items().id(item)))e.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.HASTE,100,1,true,false,false));}
    @EventHandler(ignoreCancelled=true,priority=EventPriority.HIGH) public void onBreak(BlockBreakEvent e){Player p=e.getPlayer();String id=plugin.items().id(p.getInventory().getItemInMainHand());if(id==null)return;
        if(id.equals("titan_pickaxe"))p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE,60,1,true,false,false));
        if(id.equals("lumberjack_axe")&&isLog(e.getBlock().getType()))fellTree(e.getBlock(),p,e);
        if((id.equals("titan_pickaxe")||id.equals("excavator"))&&p.isSneaking()&&plugin.cooldowns().ready(p.getUniqueId(),"excavate")){plugin.cooldowns().start(p.getUniqueId(),"excavate",3);minePlane(e.getBlock(),p,e);}
    }
    @EventHandler(ignoreCancelled=true)
    public void onTitanDrops(BlockDropItemEvent e){
        if(!"titan_pickaxe".equals(plugin.items().id(e.getPlayer().getInventory().getItemInMainHand())))return;
        List<Item> drops=new ArrayList<>(e.getItems()); e.getItems().clear();
        for(Item entity:drops){ItemStack stack=entity.getItemStack();Material smelted=smeltResult(stack.getType());if(smelted!=null)stack.setType(smelted);Map<Integer,ItemStack> leftovers=e.getPlayer().getInventory().addItem(stack);leftovers.values().forEach(left->e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(),left));entity.remove();}
    }
    private Material smeltResult(Material input){return switch(input){
        case IRON_ORE,DEEPSLATE_IRON_ORE,RAW_IRON -> Material.IRON_INGOT;
        case GOLD_ORE,DEEPSLATE_GOLD_ORE,RAW_GOLD, NETHER_GOLD_ORE -> Material.GOLD_INGOT;
        case COPPER_ORE,DEEPSLATE_COPPER_ORE,RAW_COPPER -> Material.COPPER_INGOT;
        case ANCIENT_DEBRIS -> Material.NETHERITE_SCRAP;
        default -> null;
    };}
    private boolean isLog(Material m){return m.name().endsWith("_LOG")||m.name().endsWith("_WOOD")||m==Material.CRIMSON_STEM||m==Material.WARPED_STEM;}
    private void fellTree(Block start,Player p,BlockBreakEvent original){if(!processingPlayers.add(p.getUniqueId()))return;try{Queue<Block> queue=new ArrayDeque<>();Set<Block> seen=new HashSet<>();queue.add(start);int count=0;while(!queue.isEmpty()&&count<127){Block b=queue.poll();if(!seen.add(b)||!isLog(b.getType()))continue;if(b.equals(start)){for(int x=-1;x<=1;x++)for(int y=0;y<=1;y++)for(int z=-1;z<=1;z++){Block n=b.getRelative(x,y,z);if(isLog(n.getType()))queue.add(n);}continue;}if(p.breakBlock(b))count++;for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++){Block n=b.getRelative(x,y,z);if(isLog(n.getType()))queue.add(n);}}}finally{processingPlayers.remove(p.getUniqueId());}}
    private void minePlane(Block center,Player p,BlockBreakEvent original){if(!processingPlayers.add(p.getUniqueId()))return;try{org.bukkit.util.Vector d=p.getLocation().getDirection();int axis=Math.abs(d.getX())>Math.abs(d.getZ())?0:2;for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){if(a==0&&b==0)continue;Block target=axis==0?center.getRelative(0,a,b):center.getRelative(a,b,0);if(target.getType().isAir())continue;p.breakBlock(target);}}finally{processingPlayers.remove(p.getUniqueId());}}
}
