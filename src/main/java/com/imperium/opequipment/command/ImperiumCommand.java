package com.imperium.opequipment.command;

import com.imperium.opequipment.OPEquipment;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.*;
import java.util.stream.Collectors;

public final class ImperiumCommand implements CommandExecutor, TabCompleter {
    private final OPEquipment plugin;
    public ImperiumCommand(OPEquipment plugin){this.plugin=plugin;}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(args.length==0||args[0].equalsIgnoreCase("help")){help(sender);return true;}
        switch(args[0].toLowerCase(Locale.ROOT)){
            case "list" -> {sender.sendMessage(Component.text("Imperium equipment IDs:",NamedTextColor.GOLD));plugin.items().ids().forEach(id->sender.sendMessage(Component.text(" • "+id,NamedTextColor.GRAY)));}
            case "give" -> {if(!sender.hasPermission("imperium.give")){deny(sender);return true;}if(args.length<3){usage(sender,"give <player> <item>");return true;}Player target=Bukkit.getPlayerExact(args[1]);ItemStack item=plugin.items().create(args[2]);if(target==null||item==null){sender.sendMessage(Component.text("Player or item ID not found. Use /imperium list.",NamedTextColor.RED));return true;}target.getInventory().addItem(item).values().forEach(drop->target.getWorld().dropItemNaturally(target.getLocation(),drop));sender.sendMessage(Component.text("Gave "+args[2]+" to "+target.getName()+".",NamedTextColor.GREEN));}
            case "giveall" -> {if(!sender.hasPermission("imperium.give")){deny(sender);return true;}if(args.length<3){usage(sender,"giveall <player> <legendary|newyear|santa|elf>");return true;}Player target=Bukkit.getPlayerExact(args[1]);String set=args[2].toLowerCase(Locale.ROOT);if(target==null||!Set.of("legendary","newyear","santa","elf").contains(set)){sender.sendMessage(Component.text("Invalid player or set.",NamedTextColor.RED));return true;}for(String id:plugin.items().setIds(set)){ItemStack item=plugin.items().create(id);if(item!=null)target.getInventory().addItem(item).values().forEach(drop->target.getWorld().dropItemNaturally(target.getLocation(),drop));}sender.sendMessage(Component.text("Gave the "+set+" set to "+target.getName()+".",NamedTextColor.GREEN));}
            case "reload" -> {if(!sender.hasPermission("imperium.admin")){deny(sender);return true;}plugin.reloadPlugin();sender.sendMessage(Component.text("Imperium Equipment configuration reloaded.",NamedTextColor.GREEN));}
            case "recipes" -> sender.sendMessage(Component.text("Crafting recipes are registered at startup and when configuration is reloaded. Seasonal recipes require their event to be active.",NamedTextColor.GRAY));
            case "event" -> event(sender,args);
            case "cooldowns" -> cooldowns(sender,args);
            case "test" -> test(sender,args);
            case "reset" -> {if(!sender.hasPermission("imperium.admin")){deny(sender);return true;}if(args.length<2){usage(sender,"reset <player>");return true;}Player p=Bukkit.getPlayerExact(args[1]);if(p==null){sender.sendMessage(Component.text("Player must be online.",NamedTextColor.RED));return true;}plugin.cooldowns().clear(p.getUniqueId());sender.sendMessage(Component.text("Cleared cooldowns for "+p.getName()+".",NamedTextColor.GREEN));}
            default -> help(sender);
        }return true;
    }
    private void event(CommandSender s,String[] a){if(!s.hasPermission("imperium.event")){deny(s);return;}if(a.length<2){usage(s,"event <start|stop|status> [newyear|christmas|elf]");return;}if(a[1].equalsIgnoreCase("status")){for(String event:plugin.events().names())s.sendMessage(Component.text(event+": "+(plugin.events().isActive(event)?"ACTIVE":"inactive"),plugin.events().isActive(event)?NamedTextColor.GREEN:NamedTextColor.GRAY));return;}if(a.length<3){usage(s,"event <start|stop> <newyear|christmas|elf>");return;}boolean active=a[1].equalsIgnoreCase("start");if(!active&&!a[1].equalsIgnoreCase("stop")){usage(s,"event <start|stop|status> [event]");return;}if(!plugin.events().setActive(a[2],active)){s.sendMessage(Component.text("Unknown event.",NamedTextColor.RED));return;}plugin.reloadPlugin();Bukkit.broadcast(Component.text("Imperium event "+a[2]+" is now "+(active?"active":"inactive")+".",NamedTextColor.GOLD));}
    private void cooldowns(CommandSender s,String[] a){Player p=a.length>1?Bukkit.getPlayerExact(a[1]):(s instanceof Player pl?pl:null);if(p==null){s.sendMessage(Component.text("Specify an online player.",NamedTextColor.RED));return;}Map<String,Long> map=plugin.cooldowns().snapshot(p.getUniqueId());if(map.isEmpty()){s.sendMessage(Component.text("No active cooldowns.",NamedTextColor.GRAY));return;}map.forEach((k,v)->s.sendMessage(Component.text(k+": "+String.format(Locale.US,"%.1fs",v/1000.0),NamedTextColor.YELLOW)));}
    private void test(CommandSender s,String[] a){if(!s.hasPermission("imperium.test")){deny(s);return;}if(!(s instanceof Player p)){s.sendMessage("Only players can test abilities.");return;}if(a.length<2){usage(s,"test <midnight|miracle|void|slam|roots|poseidon>");return;}String item=switch(a[1].toLowerCase(Locale.ROOT)){case "midnight"->"newyear_chestplate";case "miracle"->"santa_chestplate";case "void"->"void_sword";case "slam"->"infernal_hammer";case "roots"->"natures_wrath";case "poseidon"->"poseidons_trident";default->null;};if(item==null){s.sendMessage(Component.text("Unknown test ability.",NamedTextColor.RED));return;}if(a[1].equalsIgnoreCase("midnight")||a[1].equalsIgnoreCase("miracle")){String set=a[1].equalsIgnoreCase("midnight")?"newyear":"santa";for(String piece:plugin.items().setIds(set)){ItemStack stack=plugin.items().create(piece);if(stack!=null)p.getInventory().addItem(stack).values().forEach(drop->p.getWorld().dropItemNaturally(p.getLocation(),drop));}s.sendMessage(Component.text("Full "+set+" test set added. Equip it and press swap-hands to activate the set ability.",NamedTextColor.GREEN));return;}p.getInventory().addItem(plugin.items().create(item)).values().forEach(drop->p.getWorld().dropItemNaturally(p.getLocation(),drop));s.sendMessage(Component.text("Test item added to your inventory.",NamedTextColor.GREEN));}
    private void help(CommandSender s){
        s.sendMessage(Component.text("✦ IMPERIUM SMP — EQUIPMENT GUIDE ✦",NamedTextColor.GOLD));
        s.sendMessage(Component.text("PLAYER COMMANDS",NamedTextColor.YELLOW));
        s.sendMessage(Component.text("/imphelp — show this guide | /imperium list — list item IDs | /imperium recipes — crafting info",NamedTextColor.GRAY));
        s.sendMessage(Component.text("ABILITY CONTROLS",NamedTextColor.YELLOW));
        s.sendMessage(Component.text("Right-click: Void Sword projectile, Poseidon's Trident pulse, Starfall Mace shockwave, Sovereign Blade arc.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("Sneak + right-click: Void Sword blink, Waraxe cleave, Aegis Shield pulse, Infernal Hammer slam, Nature's Wrath roots.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("Offhand shield works too. Spear uses its native Lunge IV thrust. Bow and crossbow empower their arrows.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("Swap hands with a complete New Year's or Santa set equipped to activate its set ability.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("SIGNATURE WEAPONS",NamedTextColor.YELLOW));
        s.sendMessage(Component.text("rare_mace — Density VII, Wind Burst II, Breach IV, Smite VI, Bane VI, Fire Aspect II, Unbreaking V and Mending; right-click shockwave.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("imperium_sword — Sharpness X and Sovereign Arc. imperium_axe — Sharpness IX, Efficiency VII and Cleaving Impact.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("imperium_spear — Lunge IV, Sharpness VIII and Impaling VII. imperium_shield — Aegis Pulse and defensive enchants.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("imperium_bow — Power VIII, Flame and empowered arrows. imperium_crossbow — Quick Charge V, Piercing VII, Multishot II and splash damage.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("ARMOR",NamedTextColor.YELLOW));
        s.sendMessage(Component.text("Legendary is permanent. New Year's, Santa and Elf sets are event-crafted; acquired pieces remain usable after events.",NamedTextColor.GRAY));
        s.sendMessage(Component.text("ADMIN COMMANDS",NamedTextColor.YELLOW));
        for(String line:List.of("/imperium give <player> <item-id>","/imperium giveall <player> <legendary|newyear|santa|elf>","/imperium event <start|stop|status> <newyear|christmas|elf>","/imperium test <midnight|miracle|void|slam|roots|poseidon>","/imperium cooldowns [player]","/imperium reload"))s.sendMessage(Component.text(line,NamedTextColor.GRAY));
        s.sendMessage(Component.text("The Imperium resource pack is mandatory. Accept it and wait for successful loading.",NamedTextColor.RED));
    }
    private void usage(CommandSender s,String text){s.sendMessage(Component.text("Usage: /imperium "+text,NamedTextColor.YELLOW));}
    private void deny(CommandSender s){s.sendMessage(Component.text("You don't have permission.",NamedTextColor.RED));}
    @Override public List<String> onTabComplete(CommandSender s,Command c,String a,String[] args){if(args.length==1)return filter(List.of("help","list","give","giveall","recipes","event","test","cooldowns","reload","reset"),args[0]);if(args[0].equalsIgnoreCase("give")&&args.length==2)return null;if(args[0].equalsIgnoreCase("give")&&args.length==3)return filter(plugin.items().ids(),args[2]);if(args[0].equalsIgnoreCase("giveall")&&args.length==3)return filter(List.of("legendary","newyear","santa","elf"),args[2]);if(args[0].equalsIgnoreCase("event")&&args.length==2)return filter(List.of("start","stop","status"),args[1]);if(args[0].equalsIgnoreCase("event")&&args.length==3)return filter(plugin.events().names(),args[2]);if(args[0].equalsIgnoreCase("test")&&args.length==2)return filter(List.of("midnight","miracle","void","slam","roots","poseidon"),args[1]);return Collections.emptyList();}
    private List<String> filter(Collection<String> values,String prefix){return values.stream().filter(v->v.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))).sorted().collect(Collectors.toList());}
}
