package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.registry.AdditionalObjectRegistry;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.RegistryObjectStorage;
import igentuman.nc.NuclearCraft;
import igentuman.nc.content.fuel.FuelDef;
import igentuman.nc.multiblock.ValidationScheduler;
import igentuman.nc.registration.FissionFuelEntry;
import igentuman.nc.registration.HeatSinkEntry;
import igentuman.nc.setup.ModEntries;
import igentuman.nc.setup.entries.FissionFuel;
import igentuman.nc.setup.entries.FissionReactor;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class NCContent {
    private static final Pattern COND_SUFFIX = Pattern.compile("[><=^\\-]\\d+$");

    static final Map<String, HeatSinkBuilder> HEAT_SINKS = new LinkedHashMap<>();
    static final List<FuelBuilder> FUELS = new ArrayList<>();
    static final Set<String> FUELS_WITHOUT_RECIPES = new HashSet<>();
    static final List<CoolantBuilder> COOLANTS = new ArrayList<>();

    private NCContent() {
    }

    public static <T> void addBuilder(ResourceKey<Registry<T>> key, BuilderBase<? extends T> builder) {
        add(key, builder);
        builder.createAdditionalObjects(new AdditionalObjectRegistry() {
            @Override
            public <R> void add(ResourceKey<Registry<R>> childKey, BuilderBase<? extends R> child) {
                NCContent.add(childKey, child);
            }
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> void add(ResourceKey<Registry<T>> key, BuilderBase<? extends T> builder) {
        ((BuilderBase) builder).registryKey = key;
        RegistryObjectStorage<T> storage = RegistryObjectStorage.of(key);

        if (storage.objects.containsKey(builder.id)) {
            throw new IllegalArgumentException("Duplicate " + key.location() + " '" + builder.id + "'");
        }

        storage.objects.put(builder.id, builder);
        RegistryObjectStorage.ALL_BUILDERS.add(builder);
    }

    static void registerHeatSink(HeatSinkBuilder builder) {
        if (ModEntries.HEAT_SINKS.containsKey(builder.name)) {
            KubeJSInfinityExtras.LOGGER.warn("[NuclearCraft] Heat sink '{}' already exists, use event.modify('{}', def => ...) to change it", builder.name, builder.name);
            return;
        }

        HEAT_SINKS.put(builder.name, builder);
        FissionReactor.register(builder.toDef());
    }

    static void registerFuel(FuelBuilder builder) {
        FUELS.add(builder);
        FissionFuel.register(builder.def);

        if (!builder.recipes) {
            FUELS_WITHOUT_RECIPES.add(builder.def.group + "/" + builder.def.name);
        }
    }

    public static void refreshHeatSinkSchedule() {
        if (ModEntries.HS_SCHEDULE.isEmpty()) {
            return;
        }

        ValidationScheduler scheduler = new ValidationScheduler();

        for (HeatSinkEntry entry : ModEntries.HEAT_SINKS.values()) {
            scheduler.addNode(entry.name);

            for (String rule : entry.def().rules) {
                for (String part : rule.split("\\|")) {
                    String stripped = COND_SUFFIX.matcher(part.trim()).replaceAll("");

                    if (stripped.startsWith("#") || stripped.contains(":") || !stripped.endsWith("_heat_sink")) {
                        continue;
                    }

                    String dep = stripped.substring(0, stripped.length() - "_heat_sink".length());

                    if (ModEntries.HEAT_SINKS.containsKey(dep) && !dep.equals(entry.name)) {
                        scheduler.graphAddEdge(entry.name, dep);
                    }
                }
            }
        }

        ModEntries.HS_SCHEDULE = scheduler.getSchedule();
    }

    private static boolean bundled(String path) {
        return NuclearCraft.class.getClassLoader().getResource(path) != null;
    }

    private static boolean isScriptHeatSink(HeatSinkEntry entry) {
        if (HEAT_SINKS.containsKey(entry.name)) {
            return true;
        }

        return bundled("data/nuclearcraft/loot_table/blocks/water_heat_sink.json")
            && !bundled("data/nuclearcraft/loot_table/blocks/" + entry.name + "_heat_sink.json");
    }

    private static List<HeatSinkEntry> scriptHeatSinks() {
        List<HeatSinkEntry> list = new ArrayList<>();

        for (HeatSinkEntry entry : ModEntries.HEAT_SINKS.values()) {
            if (isScriptHeatSink(entry)) {
                list.add(entry);
            }
        }

        return list;
    }

    private static String readable(String id) {
        StringBuilder name = new StringBuilder();

        for (String word : id.split("[_\\-]")) {
            if (word.isEmpty()) {
                continue;
            }

            if (!name.isEmpty()) {
                name.append(' ');
            }

            name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }

        return name.toString();
    }

    private static JsonObject singleItemLoot(String id) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", id);
        JsonArray entries = new JsonArray();
        entries.add(entry);
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:survives_explosion");
        JsonArray conditions = new JsonArray();
        conditions.add(condition);
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        pool.add("entries", entries);
        pool.add("conditions", conditions);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        table.add("pools", pools);
        return table;
    }

    private static JsonObject tag(List<String> values) {
        JsonObject json = new JsonObject();
        json.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        json.add("values", array);
        return json;
    }

    public static void generateData(KubeDataGenerator generator) {
        List<String> heatSinkIds = new ArrayList<>();

        for (HeatSinkEntry entry : scriptHeatSinks()) {
            String id = "nuclearcraft:" + entry.name + "_heat_sink";
            heatSinkIds.add(id);
            generator.json(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "loot_table/blocks/" + entry.name + "_heat_sink"), singleItemLoot(id));
            HeatSinkBuilder builder = HEAT_SINKS.get(entry.name);

            if (builder != null) {
                NCRadiation.write(generator, "block", id, builder.radiation.map());
                NCRadiation.write(generator, "item", id, builder.radiation.map());
            }
        }

        if (!heatSinkIds.isEmpty()) {
            generator.json(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "tags/block/reactor_inner"), tag(heatSinkIds));
            generator.json(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "tags/block/heat_sinks"), tag(heatSinkIds));
            generator.json(ResourceLocation.withDefaultNamespace("tags/block/mineable/pickaxe"), tag(heatSinkIds));
        }

        boolean canSeeBundled = bundled("data/nuclearcraft/recipe/fission_reactor/uranium_leu_235.json");
        Set<String> ownFuels = new HashSet<>();
        FUELS.forEach(builder -> ownFuels.add(builder.def.group + "/" + builder.def.name));

        for (FissionFuelEntry entry : ModEntries.FISSION_FUEL.values()) {
            if (!entry.isEnabled() || FUELS_WITHOUT_RECIPES.contains(entry.key)) {
                continue;
            }

            if (!canSeeBundled && !ownFuels.contains(entry.key)) {
                continue;
            }

            String[] variants = entry.base().isSpecial() ? new String[]{""} : FuelDef.ITEM_VARIANTS;

            for (String variant : variants) {
                if (variant.equals("_tr")) {
                    continue;
                }

                String path = entry.group + "_" + entry.name.replace('-', '_') + variant;

                if (bundled("data/nuclearcraft/recipe/fission_reactor/" + path + ".json")) {
                    continue;
                }

                FuelDef def = entry.variantDef(variant);
                DeferredItem<Item> fuel = entry.fuelItems().get(variant);
                DeferredItem<Item> depleted = entry.depletedItems().get(variant);

                if (def == null || def.forgeEnergy <= 0 || fuel == null || depleted == null) {
                    continue;
                }

                JsonObject json = new JsonObject();
                json.addProperty("type", "nuclearcraft:fission_reactor");
                JsonObject input = new JsonObject();
                input.addProperty("item", fuel.getId().toString());
                json.add("input", input);
                JsonObject output = new JsonObject();
                output.addProperty("item", depleted.getId().toString());
                json.add("output", output);
                json.addProperty("process_time", (int) Math.round(def.depletion * 20 * def.timeModifier));
                json.addProperty("power", (int) Math.round(def.forgeEnergy * def.powerModifier));
                json.addProperty("heat", (int) Math.round(def.heat));
                generator.json(KubeJSInfinityExtras.id("recipe/nuclearcraft/fission_reactor/" + path), json);
            }
        }

        for (FuelBuilder builder : FUELS) {
            FissionFuelEntry entry = ModEntries.FISSION_FUEL.get(builder.def.group + "/" + builder.def.name);

            if (entry != null && !builder.radiation.isEmpty()) {
                entry.fuelItems().values().forEach(item -> NCRadiation.write(generator, "item", item.getId().toString(), builder.radiation.map()));
            }
        }

        for (CoolantBuilder coolant : COOLANTS) {
            coolant.generateData(generator);
        }

        NCRadiation.generateAll(generator);
    }

    public static void generateAssets(KubeAssetGenerator generator) {
        for (HeatSinkEntry entry : scriptHeatSinks()) {
            String block = entry.name + "_heat_sink";

            if (bundled("assets/nuclearcraft/blockstates/" + block + ".json")) {
                continue;
            }

            HeatSinkBuilder builder = HEAT_SINKS.get(entry.name);
            String texture = builder != null && builder.texture != null ? builder.texture : HeatSinkBuilder.DEFAULT_TEXTURE;
            ResourceLocation model = ResourceLocation.fromNamespaceAndPath("nuclearcraft", "block/" + block);

            JsonObject textures = new JsonObject();
            textures.addProperty("all", texture);
            JsonObject blockModel = new JsonObject();
            blockModel.addProperty("parent", "minecraft:block/cube_all");
            blockModel.add("textures", textures);
            generator.json(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "models/block/" + block), blockModel);

            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", model.toString());
            generator.json(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "models/item/" + block), itemModel);

            JsonObject variant = new JsonObject();
            variant.addProperty("model", model.toString());
            JsonObject variants = new JsonObject();
            variants.add("", variant);
            JsonObject state = new JsonObject();
            state.add("variants", variants);
            generator.json(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "blockstates/" + block), state);
        }

        for (FuelBuilder builder : FUELS) {
            FissionFuelEntry entry = ModEntries.FISSION_FUEL.get(builder.def.group + "/" + builder.def.name);

            if (entry != null) {
                FuelAssets.generateAssets(generator, entry);
            }
        }
    }

    public static void generateLang(LangKubeEvent event) {
        if (!event.lang().equals("en_us")) {
            return;
        }

        for (HeatSinkEntry entry : scriptHeatSinks()) {
            HeatSinkBuilder builder = HEAT_SINKS.get(entry.name);
            String name = builder != null && builder.displayName != null ? builder.displayName : readable(entry.name) + " Heat Sink";
            event.add("nuclearcraft", "block.nuclearcraft." + entry.name + "_heat_sink", name);
        }

        Map<String, FissionFuelEntry> done = new HashMap<>();

        for (FuelBuilder builder : FUELS) {
            FissionFuelEntry entry = ModEntries.FISSION_FUEL.get(builder.def.group + "/" + builder.def.name);

            if (entry != null && done.putIfAbsent(entry.key, entry) == null) {
                FuelAssets.generateLang(event, entry);
            }
        }
    }
}
