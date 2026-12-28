package com.imperium.opequipment.manager;

import com.imperium.opequipment.OPEquipment;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {
    private final OPEquipment plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();
    public CooldownManager(OPEquipment plugin) { this.plugin=plugin; }
    public boolean ready(UUID player, String ability) { return remainingMillis(player, ability) <= 0; }
    public void start(UUID player, String ability, long seconds) {
        double multiplier = Math.max(0.05, plugin.getConfig().getDouble("settings.cooldown-multiplier", 1.0));
        long duration = (long)(seconds * multiplier * 1000L);
        cooldowns.computeIfAbsent(player, k -> new ConcurrentHashMap<>()).put(ability, System.currentTimeMillis()+duration);
    }
    public long remainingMillis(UUID player, String ability) {
        return Math.max(0, cooldowns.getOrDefault(player, Map.of()).getOrDefault(ability, 0L)-System.currentTimeMillis());
    }
    public Map<String, Long> snapshot(UUID player) {
        Map<String,Long> result=new TreeMap<>(); cooldowns.getOrDefault(player,Map.of()).forEach((k,v)->{long r=v-System.currentTimeMillis();if(r>0)result.put(k,r);}); return result;
    }
    public void clear(UUID player) { cooldowns.remove(player); }
    public void clearAll() { cooldowns.clear(); }
}
