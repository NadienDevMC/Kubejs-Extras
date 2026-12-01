package nadiendev.kjsinfinityextras.compat.adastra;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class PlanetBuilder {
    public final ResourceLocation id;
    private ResourceLocation dimension;
    private boolean oxygen = true;
    private int temperature = 20;
    private float gravity = 9.807F;
    private int solarPower = 16;
    private ResourceLocation solarSystem = ResourceLocation.fromNamespaceAndPath("ad_astra", "solar_system");
    private ResourceLocation orbit;
    private int tier = 1;
    private final List<ResourceLocation> additionalLaunchDimensions = new ArrayList<>();
    private String name;
    private String langKey;

    public PlanetBuilder(ResourceLocation id) {
        this.id = id;
        this.dimension = id;
    }

    public PlanetBuilder dimension(ResourceLocation dimension) {
        this.dimension = dimension;
        return this;
    }

    public PlanetBuilder oxygen(boolean oxygen) {
        this.oxygen = oxygen;
        return this;
    }

    public PlanetBuilder temperature(int temperature) {
        this.temperature = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, temperature));
        return this;
    }

    public PlanetBuilder gravity(float gravity) {
        this.gravity = gravity;
        return this;
    }

    public PlanetBuilder solarPower(int solarPower) {
        this.solarPower = solarPower;
        return this;
    }

    public PlanetBuilder solarSystem(ResourceLocation solarSystem) {
        this.solarSystem = solarSystem;
        return this;
    }

    public PlanetBuilder orbit(ResourceLocation orbit) {
        this.orbit = orbit;
        return this;
    }

    public PlanetBuilder tier(int tier) {
        this.tier = tier;
        return this;
    }

    public PlanetBuilder additionalLaunchDimensions(ResourceLocation[] dimensions) {
        this.additionalLaunchDimensions.clear();
        this.additionalLaunchDimensions.addAll(List.of(dimensions));
        return this;
    }

    public PlanetBuilder additionalLaunchDimension(ResourceLocation dimension) {
        this.additionalLaunchDimensions.add(dimension);
        return this;
    }

    public PlanetBuilder name(String name) {
        this.name = name;
        return this;
    }

    public PlanetBuilder displayName(String name) {
        return name(name);
    }

    public PlanetBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        ScriptLang.generateFixed(event, dimension.getNamespace(), "planet." + dimension.getNamespace() + "." + dimension.getPath(), langKey, name, dimension.getPath());
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("dimension", dimension.toString());
        json.addProperty("oxygen", oxygen);
        json.addProperty("temperature", temperature);
        json.addProperty("gravity", gravity);
        json.addProperty("solar_power", solarPower);
        json.addProperty("solar_system", solarSystem.toString());

        if (orbit != null) {
            json.addProperty("orbit", orbit.toString());
        }

        json.addProperty("tier", tier);

        if (!additionalLaunchDimensions.isEmpty()) {
            JsonArray array = new JsonArray();
            additionalLaunchDimensions.forEach(d -> array.add(d.toString()));
            json.add("additional_launch_dimensions", array);
        }

        return json;
    }
}
