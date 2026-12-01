package com.sofodev.mobsettings;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import org.slf4j.Logger;

/**
 * Brings vanilla IDs and item data in config lines up to the running game, using Minecraft's own DataFixers. Only
 * concrete IDs are touched (wildcards, tags and {@code modid:*} are left alone), modded IDs pass through unchanged,
 * and a line that fails to upgrade is kept exactly as written.
 */
final class DataUpgrade {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Minecraft 1.21.1, the oldest supported branch. Files from before the dataVersion key are assumed to be from it. */
    static final int OLDEST = 3955;
    private static final int MC_1_21_2 = 4080;

    private final int from;
    private final int to = current();

    DataUpgrade(int from) {
        this.from = from;
    }

    static int current() {
        return SharedConstants.getCurrentVersion().dataVersion().version();
    }

    /** Lines whose first field is an entity, with {@code {...}} data allowed when {@code entityData} is set. */
    String entityLine(String line, boolean entityData) {
        return safely(line, () -> {
            String[] fields = SpawnLines.split(line);
            fields[0] = entityField(fields[0], entityData);
            return String.join("|", fields);
        });
    }

    /** {@code removeDrops} and {@code extraDrops}: an entity, then an item whose {@code [...]} data is kept as written. */
    String dropLine(String line) {
        return safely(line, () -> {
            String[] fields = SpawnLines.split(line);
            fields[0] = entityField(fields[0], false);
            if (fields.length > 1) {
                String id = SpawnLines.fieldId(fields[1]);
                fields[1] = name(References.ITEM_NAME, id) + SpawnLines.fieldData(fields[1]);
            }
            return String.join("|", fields);
        });
    }

    /**
     * {@code attributeOverrides}: 1.21.2 dropped the {@code generic.}, {@code player.} and {@code zombie.} prefixes from
     * vanilla attribute IDs. Vanilla only fixes that inside entity data, so the same rename is done here.
     */
    String attributeLine(String line) {
        return safely(line, () -> {
            String[] fields = SpawnLines.split(line);
            fields[0] = entityField(fields[0], false);
            // entity|attribute|value, or entity|dimension|attribute|value.
            int attribute = fields.length == 3 ? 1 : 2;
            if (from < MC_1_21_2 && fields.length > attribute) fields[attribute] = attribute(fields[attribute]);
            return String.join("|", fields);
        });
    }

    private static String attribute(String text) {
        String trimmed = text.trim();
        Identifier id = Identifier.tryParse(trimmed);
        if (id == null || !id.getNamespace().equals("minecraft")) return text;
        for (String prefix : new String[]{"generic.", "player.", "zombie."}) {
            if (id.getPath().startsWith(prefix)) return id.getPath().substring(prefix.length());
        }
        return text;
    }

    private String entityField(String field, boolean entityData) throws Exception {
        String id = name(References.ENTITY_NAME, SpawnLines.fieldId(field));
        String data = SpawnLines.fieldData(field);
        if (entityData && data.startsWith("{")) data = entityData(data);
        return id + data;
    }

    /** Upgrades each equipment item in a mob's data. Text is only rewritten when something actually changed. */
    private String entityData(String data) throws Exception {
        CompoundTag tag = TagParser.parseCompoundFully(data);
        CompoundTag equipment = tag.getCompound("equipment").orElse(null);
        if (equipment == null) return data;
        boolean changed = false;
        for (String slot : equipment.keySet().toArray(String[]::new)) {
            CompoundTag item = equipment.getCompound(slot).orElse(null);
            if (item == null) continue;
            CompoundTag fixed = itemStack(item);
            if (!fixed.equals(item)) {
                equipment.put(slot, fixed);
                changed = true;
            }
        }
        return changed ? tag.toString() : data;
    }

    private CompoundTag itemStack(CompoundTag item) {
        // Item fixers expect a count; config data usually leaves it out.
        boolean noCount = !item.contains("count");
        CompoundTag input = item.copy();
        if (noCount) input.putInt("count", 1);
        Tag result = update(References.ITEM_STACK, input);
        if (!(result instanceof CompoundTag fixed)) return item;
        if (noCount && fixed.getIntOr("count", 1) == 1) fixed.remove("count");
        return fixed;
    }

    /** A renamed ID, or the text as written. Shorthand without a namespace stays shorthand unless it was renamed. */
    private String name(DSL.TypeReference type, String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty() || trimmed.equals(SpawnLines.DEFAULT) || trimmed.startsWith("#") || trimmed.contains("*")) return text;
        Identifier id = Identifier.tryParse(trimmed);
        if (id == null) return text;
        Tag result = update(type, StringTag.valueOf(id.toString()));
        String fixed = result.asString().orElse(id.toString());
        return fixed.equals(id.toString()) ? text : fixed;
    }

    private Tag update(DSL.TypeReference type, Tag input) {
        DataFixer fixer = DataFixers.getDataFixer();
        return fixer.update(type, new Dynamic<>(NbtOps.INSTANCE, input), from, to).getValue();
    }

    private interface Step {
        String run() throws Exception;
    }

    private static String safely(String line, Step step) {
        try {
            String result = step.run();
            if (!result.equals(line)) LOGGER.info("Upgraded config line: {} -> {}", line, result);
            return result;
        } catch (Exception ex) {
            LOGGER.warn("Couldn't upgrade config line, keeping it as written: {}", line, ex);
            return line;
        }
    }
}
