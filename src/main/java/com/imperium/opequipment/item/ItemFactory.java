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
        meta.lore(lore); meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(plugin.itemIdKey(), PersistentDataType.STRING, d.id());
        if (meta instanceof LeatherArmorMeta leather && d.leatherColor() != null) leather.setColor(d.leatherColor());
        if (d.id().startsWith("legendary_")) meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        if (d.id().endsWith("_sword")) meta.addEnchant(Enchantment.SHARPNESS, 7, true);
        if (d.id().equals("titan_pickaxe") || d.id().equals("excavator")) meta.addEnchant(Enchantment.EFFICIENCY, 6, true);
        stack.setItemMeta(meta); return stack;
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
