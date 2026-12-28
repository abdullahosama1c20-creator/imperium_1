# Imperium Equipment

A Paper 1.21.11 plugin for Imperium SMP. Requires Java 21 and Paper 1.21.11.

## Build

```bash
mvn clean package
```

The output is `target/ImperiumEquipment.jar`. Paper API is a provided dependency and must not be bundled into the plugin.

## Install

1. Build the project or download the JAR from the GitHub Actions artifact.
2. Put `ImperiumEquipment.jar` in the server's `plugins` directory.
3. Start the server once to generate `plugins/ImperiumEquipment/config.yml`.
4. Restart after changing configuration if required, or use `/imperium reload`.

## Commands

- `/imperium help`
- `/imperium list`
- `/imperium give <player> <item-id>`
- `/imperium giveall <player> <set>`
- `/imperium recipes`
- `/imperium event start <newyear|christmas|elf>`
- `/imperium event stop <newyear|christmas|elf>`
- `/imperium event status`
- `/imperium test <midnight|miracle|void|slam|roots|poseidon>`
- `/imperium cooldowns [player]`
- `/imperium reload`

Item IDs are listed by `/imperium list`. Seasonal items remain usable after an event ends; the event gates seasonal recipes, not ownership or use.

## Included equipment

Legendary armor (4 pieces); New Year's, Santa and Elf leather armor (4 pieces each); Void Sword, Titan Pickaxe, Lumberjack Axe, Storm Bow, Poseidon's Trident, Infernal Hammer, Nature's Wrath and Excavator.

## Notes

- Ability values and event availability are configurable in `config.yml`.
- Abilities respect the configured PvP/PvE switches and world blacklist.
- This project uses the public Paper API only; it does not use NMS.


## Mandatory custom resource pack

The project includes `Imperium-ResourcePack.zip` for Minecraft Java 1.21.11 (resource-pack format 75). Upload this ZIP to a direct HTTPS download host (not an HTML landing page), then set `resource-pack.url` in `plugins/ImperiumEquipment/config.yml` to that direct download URL. The included pack SHA-1 is `940ce2f2e3428bf0fdbfb7764a1a7532d9f3e6d2` and is pre-filled in the default config. If you rebuild or edit the pack, regenerate the SHA-1 and update the config.

The plugin requests the pack as required on every join. Declining, download failure, or reload failure results in a kick; reconnecting sends the prompt again. The Minecraft protocol reports successful application, not proof that a player manually inspected or retained the texture files.

### Added signature weapons

- `rare_mace`: Density VII, Wind Burst II, Breach IV, Smite VI, Bane of Arthropods VI, Fire Aspect II, Unbreaking V, Mending; right-click Starfall shockwave.
- `imperium_sword`, `imperium_axe`, `imperium_spear`, `imperium_shield`, `imperium_bow`, `imperium_crossbow`, all with unique custom item models and textures.
- `/imphelp` gives players an in-game guide to commands, weapons, enchantments, and ability controls.

**Before starting the live server:** configure a real public HTTPS pack URL. The default placeholder is intentionally rejected by the join enforcement listener.
