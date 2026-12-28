package com.imperium.opequipment;

import com.imperium.opequipment.command.ImperiumCommand;
import com.imperium.opequipment.item.ItemFactory;
import com.imperium.opequipment.listener.AbilityListener;
import com.imperium.opequipment.listener.ArmorListener;
import com.imperium.opequipment.listener.ToolListener;
import com.imperium.opequipment.listener.ResourcePackListener;
import com.imperium.opequipment.manager.CooldownManager;
import com.imperium.opequipment.manager.EventManager;
import com.imperium.opequipment.recipe.RecipeManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class OPEquipment extends JavaPlugin {
    private static OPEquipment instance;
    private ItemFactory itemFactory;
    private CooldownManager cooldowns;
    private EventManager events;
    private MiniMessage miniMessage;
    private NamespacedKey itemIdKey;

    @Override public void onEnable() {
        instance = this;
        saveDefaultConfig();
        miniMessage = MiniMessage.miniMessage();
        itemIdKey = new NamespacedKey(this, "equipment_id");
        cooldowns = new CooldownManager(this);
        events = new EventManager(this);
        itemFactory = new ItemFactory(this);
        new RecipeManager(this, itemFactory, events).registerAll();
        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getServer().getPluginManager().registerEvents(new ArmorListener(this), this);
        getServer().getPluginManager().registerEvents(new ToolListener(this), this);
        getServer().getPluginManager().registerEvents(new ResourcePackListener(this), this);
        ImperiumCommand command = new ImperiumCommand(this);
        if (getCommand("imperium") != null) {
            getCommand("imperium").setExecutor(command);
            getCommand("imperium").setTabCompleter(command);
        }
        getLogger().info("Imperium Equipment enabled for Imperium SMP.");
    }

    @Override public void onDisable() { cooldowns.clearAll(); instance = null; }
    public static OPEquipment get() { return instance; }
    public ItemFactory items() { return itemFactory; }
    public CooldownManager cooldowns() { return cooldowns; }
    public EventManager events() { return events; }
    public MiniMessage miniMessage() { return miniMessage; }
    public NamespacedKey itemIdKey() { return itemIdKey; }
    public void reloadPlugin() {
        reloadConfig();
        events.reload();
        new RecipeManager(this, itemFactory, events).registerAll();
    }
}
