package com.imperium.opequipment.manager;

import com.imperium.opequipment.OPEquipment;
import java.util.Locale;
import java.util.Set;

public final class EventManager {
    private static final Set<String> EVENTS=Set.of("newyear","christmas","elf");
    private final OPEquipment plugin;
    public EventManager(OPEquipment plugin) { this.plugin=plugin; }
    public void reload() { }
    public boolean isActive(String event) { return EVENTS.contains(event.toLowerCase(Locale.ROOT)) && plugin.getConfig().getBoolean("seasonal-events."+event.toLowerCase(Locale.ROOT)+".enabled",false); }
    public boolean setActive(String event, boolean active) {
        String key=event.toLowerCase(Locale.ROOT); if(!EVENTS.contains(key)) return false;
        plugin.getConfig().set("seasonal-events."+key+".enabled",active); plugin.saveConfig(); return true;
    }
    public Set<String> names() { return EVENTS; }
}
