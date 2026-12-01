package nadiendev.kjsinfinityextras.compat.enchanted;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.favouriteless.enchanted.common.enchanted.poppet.PoppetColour;
import net.favouriteless.enchanted.common.enchanted.poppet.PoppetPredicates;
import net.favouriteless.enchanted.common.enchanted.poppet.effects.EffectsPlayerPoppetEffect;
import net.favouriteless.enchanted.common.enchanted.poppet.effects.RestoreItemPoppetEffect;
import net.favouriteless.enchanted.common.items.poppets.ItemPoppetItem;
import net.favouriteless.enchanted.common.items.poppets.PlayerPoppetItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class PoppetItemBuilder extends ItemBuilder {
    private final transient List<Predicate<DamageSource>> protections = new ArrayList<>();
    record EffectEntry(ResourceLocation effect, int duration, int amplifier) {
    }

    private final transient List<EffectEntry> effects = new ArrayList<>();
    private transient Predicate<ItemStack> itemPredicate;
    private transient float restoreMultiplier = 0.1F;
    private transient PoppetColour colour = PoppetColour.MAGIC;

    public PoppetItemBuilder(ResourceLocation id) {
        super(id);
        texture("enchanted:item/poppet");
        unstackable();
        maxDamage(1);
    }

    public PoppetItemBuilder protects(String damage) {
        String value = damage.trim();
        Predicate<DamageSource> predicate = switch (value.toLowerCase(Locale.ROOT)) {
            case "earth", "fall" -> PoppetPredicates.EARTH;
            case "fire" -> PoppetPredicates.FIRE;
            case "hunger", "starve" -> PoppetPredicates.HUNGER;
            case "magic" -> PoppetPredicates.MAGIC;
            case "void" -> PoppetPredicates.VOID;
            case "water", "drown" -> PoppetPredicates.WATER;
            default -> {
                if (value.startsWith("#")) {
                    TagKey<DamageType> tag = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(value.substring(1)));
                    yield source -> source.is(tag);
                }

                ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(value));
                yield source -> source.is(key);
            }
        };

        protections.add(predicate);
        return this;
    }

    public PoppetItemBuilder protectsAll() {
        protections.add(source -> true);
        return this;
    }

    public PoppetItemBuilder effect(ResourceLocation effect, int duration, int amplifier) {
        effects.add(new EffectEntry(effect, duration, amplifier));
        return this;
    }

    public PoppetItemBuilder effect(ResourceLocation effect, int duration) {
        return effect(effect, duration, 0);
    }

    public PoppetItemBuilder protectsItems(String kind, float restoreMultiplier) {
        this.itemPredicate = switch (kind.toLowerCase(Locale.ROOT)) {
            case "armour", "armor" -> PoppetPredicates.ARMOUR_PROTECTS;
            case "tool", "tools" -> PoppetPredicates.TOOL_PROTECTS;
            case "any", "all" -> PoppetPredicates.ARMOUR_PROTECTS.or(PoppetPredicates.TOOL_PROTECTS);
            default -> throw new IllegalArgumentException("Unknown item poppet kind '" + kind + "', expected 'armour', 'tool' or 'any'");
        };
        this.restoreMultiplier = restoreMultiplier;
        return this;
    }

    public PoppetItemBuilder uses(int uses) {
        maxDamage(uses);
        return this;
    }

    public PoppetItemBuilder colours(int primary, int secondary) {
        this.colour = new PoppetColour(primary, secondary);
        return this;
    }

    public PoppetItemBuilder colors(int primary, int secondary) {
        return colours(primary, secondary);
    }

    @Override
    public Item transformObject(Item obj) {
        return ScriptLang.applyKey(super.transformObject(obj), langKey);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (ScriptLang.generatesBuilderLang(this, langKey)) {
            super.generateLang(lang);
        }
    }

    private transient String langKey;

    public PoppetItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Item createObject() {
        if (itemPredicate != null) {
            return new ItemPoppetItem(colour, new RestoreItemPoppetEffect(restoreMultiplier, itemPredicate), createItemProperties());
        }

        List<Predicate<DamageSource>> list = List.copyOf(protections);
        Predicate<DamageSource> predicate = list.isEmpty() ? source -> false : source -> {
            for (Predicate<DamageSource> p : list) {
                if (p.test(source)) {
                    return true;
                }
            }

            return false;
        };

        if (list.isEmpty()) {
            KubeJSInfinityExtras.LOGGER.warn("Poppet '{}' has no protects(...) or protectsItems(...), it will never trigger", id);
        }

        List<Supplier<MobEffectInstance>> suppliers = new ArrayList<>();

        for (EffectEntry entry : effects) {
            var holder = BuiltInRegistries.MOB_EFFECT.getHolder(entry.effect());

            if (holder.isPresent()) {
                var effect = holder.get();
                suppliers.add(() -> new MobEffectInstance(effect, entry.duration(), entry.amplifier()));
            } else {
                KubeJSInfinityExtras.LOGGER.warn("Poppet '{}': unknown effect '{}'", id, entry.effect());
            }
        }

        @SuppressWarnings("unchecked")
        Supplier<MobEffectInstance>[] extra = suppliers.toArray(Supplier[]::new);
        return new PlayerPoppetItem(colour, EffectsPlayerPoppetEffect.ofDefaultPlus(predicate, extra), createItemProperties());
    }
}
