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
