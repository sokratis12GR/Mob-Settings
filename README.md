# Mob Settings

**Customize mob drops, spawning, stats, damage, experience and despawning in Minecraft, for both vanilla and modded mobs!**

Mob Settings is a lightweight, highly configurable mod that gives you control over how mobs behave in your world, through an in-game config screen or a simple config file.

Want zombies to drop diamonds, bats to spawn on beaches, creepers to stop spawning in plains, blazes to appear only in one modded dimension, tankier skeletons, mobs that take double damage in the Nether, or double experience there too? Mob Settings makes it possible.

## Features

*   **Custom drops**: remove items from a mob's loot, or add extra drops with a custom chance, amount, Looting support and item data.
*   **Custom spawning**: remove, reduce or add natural biome spawns, change spawn group sizes, and restrict spawns by light level.
*   **Per-dimension rules**: set spawns, attributes, damage and experience differently in each dimension.
*   **Attribute, damage and experience control**: override a mob's health, speed, armor, damage and size, multiply damage dealt/taken, and multiply experience dropped. Experience multipliers are applied last, so they work on top of other mods.
*   **Despawn ranges**: choose how far from players a mob can be before it despawns. Persistent mobs, such as name-tagged ones, are never removed.
*   **Entity and biome tags**: target whole groups of mobs or biomes, or every mob/biome from a given mod.
*   **In-game config screen**: edit everything from the Mods menu with searchable ID lists and dedicated item/entity data editors. Copy and paste rule lines (even between lists or straight from the .toml file), build lines with "Add from list" from a mob's loot table or spawns, and get asked before leaving with unsaved changes.
*   **Server friendly**: on a server, only operators can open the config screen, since the rules there are the server's.
*   **Works with modded mobs**: anything registered in the game can be configured by its ID.

## Commands

All commands need operator permission.

*   `/mobsettings inspect [target]`: shows the mob you're looking at (or a selector's target): its category, dimension, biome, whether it despawns, its attributes against their defaults, and the Mob Settings rules that apply to it.
*   `/mobsettings inspect type <entity>`: shows a mob type's category and rules without needing a live mob.
*   `/mobsettings spawns`: lists where mobs spawn, per dimension (or `all`), with clickable pages.
*   `/mobsettings drops <entity>`: lists every item a mob's loot table can drop.

**Experimental:** turn on `experimentalInspectScreen` (off by default) to make `/mobsettings inspect` open a screen with the mob in 3D and tabs for its overview, equipment, spawns, drops and rules. It may change or break between versions.

## Requirements

*   [TheDragonLib](https://www.curseforge.com/minecraft/mc-mods/thedragonlib) 1.5.0 or newer, on both the client and the server.

## Documentation

See the **[wiki](https://github.com/sokratis12GR/Mob-Settings/wiki)** for the full rule syntax, config reference and examples for every setting.

## Legacy Version: Minecraft 1.12

Mob Settings started as a mod for customizing vanilla mobs using individual Forge configuration sections. See the [wiki](https://github.com/sokratis12GR/Mob-Settings/wiki/Legacy-Version-1.12) for details.

**Take control of your mobs, customize your world's spawning, and make Minecraft your own!**
