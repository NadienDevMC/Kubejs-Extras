package nadiendev.kjsinfinityextras.compat.curios;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;
import top.theillusivec4.curios.api.SlotResult;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public class CuriosRegistryKubeEvent implements KubeEvent {
    public static final String SLOTS = "slots";
    public static final String ENTITIES = "entities";
    public static final String ITEMS = "items";

    private static final Map<String, CurioSlotBuilder> SLOT_BUILDERS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, CurioEntitiesBuilder> ENTITY_BUILDERS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Predicate<SlotResult>> PREDICATES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, CurioItemBuilder> ITEM_BUILDERS = new LinkedHashMap<>();

    private final String target;
    private int autoNames;

    public CuriosRegistryKubeEvent(String target) {
        this.target = target;
    }

    public Object create(String id) {
        if (ITEMS.equals(target)) {
            ResourceLocation location = ResourceLocation.tryParse(id == null ? "" : id.trim());

            if (location == null) {
                ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): invalid item id '" + id + "'");
                return new CurioItemBuilder(ResourceLocation.fromNamespaceAndPath("kubejs", "invalid"));
            }

            return ITEM_BUILDERS.computeIfAbsent(location, CurioItemBuilder::new);
        }

        if (ENTITIES.equals(target)) {
            ResourceLocation location = parseId(id);
            return ENTITY_BUILDERS.computeIfAbsent(location, CurioEntitiesBuilder::new);
        }

        if (!SLOTS.equals(target)) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry: unknown target '" + target + "', expected '" + SLOTS + "', '" + ENTITIES + "' or '" + ITEMS + "'");
            return new CurioSlotBuilder(parseId(id), true);
        }

        ResourceLocation location = parseId(id);
        return SLOT_BUILDERS.compute(location.getPath(), (key, old) -> old != null && old.isNew() ? old : new CurioSlotBuilder(location, true));
    }

    public CurioSlotBuilder modify(String id) {
        if (!SLOTS.equals(target)) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('" + target + "'): modify() is only available in the 'slots' registry");
        }

        ResourceLocation location = parseId(id);
        return SLOT_BUILDERS.computeIfAbsent(location.getPath(), key -> new CurioSlotBuilder(location, false));
    }

    public CuriosRegistryKubeEvent predicate(String id, Predicate<SlotResult> predicate) {
        if (predicate == null) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('slots'): predicate('" + id + "') needs a function");
            return this;
        }

        PREDICATES.put(parseId(id), predicate);
        return this;
    }

    public CurioEntitiesBuilder player(String... slots) {
        return add("minecraft:player", slots);
    }

    public CurioEntitiesBuilder add(String entity, String... slots) {
        if (!ENTITIES.equals(target)) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('" + target + "'): add()/player() are only available in the 'entities' registry");
        }

        String entityName = entity == null ? "unknown" : entity.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("kubejs", "script_" + entityName + "_" + (autoNames++));
        CurioEntitiesBuilder builder = ENTITY_BUILDERS.computeIfAbsent(id, CurioEntitiesBuilder::new);
        return builder.entities(entity).slots(slots);
    }

    @HideFromJS
    public static Map<String, CurioSlotBuilder> slots() {
        return SLOT_BUILDERS;
    }

    @HideFromJS
    public static Map<ResourceLocation, CurioEntitiesBuilder> entities() {
        return ENTITY_BUILDERS;
    }

    @HideFromJS
    public static Map<ResourceLocation, Predicate<SlotResult>> predicates() {
        return PREDICATES;
    }

    @HideFromJS
    public static Map<ResourceLocation, CurioItemBuilder> items() {
        return ITEM_BUILDERS;
    }

    @HideFromJS
    public static void clearAll() {
        ITEM_BUILDERS.clear();
        SLOT_BUILDERS.clear();
        ENTITY_BUILDERS.clear();
        PREDICATES.clear();
    }

    static ResourceLocation parseId(String id) {
        String clean = id == null ? "" : id.trim();
        ResourceLocation location = clean.indexOf(':') >= 0 ? ResourceLocation.tryParse(clean) : ResourceLocation.tryBuild("kubejs", clean);

        if (location == null || location.getPath().isEmpty()) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry: invalid id '" + id + "', using 'kubejs:invalid'");
            return ResourceLocation.fromNamespaceAndPath("kubejs", "invalid");
        }

        return location;
    }
}
