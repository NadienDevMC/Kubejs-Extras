package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public class TierBuilder {
    static final Map<ResourceLocation, TierBuilder> ALL = new LinkedHashMap<>();

    public final ResourceLocation id;
    private int miningLevel;
    private String incorrectFor;
    private String name;
    private String langKey;

    public TierBuilder(ResourceLocation id) {
        this.id = id;
    }

    public TierBuilder miningLevel(int level) {
        this.miningLevel = Math.max(0, level);
        return this;
    }

    public TierBuilder incorrectFor(String tag) {
        this.incorrectFor = tag.startsWith("#") ? tag.substring(1) : tag;
        return this;
    }

    public TierBuilder name(String name) {
        this.name = name;
        return this;
    }

    public TierBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    private String defaultTag() {
        return switch (miningLevel) {
            case 0 -> "minecraft:incorrect_for_wooden_tool";
            case 1 -> "minecraft:incorrect_for_stone_tool";
            case 2 -> "minecraft:incorrect_for_iron_tool";
            case 3 -> "minecraft:incorrect_for_diamond_tool";
            case 4 -> "minecraft:incorrect_for_netherite_tool";
            case 5 -> "hephaestus_tools:incorrect_for_adamantite_tool";
            default -> "hephaestus_tools:incorrect_for_aurichalcum_tool";
        };
    }

    @HideFromJS
    public void generate(KubeDataGenerator generator) {
        JsonObject json = new JsonObject();
        json.addProperty("incorrect_for", incorrectFor != null ? incorrectFor : defaultTag());
        json.addProperty("mining_level", miningLevel);
        generator.json(id.withPath("hephaestus_tools/tiers/" + id.getPath()), json);
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        ToolsLang.add(event, id.getNamespace(), "tooltip." + id.getNamespace() + ".tier." + id.getPath(), langKey, name, ToolsLang.titleCase(id.getPath()));
    }
}
