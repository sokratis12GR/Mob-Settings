package com.sofodev.mobsettings;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;
import java.util.function.UnaryOperator;

public final class MSConfig {
    private static final int CURRENT_VERSION = 2;
    public static final ModConfigSpec SPEC;
    // Defaults to the oldest version: a file from before this key existed gets the default filled in when it loads.
    private static final ModConfigSpec.IntValue CONFIG_VERSION;
    // The Minecraft data version that last wrote this file; missing means 1.21.1, the oldest supported branch.
    private static final ModConfigSpec.IntValue DATA_VERSION;
    public static final ModConfigSpec.BooleanValue DROP_ONLY_ON_PLAYER_KILL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_DROPS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ADD_SPAWNS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> REMOVE_SPAWNS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> REMOVE_DROPS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> GROUP_SIZES;
    public static final ModConfigSpec.IntValue MAX_GROUP_PLACEMENT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ATTRIBUTE_OVERRIDES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DAMAGE_MODIFIERS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXPERIENCE_MODIFIERS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DESPAWN_RANGES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LIGHT_SPAWN_RESTRICTIONS;
    public static final ModConfigSpec.BooleanValue EXPERIMENTAL_INSPECT_SCREEN;

    private MSConfig() {}

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        CONFIG_VERSION = b.comment(
                "Used to upgrade this file when the format changes. Don't edit this.",
                "",
                "In the lists below, fields in [brackets] are optional. Leave them off the end of a line, or write ? to",
                "skip one and set a later field. IDs without a namespace use minecraft, so zombie means minecraft:zombie.",
                "",
                "Wherever a list takes an entity_id (except the mob in addSpawns), it can also be:",
                "  *            every mob (players are never included)",
                "  modid:*      every mob from one mod, e.g. minecraft:* or othermod:*",
                "  #tag         every mob in an entity type tag, e.g. #minecraft:skeletons or #c:bosses",
                "In attributeOverrides, experienceModifiers and despawnRanges only the narrowest line applies to a mob:",
                "its own ID, then a tag, then modid:*, then *. The other lists apply every line that matches.")
                .defineInRange("configVersion", 1, 1, Integer.MAX_VALUE);
        DATA_VERSION = b.comment("The Minecraft version this file was last upgraded for, so renamed vanilla IDs can be fixed. Don't edit this.")
                .defineInRange("dataVersion", DataUpgrade.OLDEST, 0, Integer.MAX_VALUE);
        REMOVE_DROPS = b.comment(
                "Remove drops from a mob when it dies: entity_id|item_id|[chance]|[dimension_id].",
                "Runs before extraDrops, so extra drops are never removed. For example, \"*|*\" plus a few",
                "extraDrops entries replaces every mob's drops with only those items.",
                "Chance (0.0 to 1.0) defaults to 1.0 (always remove). Dimension is where the mob dies and defaults to every dimension.",
                "Players are never affected.",
                "Use * as the entity ID to affect ALL living entities, or as the item ID to strip every drop.",
                "Note: this also removes equipment and items the mob picked up (e.g. a player's gear a zombie grabbed).",
                "Example: minecraft:zombie|minecraft:rotten_flesh",
                "Example: minecraft:skeleton|minecraft:bone|0.5",
                "Example: minecraft:skeleton|minecraft:bone|?|minecraft:the_nether")
                .defineListAllowEmpty("removeDrops", List.of(), () -> "", o -> o instanceof String);
        DROP_ONLY_ON_PLAYER_KILL = b.comment("Require a player credited with the kill to award configured extra drops.")
                .define("dropOnlyOnPlayerKill", true);
        EXTRA_DROPS = b.comment(
                "Extra drops, added after removeDrops: entity_id|item_id|[count]|[chance]|[looting]|[dimension_id].",
                "Count defaults to 1 and chance (0.0 to 1.0) to 1.0 (always drop). Dimension is where the mob dies and defaults to every dimension.",
                "Use * as the entity ID to affect ALL living entities (including other mods).",
                "Set looting to T to let Looting affect the drop: each level adds 0 to 1 extra items. F or leaving it out means no bonus.",
                "The item can carry data the way /give writes it: item_id[component=value,...], for enchantments, durability,",
                "a custom name and so on. Quotes need a backslash in this file, or use single quotes. A line whose data the",
                "game rejects logs a warning and drops nothing.",
                "Example: minecraft:zombie|minecraft:diamond|2|0.5",
                "Example: minecraft:zombie|minecraft:diamond_sword[damage=100,enchantments={sharpness:5}]|1|0.5",
                "Example: minecraft:zombie|minecraft:diamond|?|0.5|T",
                "Example: minecraft:zombie|minecraft:diamond|?|?|?|minecraft:the_end",
                "Example: othermod:boss|minecraft:nether_star|1|1.0")
                .defineListAllowEmpty("extraDrops", List.of(), () -> "", o -> o instanceof String);
        REMOVE_SPAWNS = b.comment(
                "Remove natural spawns: entity_id|[dimension_id]|[biome]|[percent].",
                "Without percent the spawn is removed entirely; with percent (0-100) its spawn weight is reduced by that much.",
                "Dimension and biome default to all of them, the same as writing *.",
                "A single ID after the entity is the biome. To target a dimension, write entity_id|dimension_id|?.",
                "Use * as the entity ID for every mob. A line that is only * is ignored; write *|*|* to remove every spawn.",
                "The biome can also be a biome tag, e.g. #minecraft:is_nether or #c:is_forest.",
                "Runs before addSpawns, so added spawns are never removed. For example, \"*|minecraft:the_nether|*\"",
                "plus a few addSpawns entries for the Nether leaves only those mobs spawning there.",
                "Rules for every dimension (*) apply first; rules for one dimension are applied on top of them.",
                "Applies to vanilla, datapack, and other mods' biome spawns. Does not affect spawner blocks, trial spawners,",
                "spawn eggs, commands or breeding.",
                "Mobs spawned by code instead of a biome's spawn list are covered too: phantoms, cats, pillager patrols,",
                "the wandering trader, village sieges and raids. Removing one entirely stops it, and a percent also cuts",
                "patrols, the trader, sieges and raids by that much. Phantoms and cats can only be removed entirely.",
                "Structure spawns (fortresses, monuments, witch huts, outposts) are removed entirely the same way.",
                "Example: minecraft:creeper|minecraft:plains",
                "Example: minecraft:zombie|50",
                "Example: minecraft:zombie|minecraft:the_nether|?",
                "Example: minecraft:zombie|minecraft:overworld|#minecraft:is_forest")
                .worldRestart()
                .defineListAllowEmpty("removeSpawns", List.of(), () -> "", o -> o instanceof String);
        ADD_SPAWNS = b.comment(
                "Add natural spawns, after removeSpawns: entity_id|[dimension_id]|[biome]|weight|[min_group]|[max_group]|[use_spawn_rules].",
                "Dimension and biome default to all of them, the same as writing *. Biome tags (#...) work too.",
                "A single ID after the entity is the biome. To target a dimension, write entity_id|dimension_id|?|weight.",
                "Min group defaults to 1, and max group to the min group, up to maxGroupPlacement. A group only gets smaller",
                "than the min when there isn't room for it around where it spawns.",
                "Use /mobsettings spawns <entity> in game to see where a mob spawns once every rule is applied.",
                "Added mobs ignore their usual spawn rules (such as ground type and light level) wherever the line applies, so",
                "they spawn anywhere they fit. This includes that mob's existing spawns there, so an added zombie can also",
                "spawn in daylight. Set use_spawn_rules to T to keep the mob's usual rules. F or leaving it out ignores them.",
                "Rules for every dimension (*) edit the biome itself, so they also apply to animals placed when chunks",
                "generate. Rules for one dimension only affect spawning afterwards, since a biome can be used in",
                "several dimensions.",
                "Entities in the MISC category (e.g. armor stands, boats) cannot naturally spawn and are skipped.",
                "The mob can carry data the way /summon writes it: entity_id{key:value,...}, merged onto it once it has spawned,",
                "for worn equipment (equipment:{head:{id:'minecraft:iron_helmet'}}), drop_chances, CustomName and so on.",
                "Slots you don't set keep the gear the mob would normally spawn with. UUID, Pos, Motion, Rotation and id are ignored.",
                "A spawn can't be traced back to its line, so data is rolled using the line's share of that mob's spawn weight",
                "where it spawns: a line of weight 20 next to an existing spawn of weight 80 gives data to about 1 in 5.",
                "Remove the mob's other spawns there with removeSpawns to give it to all of them.",
                "Only natural and chunk-generation spawns get data, not spawner blocks, spawn eggs, commands or patrols.",
                "Example: othermod:forest_beast|minecraft:forest|20|1|2",
                "Example: minecraft:zombie{equipment:{head:{id:'minecraft:iron_helmet'}},drop_chances:{head:0.5}}|minecraft:overworld|?|20",
                "Example: minecraft:blaze|minecraft:the_nether|?|10|1|3",
                "Example: minecraft:blaze|minecraft:the_nether|minecraft:nether_wastes|10",
                "Example: minecraft:cow|minecraft:overworld|#minecraft:is_forest|10|2|4|T")
                .worldRestart()
                .defineListAllowEmpty("addSpawns", List.of(), () -> "", o -> o instanceof String);
        GROUP_SIZES = b.comment(
                "Change how many mobs spawn together in the spawns that already exist: entity_id|[dimension_id]|[biome]|min_group|[max_group].",
                "Max group defaults to the min group. Dimension and biome default to all of them, the same as writing *.",
                "Biome tags (#...) work too, and a single ID after the entity is the biome, as in removeSpawns.",
                "Runs after removeSpawns and before addSpawns, so spawns you add keep the group size you gave them.",
                "Rules for every dimension (*) edit the biomes themselves; rules for one dimension edit the spawn list as",
                "mobs spawn, the same as in removeSpawns. The weight is unchanged, and so is any spawn the mob doesn't have.",
                "Example: minecraft:zombie|1|1",
                "Example: minecraft:sheep|minecraft:overworld|#minecraft:is_forest|4|8")
                .worldRestart()
                .defineListAllowEmpty("spawnGroupSizes", List.of(), () -> "", o -> o instanceof String);
        MAX_GROUP_PLACEMENT = b.comment(
                "The most mobs one group from addSpawns or spawnGroupSizes can have, as a safety limit.",
                "These groups are placed by this mod rather than vanilla, which stops at about 4 and rarely gets past 20.",
                "Each group is placed at once, and the mob cap is only checked before it, so a big group goes past",
                "the cap and can cause a short lag spike. Groups placed while chunks generate stay inside one chunk.")
                .defineInRange("maxGroupPlacement", 64, 1, 128);
        ATTRIBUTE_OVERRIDES = b.comment(
                "Override a base attribute value when an entity joins the world: entity_id|[dimension_id]|attribute_id|value.",
                "Only applies if the entity already supports the given attribute; values are clamped to the attribute's range.",
                "Use * as the entity ID for every mob except players (use minecraft:player for them).",
                "Dimension defaults to every dimension, the same as writing *.",
                "The dimension is where the mob first spawned: its stats don't change if it travels to another dimension.",
                "Mobs from before this setting existed count as spawned in the dimension they're next loaded in.",
                "For the same attribute, a line for a specific mob wins over a * line, then a line for one dimension wins",
                "over a line for every dimension.",
                "Raising max_health also fills a newly spawned mob's health to the new maximum.",
                "The override is applied as a modifier, so removing a line takes it off a mob the next time it loads.",
                "Mobs that already had a value set by an older version of this mod keep it.",
                "Modded attributes work too, by their registry ID.",
                "",
                "Vanilla attributes every mob has (valid range):",
                "  minecraft:max_health (1 to 1024)",
                "  minecraft:movement_speed (0 to 1024)",
                "  minecraft:armor (0 to 30)",
                "  minecraft:armor_toughness (0 to 20)",
                "  minecraft:knockback_resistance (0 to 1)",
                "  minecraft:explosion_knockback_resistance (0 to 1)",
                "  minecraft:attack_knockback (0 to 5)",
                "  minecraft:follow_range (0 to 2048)",
                "  minecraft:max_absorption (0 to 2048)",
                "  minecraft:scale (0.0625 to 16)",
                "  minecraft:step_height (0 to 10)",
                "  minecraft:jump_strength (0 to 32)",
                "  minecraft:gravity (-1 to 1)",
                "  minecraft:safe_fall_distance (-1024 to 1024)",
                "  minecraft:fall_damage_multiplier (0 to 100)",
                "  minecraft:burning_time (0 to 1024)",
                "  minecraft:oxygen_bonus (0 to 1024)",
                "  minecraft:movement_efficiency (0 to 1)",
                "  minecraft:water_movement_efficiency (0 to 1)",
                "  minecraft:entity_interaction_range (0 to 64)",
                "  minecraft:camera_distance (0 to 32)",
                "  minecraft:waypoint_transmit_range (0 to 60000000)",
                "Vanilla attributes only some mobs have:",
                "  minecraft:attack_damage (0 to 2048) - mobs that melee attack",
                "  minecraft:flying_speed (0 to 1024) - flying mobs (bee, parrot, allay, ghast, wither)",
                "  minecraft:spawn_reinforcements (0 to 1) - zombies and zombified piglins",
                "  minecraft:tempt_range (0 to 2048) - animals that follow food",
                "",
                "Example: minecraft:zombie|minecraft:max_health|40",
                "Example: minecraft:zombie|minecraft:the_nether|minecraft:attack_damage|6")
                .defineListAllowEmpty("attributeOverrides", List.of(), () -> "", o -> o instanceof String);
        DAMAGE_MODIFIERS = b.comment(
                "Multiply the damage a mob deals and takes: entity_id|[dealt]|[taken]|[dimension_id] (0 to 1000).",
                "Dealt scales the damage the mob causes, including arrows and other projectiles it shoots. Taken scales the damage it receives.",
                "Leave one off or write ? to keep it as it is, but set at least one. 0 means no damage; 2 doubles it.",
                "Dimension is where the damage happens and defaults to every dimension. Use * for every mob except players",
                "(use minecraft:player for them).",
                "For each of dealt and taken only the narrowest line that sets it applies: its own ID, then a tag, then",
                "modid:*, then *, and for the same mob a line for one dimension beats a line for every dimension.",
                "This changes the damage before armor and enchantments reduce it.",
                "Example: minecraft:zombie|1.5",
                "Example: minecraft:zombie|?|0.5|minecraft:the_nether",
                "Example: minecraft:player|?|2")
                .defineListAllowEmpty("damageModifiers", List.of(), () -> "", o -> o instanceof String);
        EXPERIENCE_MODIFIERS = b.comment(
                "Multiply the experience a mob drops: entity_id|[dimension_id]|multiplier (0 to 1000; 0 means no experience).",
                "Use * as the entity ID for every mob except players (use minecraft:player for them).",
                "Dimension defaults to every dimension, the same as writing *. The dimension is where the mob dies.",
                "Only one line applies: a line for a specific mob wins over a * line, then a line for one dimension wins",
                "over a line for every dimension.",
                "Only changes experience the mob would already drop, including bonuses from enchantments.",
                "Fractions become a chance of one more point, so 1 experience at 1.5 gives 1 or 2.",
                "Example: minecraft:zombie|minecraft:the_nether|2.5",
                "Example: minecraft:zombie|2",
                "Example: *|minecraft:the_end|0")
                .defineListAllowEmpty("experienceModifiers", List.of(), () -> "", o -> o instanceof String);
        DESPAWN_RANGES = b.comment(
                "Override natural despawn distance (in blocks from the nearest player): entity_id|range|[dimension_id].",
                "Entities closer than range are kept loaded; entities farther are force-despawned.",
                "Dimension is where the mob is and defaults to every dimension. A line for a specific mob wins over a * line, and for the same",
                "mob a line for one dimension wins over a line for every dimension.",
                "Example: minecraft:zombie|32",
                "Example: minecraft:zombie|64|minecraft:the_nether")
                .defineListAllowEmpty("despawnRanges", List.of(), () -> "", o -> o instanceof String);
        LIGHT_SPAWN_RESTRICTIONS = b.comment(
                "Restrict natural spawning to a light level range: entity_id|[minLight]|[maxLight]|[dimension_id]|[biome] (0-15).",
                "Min light defaults to 0 and max light to 15. Dimension and biome default to all of them; biome tags (#...) work too.",
                "Cancels the spawn if the block's light level falls outside the range.",
                "Example: minecraft:zombie|0|7",
                "Example: minecraft:zombie|?|7",
                "Example: minecraft:zombie|0|7|minecraft:overworld|#minecraft:is_forest")
                .defineListAllowEmpty("lightSpawnRestrictions", List.of(), () -> "", o -> o instanceof String);
        EXPERIMENTAL_INSPECT_SCREEN = b.comment(
                "EXPERIMENTAL: /mobsettings inspect opens a screen instead of printing to chat: the mob in 3D with its gear,",
                "where it spawns, what it drops (removed drops marked), and every rule that covers it. Gear can be copied as an",
                "addSpawns line, saved to this file or applied to the live mob. Operators only. May change or break between versions.")
                .define("experimentalInspectScreen", false);
        SPEC = b.build();
    }

    /** Rewrites lines from older versions once, so shorthand written afterwards is left as typed. */
    static void upgrade(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        boolean format = CONFIG_VERSION.get() < CURRENT_VERSION;
        boolean data = DATA_VERSION.get() < DataUpgrade.current();
        if (!format && !data) return;
        if (format) {
            // Dimensions became a field after the entity in version 2.
            upgrade(ADD_SPAWNS, SpawnLines::upgradeAdd);
            upgrade(REMOVE_SPAWNS, SpawnLines::upgradeRemove);
            upgrade(ATTRIBUTE_OVERRIDES, SpawnLines::upgradeAttribute);
            CONFIG_VERSION.set(CURRENT_VERSION);
        }
        if (data) {
            // Vanilla IDs and item data renamed between Minecraft versions, e.g. after copying a 1.21.1 config over.
            DataUpgrade fixer = new DataUpgrade(DATA_VERSION.get());
            upgrade(REMOVE_DROPS, fixer::dropLine);
            upgrade(EXTRA_DROPS, fixer::dropLine);
            upgrade(ADD_SPAWNS, line -> fixer.entityLine(line, true));
            upgrade(ATTRIBUTE_OVERRIDES, fixer::attributeLine);
            for (var list : List.of(REMOVE_SPAWNS, GROUP_SIZES, DAMAGE_MODIFIERS,
                    EXPERIENCE_MODIFIERS, DESPAWN_RANGES, LIGHT_SPAWN_RESTRICTIONS)) {
                upgrade(list, line -> fixer.entityLine(line, false));
            }
            DATA_VERSION.set(DataUpgrade.current());
        }
        SPEC.save();
    }

    private static void upgrade(ModConfigSpec.ConfigValue<List<? extends String>> value, UnaryOperator<String> upgrader) {
        value.set(value.get().stream().map(line -> upgrader.apply(line)).toList());
    }
}
