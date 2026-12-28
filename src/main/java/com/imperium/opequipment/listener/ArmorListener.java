package com.imperium.opequipment.listener;

import com.imperium.opequipment.OPEquipment;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public final class ArmorListener implements Listener {
    private final OPEquipment plugin; private final Set<UUID> dodgeReady=new HashSet<>();
    public ArmorListener(OPEquipment plugin){this.plugin=plugin; Bukkit.getScheduler().runTaskTimer(plugin,this::applyPassives,20L,40L);}
    private void applyPassives(){for(Player p:Bukkit.getOnlinePlayers()){
        String[] armor=armorIds(p); String head=armor[0], chest=armor[1], legs=armor[2], boots=armor[3];
        if(is(head,"legendary")) effect(p,PotionEffectType.NIGHT_VISION,260,0);
        if(is(head,"elf")) effect(p,PotionEffectType.NIGHT_VISION,260,0);
        if(is(legs,"legendary")||is(legs,"santa")) effect(p,PotionEffectType.SPEED,100,0);
        if(is(legs,"newyear")||is(legs,"elf")) effect(p,PotionEffectType.SPEED,100,1);
        if(is(boots,"legendary")) effect(p,PotionEffectType.JUMP_BOOST,100,1);
        if(is(boots,"elf")) effect(p,PotionEffectType.JUMP_BOOST,100,2);
        if(is(head,"santa")) effect(p,PotionEffectType.REGENERATION,100,0);
        if(is(head,"legendary") && p.isInWater()) effect(p,PotionEffectType.WATER_BREATHING,100,0);
        if(is(legs,"legendary") && full(armor,"legendary")){effect(p,PotionEffectType.STRENGTH,100,0);effect(p,PotionEffectType.RESISTANCE,100,0);}
        if(full(armor,"legendary")) effect(p,PotionEffectType.FIRE_RESISTANCE,100,0);
        if(full(armor,"newyear") && plugin.getConfig().getBoolean("armor.newyear.double-jump",true)) p.setAllowFlight(p.isOnGround());
        else if((p.getGameMode()==GameMode.SURVIVAL || p.getGameMode()==GameMode.ADVENTURE) && !p.isFlying()) p.setAllowFlight(false);
        if(full(armor,"elf")){effect(p,PotionEffectType.SPEED,100,2);effect(p,PotionEffectType.JUMP_BOOST,100,3);}
        if(full(armor,"santa")) effect(p,PotionEffectType.REGENERATION,100,0);
    }}
    private void effect(Player p,PotionEffectType type,int duration,int amplifier){p.addPotionEffect(new PotionEffect(type,duration,amplifier,true,false,false));}
    private String[] armorIds(Player p){return new String[]{plugin.items().id(p.getInventory().getHelmet()),plugin.items().id(p.getInventory().getChestplate()),plugin.items().id(p.getInventory().getLeggings()),plugin.items().id(p.getInventory().getBoots())};}
    private boolean is(String id,String set){return id!=null&&id.startsWith(set+"_");}
    private boolean full(String[] ids,String set){return Arrays.stream(ids).filter(Objects::nonNull).filter(id->id.startsWith(set+"_")).count()==4;}
    @EventHandler(ignoreCancelled=true,priority=EventPriority.HIGH) public void onDamage(EntityDamageEvent e){if(!(e.getEntity() instanceof Player p))return;String[] a=armorIds(p);
        if(e.getCause()==EntityDamageEvent.DamageCause.FALL && (is(a[3],"legendary")||is(a[3],"santa")||full(a,"elf"))){e.setCancelled(true);return;}
        if(is(a[1],"legendary")) e.setDamage(e.getDamage()*(1-plugin.getConfig().getDouble("armor.legendary.damage-reduction",0.20)));
        if(full(a,"legendary")&&Math.random()<plugin.getConfig().getDouble("armor.legendary.negate-chance",0.10)){e.setCancelled(true);p.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING,p.getLocation().add(0,1,0),18,.4,.5,.4,.05);p.playSound(p.getLocation(),Sound.ITEM_TOTEM_USE,.7f,1.5f);return;}
        if(is(a[1],"newyear")&&Math.random()<plugin.getConfig().getDouble("armor.newyear.knockback-chance",0.15)&&e instanceof org.bukkit.event.entity.EntityDamageByEntityEvent){var damager=((org.bukkit.event.entity.EntityDamageByEntityEvent)e).getDamager();damager.setVelocity(damager.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(1.4).setY(.55));}
        if(is(a[1],"santa")&&Math.random()<plugin.getConfig().getDouble("armor.santa.heal-chance",0.20)){p.setHealth(Math.min(p.getMaxHealth(),p.getHealth()+2));p.getWorld().spawnParticle(Particle.HEART,p.getLocation().add(0,1,0),5,.3,.4,.3);}
        if(full(a,"elf")&&dodgeReady.add(p.getUniqueId())){long cd=plugin.getConfig().getLong("armor.elf.dodge-cooldown-seconds",20);Bukkit.getScheduler().runTaskLater(plugin,()->dodgeReady.remove(p.getUniqueId()),cd*20L);if(Math.random()<plugin.getConfig().getDouble("armor.elf.dodge-chance",0.15)){e.setCancelled(true);p.getWorld().spawnParticle(Particle.CLOUD,p.getLocation(),16,.4,.3,.4,.05);}}
    }
    @EventHandler public void onDoubleJump(PlayerToggleFlightEvent e){
        Player p=e.getPlayer(); if(e.isFlying() && full(armorIds(p),"newyear") && plugin.getConfig().getBoolean("armor.newyear.double-jump",true) && (p.getGameMode()==GameMode.SURVIVAL||p.getGameMode()==GameMode.ADVENTURE)){
            e.setCancelled(true); p.setAllowFlight(false); p.setVelocity(p.getLocation().getDirection().multiply(0.55).setY(0.82));
            p.getWorld().spawnParticle(Particle.FIREWORK,p.getLocation(),28,.35,.25,.35,.08); p.getWorld().playSound(p.getLocation(),Sound.ENTITY_FIREWORK_ROCKET_LAUNCH,.8f,1.4f);
        }
    }
    @EventHandler public void onJoin(PlayerJoinEvent e){dodgeReady.remove(e.getPlayer().getUniqueId());}
}
