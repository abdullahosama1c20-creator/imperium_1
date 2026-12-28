package com.imperium.opequipment.listener;

import com.imperium.opequipment.OPEquipment;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class AbilityListener implements Listener {
    private final OPEquipment plugin;
    public AbilityListener(OPEquipment plugin){this.plugin=plugin;}
    @EventHandler(ignoreCancelled=true) public void onInteract(PlayerInteractEvent e){
        if(e.getAction()!=Action.RIGHT_CLICK_AIR&&e.getAction()!=Action.RIGHT_CLICK_BLOCK)return;
        Player p=e.getPlayer();
        if(e.getHand()==EquipmentSlot.OFF_HAND){
            if("imperium_shield".equals(plugin.items().id(e.getItem()))&&p.isSneaking()){
                e.setCancelled(true); if(cast(p,"aegis_pulse",18))aegisPulse(p);
            }
            return;
        }
        if(e.getHand()!=EquipmentSlot.HAND)return;
        String id=plugin.items().id(p.getInventory().getItemInMainHand());if(id==null)return;
        if(id.equals("void_sword")&&!p.isSneaking()){e.setCancelled(true);if(cast(p,"void",plugin.getConfig().getLong("abilities.void-projectile.cooldown-seconds",8))){Snowball bolt=p.launchProjectile(Snowball.class);bolt.setVelocity(p.getLocation().getDirection().multiply(2.1));bolt.setCustomName("imperium_void");bolt.setCustomNameVisible(false);bolt.getPersistentDataContainer().set(new NamespacedKey(plugin,"void_bolt"),org.bukkit.persistence.PersistentDataType.BYTE,(byte)1);}}
        else if(id.equals("void_sword")&&p.isSneaking()){e.setCancelled(true);if(cast(p,"blink",8)){Location to=p.getLocation().clone();Vector dir=to.getDirection().setY(0).normalize().multiply(4);to.add(dir);to.setY(p.getLocation().getY());if(to.getBlock().isPassable()&&to.clone().add(0,1,0).getBlock().isPassable()){p.teleport(to);p.getWorld().spawnParticle(Particle.PORTAL,p.getLocation(),35,.4,.7,.4,.5);}}}
        else if(id.equals("poseidons_trident")){e.setCancelled(true);if(cast(p,"poseidon",plugin.getConfig().getLong("abilities.poseidon-pulse.cooldown-seconds",8))){pulse(p);}}
        else if(id.equals("rare_mace")){e.setCancelled(true);if(cast(p,"starfall",14))starfall(p);}
        else if(id.equals("imperium_sword")){e.setCancelled(true);if(cast(p,"sovereign_arc",9))sovereignArc(p);}
        else if(id.equals("imperium_axe")&&p.isSneaking()){e.setCancelled(true);if(cast(p,"cleaving_impact",12))cleavingImpact(p);}
        else if(id.equals("imperium_shield")&&p.isSneaking()){e.setCancelled(true);if(cast(p,"aegis_pulse",18))aegisPulse(p);}
        else if(id.equals("infernal_hammer")&&p.isSneaking()){e.setCancelled(true);if(cast(p,"slam",plugin.getConfig().getLong("abilities.infernal-slam.cooldown-seconds",12)))slam(p);}
        else if(id.equals("natures_wrath")&&p.isSneaking()){e.setCancelled(true);if(cast(p,"roots",plugin.getConfig().getLong("abilities.nature-roots.cooldown-seconds",15)))roots(p);}
    }
    @EventHandler(ignoreCancelled=true) public void onSetAbility(PlayerSwapHandItemsEvent e){
        Player p=e.getPlayer(); String[] ids={plugin.items().id(p.getInventory().getHelmet()),plugin.items().id(p.getInventory().getChestplate()),plugin.items().id(p.getInventory().getLeggings()),plugin.items().id(p.getInventory().getBoots())};
        if(full(ids,"newyear")){e.setCancelled(true);if(cast(p,"midnight",plugin.getConfig().getLong("abilities.midnight-celebration.cooldown-seconds",60)))midnight(p);}
        else if(full(ids,"santa")){e.setCancelled(true);if(cast(p,"miracle",plugin.getConfig().getLong("abilities.christmas-miracle.cooldown-seconds",90)))miracle(p);}
    }
    private boolean full(String[] ids,String set){return java.util.Arrays.stream(ids).filter(java.util.Objects::nonNull).filter(id->id.startsWith(set+"_")).count()==4;}
    private void midnight(Player p){double radius=plugin.getConfig().getDouble("abilities.midnight-celebration.radius",6),damage=plugin.getConfig().getDouble("abilities.midnight-celebration.damage",6);p.getWorld().spawnParticle(Particle.FIREWORK,p.getLocation(),100,1.5,1,1.5,.15);p.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING,p.getLocation(),45,1,1,1,.2);p.getWorld().playSound(p.getLocation(),Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST,1,1);p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,160,1));p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,100,1));for(Entity entity:p.getNearbyEntities(radius,radius,radius))if(entity instanceof LivingEntity target&&target!=p&&canHit(p,target)){target.damage(damage,p);target.setVelocity(target.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(1.6).setY(.55));}}
    private void miracle(Player p){p.setHealth(Math.min(p.getMaxHealth(),p.getHealth()+12));p.getWorld().spawnParticle(Particle.SNOWFLAKE,p.getLocation(),80,1.5,1,1.5,.08);p.getWorld().playSound(p.getLocation(),Sound.BLOCK_BELL_RESONATE,1,1.2f);for(Entity entity:p.getNearbyEntities(8,6,8))if(entity instanceof Player ally){ally.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,160,1));}for(PotionEffectType type:java.util.List.of(PotionEffectType.POISON,PotionEffectType.SLOWNESS,PotionEffectType.WEAKNESS))p.removePotionEffect(type);}
    private boolean cast(Player p,String key,long seconds){if(!allowed(p))return false;if(!plugin.cooldowns().ready(p.getUniqueId(),key)){long ms=plugin.cooldowns().remainingMillis(p.getUniqueId(),key);p.sendActionBar(net.kyori.adventure.text.Component.text("Ability ready in "+String.format("%.1f",ms/1000.0)+"s",net.kyori.adventure.text.format.NamedTextColor.RED));return false;}plugin.cooldowns().start(p.getUniqueId(),key,seconds);return true;}
    private boolean allowed(Player p){return !plugin.getConfig().getStringList("settings.world-blacklist").contains(p.getWorld().getName());}
    private void pulse(Player p){double damage=plugin.getConfig().getDouble("abilities.poseidon-pulse.damage",7);p.getWorld().spawnParticle(Particle.SPLASH,p.getLocation(),50,1,1,1,.2);p.getWorld().playSound(p.getLocation(),Sound.ITEM_TRIDENT_RIPTIDE_1,1,1);for(Entity entity:p.getNearbyEntities(5,3,5))if(entity instanceof LivingEntity target&&target!=p){if(!canHit(p,target))continue;target.damage(damage,p);target.setVelocity(target.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(1.1).setY(.35));}}
    private void slam(Player p){double radius=plugin.getConfig().getDouble("abilities.infernal-slam.radius",5),damage=plugin.getConfig().getDouble("abilities.infernal-slam.damage",8);p.getWorld().spawnParticle(Particle.FLAME,p.getLocation(),70,1,.2,1,.08);p.getWorld().spawnParticle(Particle.LAVA,p.getLocation(),18,1,.2,1);p.getWorld().playSound(p.getLocation(),Sound.ENTITY_GENERIC_EXPLODE,1,.7f);for(Entity e:p.getNearbyEntities(radius,3,radius))if(e instanceof LivingEntity t&&t!=p&&canHit(p,t)){t.damage(damage,p);t.setFireTicks(60);t.setVelocity(t.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(1.5).setY(.6));}}
    private void roots(Player p){double radius=plugin.getConfig().getDouble("abilities.nature-roots.radius",4);p.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,p.getLocation(),35,1,.5,1);for(Entity e:p.getNearbyEntities(radius,2,radius))if(e instanceof LivingEntity t&&t!=p&&canHit(p,t)){t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,80,5));t.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST,80,128));t.getWorld().spawnParticle(Particle.BLOCK,t.getLocation(),18,.4,.5,.4,Material.ROOTED_DIRT.createBlockData());}}
    private void starfall(Player p){
        Location center=p.getLocation(); double radius=6.5;
        p.getWorld().spawnParticle(Particle.CRIT,center,90,1.2,.5,1.2,.35);
        p.getWorld().spawnParticle(Particle.ENCHANT,center,100,1.4,1.1,1.4,.8);
        p.getWorld().playSound(center,Sound.ITEM_MACE_SMASH_GROUND,1.2f,.75f);
        for(Entity entity:p.getNearbyEntities(radius,4,radius))if(entity instanceof LivingEntity target&&target!=p&&canHit(p,target)){
            target.damage(12.0,p); target.setVelocity(target.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.45).setY(.85));
            target.setFireTicks(Math.max(target.getFireTicks(),40));
        }
    }
    private void sovereignArc(Player p){
        Location eye=p.getEyeLocation(); Vector direction=eye.getDirection().normalize();
        p.getWorld().playSound(p.getLocation(),Sound.ENTITY_PLAYER_ATTACK_SWEEP,1.2f,.65f);
        java.util.Set<java.util.UUID> hit=new java.util.HashSet<>();
        for(int step=1;step<=7;step++){
            Location point=eye.clone().add(direction.clone().multiply(step));
            p.getWorld().spawnParticle(Particle.SWEEP_ATTACK,point,2,.25,.25,.25,0);
            for(Entity entity:p.getWorld().getNearbyEntities(point,1.15,1.15,1.15))if(entity instanceof LivingEntity target&&target!=p&&hit.add(target.getUniqueId())&&canHit(p,target)){
                target.damage(10.0,p); target.setVelocity(direction.clone().multiply(1.05).setY(.25));
            }
        }
    }
    private void cleavingImpact(Player p){
        Location at=p.getLocation(); p.getWorld().playSound(at,Sound.ENTITY_GENERIC_EXPLODE,1.1f,.9f);
        p.getWorld().spawnParticle(Particle.SWEEP_ATTACK,at.clone().add(0,1,0),24,2,.6,2,.15);
        for(Entity entity:p.getNearbyEntities(4.5,3,4.5))if(entity instanceof LivingEntity target&&target!=p&&canHit(p,target)){
            target.damage(11.0,p); target.setVelocity(target.getLocation().toVector().subtract(at.toVector()).normalize().multiply(1.35).setY(.55));
        }
    }
    private void aegisPulse(Player p){
        Location at=p.getLocation(); p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,100,2));
        p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION,160,2));
        p.getWorld().spawnParticle(Particle.WAX_ON,at,90,1.5,1,1.5,.2);
        p.getWorld().playSound(at,Sound.ITEM_SHIELD_BLOCK,1.2f,.7f);
        for(Entity entity:p.getNearbyEntities(4,3,4))if(entity instanceof LivingEntity target&&target!=p&&canHit(p,target))
            target.setVelocity(target.getLocation().toVector().subtract(at.toVector()).normalize().multiply(1.5).setY(.45));
    }
    private boolean canHit(Player p,LivingEntity t){if(t instanceof Player)return plugin.getConfig().getBoolean("settings.ability-pvp",true);return plugin.getConfig().getBoolean("settings.ability-pve",true);}
    @EventHandler(ignoreCancelled=true) public void onBowShoot(EntityShootBowEvent e){
        if(!(e.getEntity() instanceof Player p)||!(e.getProjectile() instanceof Arrow arrow))return;
        String weaponId=plugin.items().id(e.getBow());
        if("storm_bow".equals(weaponId))arrow.getPersistentDataContainer().set(new NamespacedKey(plugin,"storm_arrow"),org.bukkit.persistence.PersistentDataType.BYTE,(byte)1);
        if("imperium_bow".equals(weaponId)||"imperium_crossbow".equals(weaponId))arrow.getPersistentDataContainer().set(new NamespacedKey(plugin,"imperium_weapon_arrow"),org.bukkit.persistence.PersistentDataType.STRING,weaponId);
    }
    @EventHandler(ignoreCancelled=true) public void onProjectileHit(ProjectileHitEvent e){
        if(e.getEntity() instanceof Snowball b && b.getShooter() instanceof Player p && b.getPersistentDataContainer().has(new NamespacedKey(plugin,"void_bolt"),org.bukkit.persistence.PersistentDataType.BYTE)){if(e.getHitEntity() instanceof LivingEntity target&&target!=p&&canHit(p,target)){target.damage(plugin.getConfig().getDouble("abilities.void-projectile.damage",9),p);target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER,50,0));}b.getWorld().spawnParticle(Particle.PORTAL,b.getLocation(),35,.5,.5,.5,.2);b.getWorld().playSound(b.getLocation(),Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE,.7f,1.4f);return;}
        if(e.getEntity() instanceof Arrow arrow && arrow.getPersistentDataContainer().has(new NamespacedKey(plugin,"storm_arrow"),org.bukkit.persistence.PersistentDataType.BYTE)){Location at=arrow.getLocation();arrow.getWorld().strikeLightningEffect(at);arrow.getWorld().spawnParticle(Particle.ELECTRIC_SPARK,at,30,.5,.5,.5,.1);if(e.getHitEntity() instanceof LivingEntity target && arrow.getShooter() instanceof Player shooter && target!=shooter && canHit(shooter,target))target.damage(6.0,shooter);}
        if(e.getEntity() instanceof Arrow arrow){
            String weapon=arrow.getPersistentDataContainer().get(new NamespacedKey(plugin,"imperium_weapon_arrow"),org.bukkit.persistence.PersistentDataType.STRING);
            if(weapon!=null){
                Location at=arrow.getLocation(); arrow.getWorld().spawnParticle(weapon.equals("imperium_bow")?Particle.CRIT:Particle.END_ROD,at,35,.45,.45,.45,.12);
                arrow.getWorld().playSound(at,Sound.BLOCK_AMETHYST_BLOCK_CHIME,.8f,1.6f);
                if(arrow.getShooter() instanceof Player shooter){
                    if(e.getHitEntity() instanceof LivingEntity hit&&hit!=shooter&&canHit(shooter,hit))hit.damage(weapon.equals("imperium_crossbow")?12.0:9.0,shooter);
                    if(weapon.equals("imperium_crossbow"))for(Entity nearby:arrow.getWorld().getNearbyEntities(at,2.8,2.8,2.8))if(nearby instanceof LivingEntity target&&target!=shooter&&target!=e.getHitEntity()&&canHit(shooter,target))target.damage(5.0,shooter);
                }
            }
        }
    }
    private static final class ComponentText {static net.kyori.adventure.text.Component msg(String s){return net.kyori.adventure.text.minimessage.MiniMessage.miniMessage().deserialize(s);}}
}
