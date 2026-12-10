# LuckyBlock+ – Minecraft Lucky Block Plugin

LuckyBlock+ is a Minecraft server plugin (Paper/Spigot 1.21) that adds a craftable Lucky Block to your world. The Lucky Block is crafted from 8 gold ingots surrounding a dropper and appears as a dropper item named "Lucky Block" with a yellow question-mark style look. When a player breaks a placed Lucky Block, the plugin rolls a random outcome with four equally likely results (25% each): 5 diamonds drop, a charged creeper spawns, a Sharpness V diamond sword ("Lucky Blade") drops, or 3 primed TNT spawn. Every roll is logged to the server console so admins can track what players get.

## Install

1. Build the plugin from source with Maven (Java 21+): run `mvn package` in the project root. The jar is created as `target/plugin.jar`.
2. Copy `plugin.jar` into your server's `plugins/` folder.
3. Restart the server. The console will show: `Lucky Block enabled: craft with 8 gold ingots around a dropper.`

Requirements: a Paper (or compatible) server running Minecraft 1.21 or newer and Java 21 or newer.

## Use

1. Craft a Lucky Block: place 1 dropper in the center of a crafting table and surround it with 8 gold ingots (a full ring around the dropper).
2. Place the Lucky Block item in the world like any normal block.
3. Break the Lucky Block to trigger a random reward:
   - 25% chance: 5 diamonds drop at the block's location.
   - 25% chance: a charged creeper spawns at the block's location.
   - 25% chance: a Sharpness V diamond sword named "Lucky Blade" drops.
   - 25% chance: 3 primed TNT spawn with an 80-tick (4 second) fuse.
4. Right-clicking a placed Lucky Block does nothing destructive — it is cancelled and the player is told the block "wants to be broken".

Notes:

- Only blocks placed from the crafted Lucky Block item count; breaking a normal dropper gives a normal dropper drop.
- Breaking a Lucky Block drops no items itself (no dropper is returned), only the rolled reward.
- All outcomes are logged with the player's name, e.g. `Steve got 5 diamonds from a Lucky Block.`

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/68c5a3d4-0cba-466f-a03d-dfcffb63476a?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=68c5a3d4-0cba-466f-a03d-dfcffb63476a
