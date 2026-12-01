package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.hephaestus.HephaestusJson;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class MaterialBuilder {
    static final Map<ResourceLocation, MaterialBuilder> ALL = new LinkedHashMap<>();

    static final Map<String, Integer> PARTS = new LinkedHashMap<>();

    static {
        PARTS.put("pick_head", 180);
        PARTS.put("hammer_head", 720);
        PARTS.put("small_axe_head", 180);
        PARTS.put("broad_axe_head", 720);
        PARTS.put("adze_head", 180);
        PARTS.put("large_plate", 360);
        PARTS.put("small_blade", 180);
        PARTS.put("large_blade", 720);
        PARTS.put("tool_handle", 90);
        PARTS.put("tough_handle", 270);
        PARTS.put("tool_binding", 90);
        PARTS.put("tough_binding", 270);
    }

    private static final List<String> ANIMATION_TYPES = List.of("sweep", "pulse");

    public final ResourceLocation id;
    private String ingredient;
    private Integer color;
    private final PartStatsBuilder head = new PartStatsBuilder();
    private final PartStatsBuilder handle = new PartStatsBuilder();
    private final PartStatsBuilder binding = new PartStatsBuilder();
    private JsonObject animation;
    private String name;
    private String langKey;
    private String fluid;
    private int temperature = 900;
    private String fuel;
    private boolean partCasting = true;

    public MaterialBuilder(ResourceLocation id) {
        this.id = id;
    }

    public MaterialBuilder ingredient(String ingredient) {
        this.ingredient = ingredient;
        return this;
    }

    public MaterialBuilder color(Object color) {
        this.color = HephaestusJson.color(color) & 0xFFFFFF;
        return this;
    }

    public MaterialBuilder head(Consumer<PartStatsBuilder> stats) {
        stats.accept(head);
        return this;
    }

    public MaterialBuilder handle(Consumer<PartStatsBuilder> stats) {
        stats.accept(handle);
        return this;
    }

    public MaterialBuilder binding(Consumer<PartStatsBuilder> stats) {
        stats.accept(binding);
        return this;
    }

    public MaterialBuilder stats(int durability, float miningSpeed, float attackDamage, Object tier) {
        head.durability(durability).miningSpeed(miningSpeed).attackDamage(attackDamage).tier(tier);
        return this;
    }

    public MaterialBuilder animation(String type, Object color) {
        return animation(type, color, 24, 0);
    }

    public MaterialBuilder animation(String type, Object color, int duration, int pause) {
        String value = type.toLowerCase(Locale.ROOT);

        if (!ANIMATION_TYPES.contains(value)) {
            HephaestusJson.error("Material '" + id + "': unknown animation '" + type + "', expected one of " + ANIMATION_TYPES);
            return this;
        }

        animation = new JsonObject();
        animation.addProperty("type", value);
        animation.addProperty("color", HephaestusJson.color(color) & 0xFFFFFF);
        animation.addProperty("duration", Math.max(1, Math.min(72000, duration)));
        animation.addProperty("pause", Math.max(0, Math.min(72000, pause)));
        return this;
    }

    public MaterialBuilder animationShape(float width, float strength) {
        if (animation == null) {
            HephaestusJson.error("Material '" + id + "': call .animation(type, color) before .animationShape()");
            return this;
        }

        animation.addProperty("width", Math.max(0.5F, Math.min(64F, width)));
        animation.addProperty("strength", Math.max(0F, Math.min(1F, strength)));
        return this;
    }

    public MaterialBuilder name(String name) {
        this.name = name;
        return this;
    }

    public MaterialBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    public MaterialBuilder fluid(String fluid) {
        this.fluid = fluid;
        return this;
    }

    public MaterialBuilder temperature(int temperature) {
        this.temperature = Math.max(0, temperature);
        return this;
    }

    public MaterialBuilder fuel(String fluid) {
        this.fuel = fluid;
        return this;
    }

    public MaterialBuilder noPartCasting() {
        this.partCasting = false;
        return this;
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("id", id.toString());

        if (ingredient != null) {
            json.addProperty("ingredient", ingredient.trim());
        }

        if (color != null) {
            json.addProperty("color", color);
        }

        if (!head.isEmpty()) {
            json.add("head_stats", head.toJson());
        }

        if (!handle.isEmpty()) {
            json.add("handle_stats", handle.toJson());
        }

        if (!binding.isEmpty()) {
            json.add("binding_stats", binding.toJson());
        }

        if (animation != null) {
            json.add("animation", animation.deepCopy());
        }

        return json;
    }

    @HideFromJS
    public void generate(KubeDataGenerator generator) {
        generator.json(id.withPath("hephaestus_tools/materials/" + id.getPath()), toJson());

        if (fluid == null) {
            return;
        }

        if (!ModList.get().isLoaded("hephaestus")) {
            HephaestusJson.warn("Material '" + id + "': .fluid() needs Hephaestus Forge, no part recipes generated");
            return;
        }

        ResourceLocation fluidId = ResourceLocation.tryParse(fluid);

        if (fluidId == null) {
            HephaestusJson.error("Material '" + id + "': invalid fluid id '" + fluid + "'");
            return;
        }

        String fluidPath = fluidId.getPath().startsWith("molten_") ? fluidId.getPath().substring("molten_".length()) : fluidId.getPath();
        boolean castable = partCasting;

        if (castable && (!"hephaestus_tools".equals(id.getNamespace()) || !fluidPath.equals(id.getPath()))) {
            HephaestusJson.error("Material '" + id + "': Hephaestus Tools casts parts of fluid '" + fluidId + "' as material 'hephaestus_tools:"
                + fluidPath + "'; name the material 'hephaestus_tools:" + fluidPath + "' or the fluid '<ns>:molten_" + id.getPath()
                + "'. Part casting recipes skipped");
            castable = false;
        }

        String fuelFluid = fuel != null ? fuel : (temperature <= 1000 ? "minecraft:lava" : "hephaestus:molten_blaze");
        String folder = id.getNamespace() + "/" + id.getPath() + "/";

        for (Map.Entry<String, Integer> part : PARTS.entrySet()) {
            String partId = "hephaestus_tools:" + part.getKey();
            int cost = part.getValue();
            int time = 80 + cost * 2 / 9;

            if (castable) {
                JsonObject casting = new JsonObject();
                casting.addProperty("type", "hephaestus:casting_table");
                casting.add("cast", HephaestusJson.ingredient(partId + "_cast"));
                casting.addProperty("cast_consumed", false);
                casting.add("fluid", HephaestusJson.fluid(fluidId.toString(), cost));
                casting.addProperty("result", partId);
                casting.addProperty("count", 1);
                casting.addProperty("cooling_time", time);
                generator.json(ResourceLocation.fromNamespaceAndPath("kubejs", "recipe/hephaestus_tools/casting/" + folder + part.getKey()), casting);
            }

            JsonObject ingredientJson = new JsonObject();
            ingredientJson.addProperty("type", "neoforge:components");
            JsonObject components = new JsonObject();
            components.addProperty("hephaestus_tools:part_material", id.toString());
            ingredientJson.add("components", components);
            ingredientJson.addProperty("items", partId);
            ingredientJson.addProperty("strict", false);

            JsonObject melting = new JsonObject();
            melting.addProperty("type", "hephaestus:melting");
            melting.add("ingredient", ingredientJson);
            melting.add("result", HephaestusJson.fluid(fluidId.toString(), cost));
            melting.add("fuel", HephaestusJson.fluid(fuelFluid, 50));
            melting.addProperty("temperature", temperature);
            melting.addProperty("time", time);
            generator.json(ResourceLocation.fromNamespaceAndPath("kubejs", "recipe/hephaestus_tools/melting/" + folder + part.getKey()), melting);
        }
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        ToolsLang.add(event, id.getNamespace(), id.toLanguageKey("material"), langKey, name, ToolsLang.titleCase(id.getPath()));
    }
}
