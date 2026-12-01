package nadiendev.kjsinfinityextras.compat.enchanted;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.favouriteless.enchanted.common.items.brews.ConsumableBrewItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class BrewItemBuilder extends ItemBuilder {
    record EffectEntry(ResourceLocation effect, int duration, int amplifier) {
    }

    private final transient List<EffectEntry> effects = new ArrayList<>();

    public BrewItemBuilder(ResourceLocation id) {
        super(id);
        texture("enchanted:item/brew_of_love");
        maxStackSize(16);
    }

    public BrewItemBuilder effect(ResourceLocation effect, int duration, int amplifier) {
        effects.add(new EffectEntry(effect, duration, amplifier));
        return this;
    }

    public BrewItemBuilder effect(ResourceLocation effect, int duration) {
        return effect(effect, duration, 0);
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

    public BrewItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Item createObject() {
        List<Holder<MobEffect>> holders = new ArrayList<>();
        List<EffectEntry> entries = new ArrayList<>();

        for (EffectEntry entry : effects) {
            var holder = BuiltInRegistries.MOB_EFFECT.getHolder(entry.effect());

            if (holder.isPresent()) {
                holders.add(holder.get());
                entries.add(entry);
            } else {
                KubeJSInfinityExtras.LOGGER.warn("Brew '{}': unknown effect '{}'", id, entry.effect());
            }
        }

        return new KubeBrewItem(holders, entries, createItemProperties());
    }

    public static class KubeBrewItem extends ConsumableBrewItem {
        private final List<Holder<MobEffect>> holders;
        private final List<EffectEntry> entries;

        KubeBrewItem(List<Holder<MobEffect>> holders, List<EffectEntry> entries, Properties properties) {
            super(properties);
            this.holders = holders;
            this.entries = entries;
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            stack.shrink(1);

            if (!level.isClientSide) {
                for (int i = 0; i < holders.size(); i++) {
                    EffectEntry entry = entries.get(i);
                    entity.addEffect(new MobEffectInstance(holders.get(i), entry.duration(), entry.amplifier()));
                }
            }

            return super.finishUsingItem(stack, level, entity);
        }
    }
}
