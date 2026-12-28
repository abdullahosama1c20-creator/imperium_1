package com.imperium.opequipment.listener;

import com.imperium.opequipment.OPEquipment;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

import java.util.Locale;
import java.util.UUID;

/** Enforces acceptance and successful application of the server's required resource pack. */
public final class ResourcePackListener implements Listener {
    private final OPEquipment plugin;
    private final UUID packId = UUID.nameUUIDFromBytes("imperium:required-resource-pack".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    public ResourcePackListener(OPEquipment plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("resource-pack.required", true)) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> sendPack(event.getPlayer()), 20L);
    }

    private void sendPack(Player player) {
        if (!player.isOnline()) return;
        String url = plugin.getConfig().getString("resource-pack.url", "").trim();
        String hash = plugin.getConfig().getString("resource-pack.sha1", "").trim().toLowerCase(Locale.ROOT);
        if (!url.startsWith("https://") || url.contains("YOUR-DIRECT-DOWNLOAD-URL") || !hash.matches("[0-9a-f]{40}")) {
            player.kick(Component.text("Imperium's required resource pack is not configured correctly. Please contact an administrator.", NamedTextColor.RED));
            plugin.getLogger().severe("Required resource pack is enabled but resource-pack.url / sha1 is not configured. Join rejected for " + player.getName());
            return;
        }
        Component prompt = Component.text("Imperium SMP requires its custom equipment textures. Accept and load this pack to play.", NamedTextColor.GOLD);
        try {
            player.setResourcePack(packId, url, hash, prompt, true);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().severe("Could not send required resource pack: " + ex.getMessage());
            player.kick(Component.text("Imperium's resource pack could not be sent. Please try again later.", NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onPackStatus(PlayerResourcePackStatusEvent event) {
        if (!plugin.getConfig().getBoolean("resource-pack.required", true)) return;
        if (!event.getID().equals(packId)) return;
        switch (event.getStatus()) {
            case DECLINED -> kick(event.getPlayer(), "You must accept Imperium SMP's required resource pack to join.");
            case FAILED_DOWNLOAD -> kick(event.getPlayer(), "Imperium's resource pack failed to download. Check your connection and rejoin.");
            case FAILED_RELOAD -> kick(event.getPlayer(), "Imperium's resource pack could not be applied. Rejoin and try again.");
            case INVALID_URL -> kick(event.getPlayer(), "Imperium's resource pack URL is invalid. Please contact an administrator.");
            case DISCARDED -> kick(event.getPlayer(), "Imperium's required resource pack was removed. Rejoin and load it again.");
            case SUCCESSFULLY_LOADED -> event.getPlayer().sendMessage(Component.text("Imperium textures loaded successfully. Welcome!", NamedTextColor.GREEN));
            default -> { /* ACCEPTED / DOWNLOADED are intermediate states; wait for SUCCESSFULLY_LOADED. */ }
        }
    }

    private void kick(Player player, String message) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) player.kick(Component.text(message, NamedTextColor.RED));
        });
    }
}
