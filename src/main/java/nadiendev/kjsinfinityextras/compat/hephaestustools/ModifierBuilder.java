package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrade;
import com.titammods.hephaestus_tools.table.ToolUpgrades;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffect;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffects;
import com.titammods.hephaestus_tools.tools.stat.HarvestTier;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.hephaestus.HephaestusJson;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ModifierBuilder {
    static final Map<ResourceLocation, ModifierBuilder> ALL = new LinkedHashMap<>();

    public final ResourceLocation id;
    private final Set<ToolRole> roles = EnumSet.allOf(ToolRole.class);
    private int maxLevel = 5;
    private String costItem = "minecraft:diamond";
    private int baseCost = 4;
    private String icon = "hephaestus_tools:textures/gui/arsenal_table/recipe_icons/upgrades/damage.png";
    private float durability;
    private float durabilityMult;
    private float miningSpeed;
    private float miningSpeedMult;
    private float attackDamage;
    private float attackDamageMult;
    private float attackSpeed;
    private float attackSpeedMult;
    private int enchantability;
    private int fortune;
    private int looting;
    private String harvestTier;
    private boolean indestructible;
    private String name;
    private String langKey;
    private String description;
    private String descriptionLangKey;

    public ModifierBuilder(ResourceLocation id) {
        this.id = id;
    }

    public ModifierBuilder roles(String... roles) {
        Set<ToolRole> parsed = EnumSet.noneOf(ToolRole.class);

        for (String role : roles) {
            try {
                parsed.add(ToolRole.valueOf(role.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ex) {
                HephaestusJson.error("Modifier '" + id + "': unknown role '" + role + "', expected mining, combat or harvest");
            }
        }

        if (!parsed.isEmpty()) {
            this.roles.clear();
            this.roles.addAll(parsed);
        }

        return this;
    }

    public ModifierBuilder maxLevel(int level) {
        this.maxLevel = Math.max(1, level);
        return this;
    }

    public ModifierBuilder cost(String item, int baseCost) {
        this.costItem = item;
        this.baseCost = Math.max(1, baseCost);
        return this;
    }

    public ModifierBuilder icon(String texture) {
        this.icon = texture;
        return this;
    }

    public ModifierBuilder durability(float perLevel) {
        this.durability = perLevel;
        return this;
    }

    public ModifierBuilder durabilityMultiplier(float perLevel) {
        this.durabilityMult = perLevel;
        return this;
    }

    public ModifierBuilder miningSpeed(float perLevel) {
        this.miningSpeed = perLevel;
        return this;
    }

    public ModifierBuilder miningSpeedMultiplier(float perLevel) {
        this.miningSpeedMult = perLevel;
        return this;
    }

    public ModifierBuilder attackDamage(float perLevel) {
        this.attackDamage = perLevel;
        return this;
    }

    public ModifierBuilder attackDamageMultiplier(float perLevel) {
        this.attackDamageMult = perLevel;
        return this;
    }

    public ModifierBuilder attackSpeed(float perLevel) {
        this.attackSpeed = perLevel;
        return this;
    }

    public ModifierBuilder attackSpeedMultiplier(float perLevel) {
        this.attackSpeedMult = perLevel;
        return this;
    }

    public ModifierBuilder enchantability(int perLevel) {
        this.enchantability = perLevel;
        return this;
    }

    public ModifierBuilder fortune(int perLevel) {
        this.fortune = perLevel;
        return this;
    }

    public ModifierBuilder looting(int perLevel) {
        this.looting = perLevel;
        return this;
    }

    public ModifierBuilder harvestTier(String tier) {
        this.harvestTier = tier;
        return this;
    }

    public ModifierBuilder indestructible() {
        this.indestructible = true;
        return this;
    }

    public ModifierBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ModifierBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    public ModifierBuilder description(String description) {
        this.description = description;
        return this;
    }

    public ModifierBuilder descriptionLang(String key) {
        this.descriptionLangKey = key;
        return this;
    }

    private String nameKey() {
        return langKey != null ? langKey : "upgrade." + id.getNamespace() + "." + id.getPath();
    }

    private ModifierEffect effect() {
        ResourceLocation tierId = harvestTier == null ? null : HephaestusJson.id(harvestTier, "hephaestus_tools");

        return (stats, level) -> {
            if (durability != 0F) {
                stats.addDurability(durability * level);
            }

            if (durabilityMult != 0F) {
                stats.multiplyDurability(durabilityMult * level);
            }

            if (miningSpeed != 0F) {
                stats.addMiningSpeed(miningSpeed * level);
            }

            if (miningSpeedMult != 0F) {
                stats.multiplyMiningSpeed(miningSpeedMult * level);
            }

            if (attackDamage != 0F) {
                stats.addAttackDamage(attackDamage * level);
            }

            if (attackDamageMult != 0F) {
                stats.multiplyAttackDamage(attackDamageMult * level);
            }

            stats.attackSpeed += attackSpeed * level;

            if (attackSpeedMult != 0F) {
                stats.attackSpeed *= 1F + attackSpeedMult * level;
            }

            stats.enchantability += enchantability * level;
            stats.fortune += fortune * level;
            stats.looting += looting * level;

            if (tierId != null) {
                stats.setHarvestTier(HarvestTier.of(tierId));
            }

            if (indestructible) {
                stats.indestructible = true;
            }
        };
    }

    @HideFromJS
    void register() {
        ResourceLocation itemId = ResourceLocation.tryParse(costItem);
        Item item = itemId == null ? Items.AIR : BuiltInRegistries.ITEM.get(itemId);

        if (item == Items.AIR) {
            HephaestusJson.error("Modifier '" + id + "': unknown cost item '" + costItem + "', using minecraft:diamond");
            item = Items.DIAMOND;
        }

        ResourceLocation iconId = ResourceLocation.tryParse(icon);

        if (iconId == null) {
            iconId = ResourceLocation.fromNamespaceAndPath("hephaestus_tools", "textures/gui/arsenal_table/recipe_icons/upgrades/damage.png");
        }

        effects().put(id, effect());
        ToolUpgrades.find(id);
        ToolUpgrades.REGISTRY.removeIf(upgrade -> upgrade.id().equals(id));
        ToolUpgrades.REGISTRY.add(new ToolUpgrade(id, nameKey(), EnumSet.copyOf(roles), maxLevel, item, baseCost, iconId));
    }

    @SuppressWarnings("unchecked")
    private static Map<ResourceLocation, ModifierEffect> effects() {
        try {
            ModifierEffects.isKnown(ResourceLocation.withDefaultNamespace("init"));
            Field field = ModifierEffects.class.getDeclaredField("EFFECTS");
            field.setAccessible(true);
            return (Map<ResourceLocation, ModifierEffect>) field.get(null);
        } catch (Exception ex) {
            HephaestusJson.error("Hephaestus Tools changed its modifier effect list; scripted modifiers won't change tool stats", ex);
            return new LinkedHashMap<>();
        }
    }

    private String generatedDescription() {
        List<String> parts = new ArrayList<>();
        flat(parts, durability, "durability");
        percent(parts, durabilityMult, "durability");
        flat(parts, miningSpeed, "mining speed");
        percent(parts, miningSpeedMult, "mining speed");
        flat(parts, attackDamage, "attack damage");
        percent(parts, attackDamageMult, "attack damage");
        flat(parts, attackSpeed, "attack speed");
        percent(parts, attackSpeedMult, "attack speed");
        flat(parts, enchantability, "enchantability");
        flat(parts, fortune, "Fortune");
        flat(parts, looting, "Looting");

        StringBuilder out = new StringBuilder(parts.isEmpty() ? "" : String.join(", ", parts) + " per level.");

        if (harvestTier != null) {
            out.append(out.isEmpty() ? "" : " ").append(ToolsLang.titleCase(HephaestusJson.id(harvestTier, "hephaestus_tools").getPath())).append(" tier.");
        }

        if (indestructible) {
            out.append(out.isEmpty() ? "" : " ").append("Indestructible.");
        }

        return out.isEmpty() ? ToolsLang.titleCase(id.getPath()) + " modifier." : out.toString();
    }

    private static void flat(List<String> parts, float value, String stat) {
        if (value != 0F) {
            parts.add((value > 0 ? "+" : "") + number(value) + " " + stat);
        }
    }

    private static void percent(List<String> parts, float value, String stat) {
        if (value != 0F) {
            parts.add((value > 0 ? "+" : "") + number(value * 100F) + "% " + stat);
        }
    }

    private static String number(float value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    @HideFromJS
    void generateLang(LangKubeEvent event) {
        String ns = id.getNamespace();
        String fallbackName = ToolsLang.titleCase(id.getPath());
        String desc = generatedDescription();

        if (langKey == null) {
            ToolsLang.add(event, ns, nameKey(), null, name, fallbackName);
        } else if (name != null) {
            event.add(ns, langKey, name);
        }

        ToolsLang.add(event, ns, "modifier." + ns + "." + id.getPath(), langKey, name, fallbackName);
        ToolsLang.add(event, ns, "modifier." + ns + "." + id.getPath() + ".desc", descriptionLangKey, description, desc);
        ToolsLang.add(event, "hephaestus_tools", "gui.hephaestus_tools.upgrade." + id.getPath() + ".desc", descriptionLangKey, description, desc);
    }
}
