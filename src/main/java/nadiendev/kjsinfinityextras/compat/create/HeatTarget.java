package nadiendev.kjsinfinityextras.compat.create;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class HeatTarget {
    final String source;
    @Nullable
    private final ResourceLocation blockId;
    @Nullable
    private final TagKey<Block> tag;
    private final Map<String, String> properties;
    private volatile boolean resolved;
    @Nullable
    private Block block;

    private HeatTarget(String source, @Nullable ResourceLocation blockId, @Nullable TagKey<Block> tag, Map<String, String> properties) {
        this.source = source;
        this.blockId = blockId;
        this.tag = tag;
        this.properties = properties;
    }

    @Nullable
    static HeatTarget parse(String event, @Nullable Object input) {
        String text = input == null ? "" : String.valueOf(input).trim();

        if (text.isEmpty()) {
            ConsoleJS.STARTUP.error(event + ": empty block selector, entry skipped");
            return null;
        }

        String idPart = text;
        Map<String, String> properties = new LinkedHashMap<>();
        int bracket = text.indexOf('[');

        if (bracket >= 0) {
            if (!text.endsWith("]")) {
                ConsoleJS.STARTUP.error(event + ": '" + text + "' has an unclosed '[', entry skipped");
                return null;
            }

            idPart = text.substring(0, bracket).trim();
            String inner = text.substring(bracket + 1, text.length() - 1).trim();

            if (!inner.isEmpty()) {
                for (String pair : inner.split(",")) {
                    int eq = pair.indexOf('=');

                    if (eq <= 0 || eq == pair.length() - 1) {
                        ConsoleJS.STARTUP.error(event + ": '" + text + "' has an invalid property '" + pair.trim() + "' (expected name=value), entry skipped");
                        return null;
                    }

                    properties.put(pair.substring(0, eq).trim(), pair.substring(eq + 1).trim().toLowerCase(Locale.ROOT));
                }
            }
        }

        boolean isTag = idPart.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(isTag ? idPart.substring(1) : idPart);

        if (id == null) {
            ConsoleJS.STARTUP.error(event + ": '" + text + "' is not a valid block id or #tag, entry skipped");
            return null;
        }

        return isTag
                ? new HeatTarget(text, null, TagKey.create(Registries.BLOCK, id), properties)
                : new HeatTarget(text, id, null, properties);
    }

    boolean appliesTo(Block candidate) {
        if (tag != null) {
            return candidate.builtInRegistryHolder().is(tag);
        }

        return candidate == resolve();
    }

    boolean matchesProperties(BlockState state) {
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            Property<?> property = state.getBlock().getStateDefinition().getProperty(entry.getKey());

            if (property == null || !entry.getValue().equals(valueName(state, property).toLowerCase(Locale.ROOT))) {
                return false;
            }
        }

        return true;
    }

    @Nullable
    private Block resolve() {
        if (!resolved) {
            Block found = blockId == null ? null : BuiltInRegistries.BLOCK.getOptional(blockId).orElse(null);

            if (found == null) {
                ConsoleJS.STARTUP.warn("CreateHeatEvents: unknown block '" + blockId + "' in '" + source + "', entry ignored");
            }

            block = found;
            resolved = true;
        }

        return block;
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    static Map<String, Object> describe(BlockState state) {
        Map<String, Object> map = new LinkedHashMap<>();

        for (Property<?> property : state.getProperties()) {
            Comparable<?> value = state.getValue(property);
            map.put(property.getName(), value instanceof Boolean || value instanceof Integer ? value : valueName(state, property));
        }

        return map;
    }
}
