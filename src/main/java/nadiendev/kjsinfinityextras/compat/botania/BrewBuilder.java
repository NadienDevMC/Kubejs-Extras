package nadiendev.kjsinfinityextras.compat.botania;

import dev.latvian.mods.kubejs.registry.BuilderBase;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import velrondevs.botania.api.brew.Brew;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class BrewBuilder extends BuilderBase<Brew> {
    private record EffectEntry(ResourceLocation effect, int duration, int amplifier) {
    }

    private final transient List<EffectEntry> effects = new ArrayList<>();
    private transient int color = -1;
    private transient int cost = 400;
    private transient boolean bloodPendant = true;
    private transient boolean incense = true;

    public BrewBuilder(ResourceLocation id) {
        super(id);

        translationKey = id.getNamespace() + ".brew." + id.getPath();
    }

    public BrewBuilder cost(int cost) {
        this.cost = cost;
        return this;
    }

    public BrewBuilder mana(int cost) {
        return cost(cost);
    }

    public BrewBuilder color(Object color) {
        if (color instanceof Number number) {
            this.color = number.intValue() & 0xFFFFFF;
        } else {
            String s = String.valueOf(color).trim().replace("#", "").replace("0x", "");
            this.color = (int) Long.parseLong(s, 16) & 0xFFFFFF;
        }

        return this;
    }

    public BrewBuilder effect(ResourceLocation effect, int duration, int amplifier) {
        effects.add(new EffectEntry(effect, duration, amplifier));
        return this;
    }

    public BrewBuilder effect(ResourceLocation effect, int duration) {
        return effect(effect, duration, 0);
    }

    public BrewBuilder noBloodPendant() {
        this.bloodPendant = false;
        return this;
    }

    public BrewBuilder noIncense() {
        this.incense = false;
        return this;
    }

    private List<MobEffectInstance> createEffects() {
        List<MobEffectInstance> list = new ArrayList<>();

        for (EffectEntry entry : effects) {
            Optional<Holder.Reference<MobEffect>> holder = BuiltInRegistries.MOB_EFFECT.getHolder(entry.effect());

            if (holder.isPresent()) {
                list.add(new MobEffectInstance(holder.get(), entry.duration(), entry.amplifier()));
            } else {
                KubeJSInfinityExtras.LOGGER.warn("Brew '{}': unknown effect '{}'", id, entry.effect());
            }
        }

        return List.copyOf(list);
    }

    @Override
    public Brew createObject() {
        Brew brew = new KubeBrew(cost, color, this::createEffects);

        if (!bloodPendant) {
            brew.setNotBloodPendantInfusable();
        }

        if (!incense) {
            brew.setNotIncenseInfusable();
        }

        return brew;
    }

    static class KubeBrew extends Brew {
        private final int color;
        private List<MobEffectInstance> cached;
        private final Supplier<List<MobEffectInstance>> factory;

        KubeBrew(int cost, int color, Supplier<List<MobEffectInstance>> factory) {
            super(cost, factory);
            this.color = color;
            this.factory = factory;
        }

        @Override
        public int getColor(ItemStack stack) {
            return color >= 0 ? color : super.getColor(stack);
        }

        @Override
        public List<MobEffectInstance> getPotionEffects(ItemStack stack) {
            if (cached == null) {
                cached = factory.get();
            }

            return cached;
        }
    }
}
