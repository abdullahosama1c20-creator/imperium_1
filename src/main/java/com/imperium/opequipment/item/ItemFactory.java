package com.imperium.opequipment.item;

import com.imperium.opequipment.OPEquipment;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public final class ItemFactory {
    private final OPEquipment plugin;
    private final Map<String, Definition> definitions = new LinkedHashMap<>();
    public ItemFactory(OPEquipment plugin) { this.plugin = plugin; registerDefinitions(); }

    private void registerDefinitions() {
        armorSet("legendary", "Legendary", Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, null);
        armorSet("newyear", "New Year's", Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Color.fromRGB(31, 22, 48));
        armorSet("santa", "Santa", Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Color.fromRGB(170, 28, 38));
        armorSet("elf", "Elf", Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Color.fromRGB(34, 112, 62));
        add("void_sword", "Void Sword", Material.NETHERITE_SWORD, NamedTextColor.DARK_PURPLE, "Right-click: launch a void bolt.", "Sneak + right-click: blink forward.");
        add("titan_pickaxe", "Titan Pickaxe", Material.NETHERITE_PICKAXE, NamedTextColor.GOLD, "Haste II while held.", "Sneak + right-click: excavate a 3x3 face.");
        add("lumberjack_axe", "Lumberjack Axe", Material.NETHERITE_AXE, NamedTextColor.GREEN, "Breaks connected tree logs.", "Enhanced durability.");
        add("storm_bow", "Storm Bow", Material.BOW, NamedTextColor.AQUA, "Arrows call down lightning on impact.", "Powerful storm weapon.");
        add("poseidons_trident", "Poseidon's Trident", Material.TRIDENT, NamedTextColor.BLUE, "Right-click: release a water pulse.", "Improved underwater combat.");
        add("infernal_hammer", "Infernal Hammer", Material.NETHERITE_AXE, NamedTextColor.RED, "Sneak + right-click: infernal ground slam.");
        add("natures_wrath", "Nature's Wrath", Material.DIAMOND_HOE, NamedTextColor.DARK_GREEN, "Sneak + right-click: entangle nearby enemies.");
        add("excavator", "Excavator", Material.NETHERITE_SHOVEL, NamedTextColor.YELLOW, "Sneak + right-click: excavate a 3x3 face.");

        // Imperium's signature custom-textured weapon collection.
        add("rare_mace", "Imperium Relic: Starfall", Material.MACE, NamedTextColor.GOLD,
                "A rare relic reserved for the worthy.", "Density VII • Wind Burst II • Breach IV", "Right-click: unleash a charged shockwave.");
        add("imperium_sword", "Imperium Sovereign Blade", Material.NETHERITE_SWORD, NamedTextColor.GOLD,
                "The blade of the Imperium throne.", "Right-click: Sovereign Arc.");
        add("imperium_axe", "Imperium Waraxe", Material.NETHERITE_AXE, NamedTextColor.RED,
                "A brutal weapon forged for conquest.", "Sneak + right-click: Cleaving Impact.");
        add("imperium_spear", "Imperium Sky-Piercer", Material.DIAMOND_SPEAR, NamedTextColor.AQUA,
                "A custom-forged spear built for the charge.", "Lunge forward to pierce your target.");
        add("imperium_shield", "Imperium Aegis", Material.SHIELD, NamedTextColor.BLUE,
                "The unbreakable emblem of Imperium.", "Sneak + right-click: Aegis Pulse.");
        add("imperium_bow", "Imperium Longbow", Material.BOW, NamedTextColor.GREEN,
                "A precision bow with devastating shots.", "Arrows carry Imperium force.");
        add("imperium_crossbow", "Imperium Repeater", Material.CROSSBOW, NamedTextColor.LIGHT_PURPLE,
                "A rapid, piercing crossbow.", "Sneak + right-click: load an empowered volley.");
    }
    private void armorSet(String set, String display, Material h, Material c, Material l, Material b, Color color) {
        addArmor(set+"_helmet", display+" Helmet", h, color); addArmor(set+"_chestplate", display+" Chestplate", c, color);
        addArmor(set+"_leggings", display+" Leggings", l, color); addArmor(set+"_boots", display+" Boots", b, color);
    }
    private void addArmor(String id, String name, Material material, Color color) {
        Definition d = new Definition(id, name, material, NamedTextColor.GOLD, List.of("Custom Imperium armor.", "Wear the complete set for its set bonus."), color);
        definitions.put(id, d);
    }
    private void add(String id, String name, Material material, NamedTextColor color, String... lore) {
        definitions.put(id, new Definition(id, name, material, color, Arrays.asList(lore), null));
    }
    public ItemStack create(String id) {
        Definition d = definitions.get(id.toLowerCase(Locale.ROOT)); if (d == null) return null;
        ItemStack stack = new ItemStack(d.material()); ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(d.name(), d.color()).decorate(net.kyori.adventure.text.format.TextDecoration.BOLD));
        List<Component> lore = new ArrayList<>(); lore.add(Component.text("IMPERIUM SMP", NamedTextColor.DARK_GRAY));
        for (String line : d.lore()) lore.add(Component.text(line, NamedTextColor.GRAY));
        meta.lore(lore); meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(plugin.itemIdKey(), PersistentDataType.STRING, d.id());
        if (meta instanceof LeatherArmorMeta leather && d.leatherColor() != null) leather.setColor(d.leatherColor());
        if (d.id().startsWith("legendary_")) meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        if (d.id().endsWith("_sword")) meta.addEnchant(Enchantment.SHARPNESS, 7, true);
        if (d.id().equals("titan_pickaxe") || d.id().equals("excavator")) meta.addEnchant(Enchantment.EFFICIENCY, 6, true);

        // Custom item model keys are supplied by the mandatory Imperium resource pack.
        if (Set.of("rare_mace", "imperium_sword", "imperium_axe", "imperium_spear", "imperium_shield", "imperium_bow", "imperium_crossbow").contains(d.id())) {
            meta.setItemModel(new org.bukkit.NamespacedKey(plugin, d.id()));
        }
        switch (d.id()) {
            case "rare_mace" -> {
                meta.addEnchant(Enchantment.DENSITY, 7, true);
                meta.addEnchant(Enchantment.WIND_BURST, 2, true);
                meta.addEnchant(Enchantment.BREACH, 4, true);
                meta.addEnchant(Enchantment.SMITE, 6, true);
                meta.addEnchant(Enchantment.BANE_OF_ARTHROPODS, 6, true);
                meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                meta.addEnchant(Enchantment.UNBREAKING, 5, true);
                meta.addEnchant(Enchantment.MENDING, 1, true);
            }
            case "imperium_sword" -> {
                meta.addEnchant(Enchantment.SHARPNESS, 10, true); meta.addEnchant(Enchantment.FIRE_ASPECT, 3, true);
                meta.addEnchant(Enchantment.LOOTING, 5, true); meta.addEnchant(Enchantment.SWEEPING_EDGE, 5, true);
                meta.addEnchant(Enchantment.UNBREAKING, 5, true); meta.addEnchant(Enchantment.MENDING, 1, true);
            }
            case "imperium_axe" -> {
                meta.addEnchant(Enchantment.SHARPNESS, 9, true); meta.addEnchant(Enchantment.EFFICIENCY, 7, true);
                meta.addEnchant(Enchantment.FORTUNE, 5, true); meta.addEnchant(Enchantment.UNBREAKING, 5, true);
                meta.addEnchant(Enchantment.MENDING, 1, true);
            }
            case "imperium_spear" -> {
                meta.addEnchant(Enchantment.LUNGE, 4, true); meta.addEnchant(Enchantment.SHARPNESS, 8, true);
                meta.addEnchant(Enchantment.IMPALING, 7, true); meta.addEnchant(Enchantment.UNBREAKING, 5, true);
                meta.addEnchant(Enchantment.MENDING, 1, true);
            }
            case "imperium_shield" -> {
                meta.addEnchant(Enchantment.UNBREAKING, 5, true); meta.addEnchant(Enchantment.MENDING, 1, true);
                meta.addEnchant(Enchantment.THORNS, 4, true);
            }
            case "imperium_bow" -> {
                meta.addEnchant(Enchantment.POWER, 8, true); meta.addEnchant(Enchantment.PUNCH, 4, true);
                meta.addEnchant(Enchantment.FLAME, 1, true); meta.addEnchant(Enchantment.INFINITY, 1, true);
                meta.addEnchant(Enchantment.UNBREAKING, 5, true);
            }
            case "imperium_crossbow" -> {
                meta.addEnchant(Enchantment.QUICK_CHARGE, 5, true); meta.addEnchant(Enchantment.PIERCING, 7, true);
                meta.addEnchant(Enchantment.MULTISHOT, 2, true); meta.addEnchant(Enchantment.UNBREAKING, 5, true);
                meta.addEnchant(Enchantment.MENDING, 1, true);
            }
        }
        stack.setItemMeta(meta);
        // Unsafe additions intentionally preserve mutually-exclusive OP enchantment combinations.
        if (d.id().equals("rare_mace")) {
            stack.addUnsafeEnchantment(Enchantment.DENSITY, 7);
            stack.addUnsafeEnchantment(Enchantment.WIND_BURST, 2);
            stack.addUnsafeEnchantment(Enchantment.BREACH, 4);
            stack.addUnsafeEnchantment(Enchantment.SMITE, 6);
            stack.addUnsafeEnchantment(Enchantment.BANE_OF_ARTHROPODS, 6);
            stack.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 2);
            stack.addUnsafeEnchantment(Enchantment.UNBREAKING, 5);
            stack.addUnsafeEnchantment(Enchantment.MENDING, 1);
        }
        if (d.id().equals("imperium_crossbow")) {
            stack.addUnsafeEnchantment(Enchantment.QUICK_CHARGE, 5);
            stack.addUnsafeEnchantment(Enchantment.PIERCING, 7);
            stack.addUnsafeEnchantment(Enchantment.MULTISHOT, 2);
            stack.addUnsafeEnchantment(Enchantment.UNBREAKING, 5);
            stack.addUnsafeEnchantment(Enchantment.MENDING, 1);
        }
        return stack;
    }
    public String id(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) return null;
        return stack.getItemMeta().getPersistentDataContainer().get(plugin.itemIdKey(), PersistentDataType.STRING);
    }
    public Set<String> ids() { return Collections.unmodifiableSet(definitions.keySet()); }
    public boolean isSetPiece(ItemStack stack, String set) { String id=id(stack); return id != null && id.startsWith(set.toLowerCase(Locale.ROOT)+"_"); }
    public List<String> setIds(String set) { return definitions.keySet().stream().filter(id -> id.startsWith(set.toLowerCase(Locale.ROOT)+"_") && (id.endsWith("helmet")||id.endsWith("chestplate")||id.endsWith("leggings")||id.endsWith("boots"))).toList(); }
    private record Definition(String id, String name, Material material, NamedTextColor color, List<String> lore, Color leatherColor) {}
}
