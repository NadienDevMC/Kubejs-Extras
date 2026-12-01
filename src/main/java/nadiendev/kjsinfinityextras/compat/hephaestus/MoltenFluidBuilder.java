package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.titammods.registry.fluids.MoltenFluidType;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.color.SimpleColor;
import dev.latvian.mods.kubejs.fluid.FluidBucketItemBuilder;
import dev.latvian.mods.kubejs.fluid.FluidBuilder;
import dev.latvian.mods.kubejs.fluid.FluidTypeBuilder;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.ArrayList;
import java.util.List;

public class MoltenFluidBuilder extends FluidBuilder {
    public static final ResourceLocation MOLTEN_STILL = ResourceLocation.fromNamespaceAndPath("hephaestus", "fluid/liquid/molten_metal");
    public static final ResourceLocation MOLTEN_FLOW = ResourceLocation.fromNamespaceAndPath("hephaestus", "fluid/liquid/molten_metal_flow");

    public static final String BUCKET_KEY = "kjsinfinityextras.hephaestus.molten_bucket";
    public static final int DEFAULT_COLOR = 0xE06A1A;

    @HideFromJS
    public static final List<MoltenFluidBuilder> ALL = new ArrayList<>();

    transient String langKey;
    transient int fuelTemperature = -1;

    public MoltenFluidBuilder(ResourceLocation id) {
        super(id);
        ALL.add(this);
        fluidType = new MoltenTypeBuilder(this);
        bucketItem = new MoltenBucketBuilder(this);
        stillTexture(MOLTEN_STILL);
        flowingTexture(MOLTEN_FLOW);
        tint(new SimpleColor(0xFF000000 | DEFAULT_COLOR));
        translucent();
    }

    public MoltenFluidBuilder color(Object color) {
        tint(new SimpleColor(0xFF000000 | (HephaestusJson.color(color) & 0xFFFFFF)));
        return this;
    }

    public MoltenFluidBuilder temperature(int kelvin) {
        fluidType.temperature(kelvin);
        return this;
    }

    public MoltenFluidBuilder lightLevel(int light) {
        fluidType.lightLevel(Math.max(0, Math.min(15, light)));
        return this;
    }

    public MoltenFluidBuilder density(int density) {
        fluidType.density(density);
        return this;
    }

    public MoltenFluidBuilder viscosity(int viscosity) {
        fluidType.viscosity(viscosity);
        return this;
    }

    public MoltenFluidBuilder texture(ResourceLocation still, ResourceLocation flowing) {
        stillTexture(still);
        flowingTexture(flowing);
        fluidType.tint = null;
        return this;
    }

    public MoltenFluidBuilder fuel(int heat) {
        this.fuelTemperature = heat;
        return this;
    }

    public MoltenFluidBuilder lang(String key) {
        this.langKey = key;
        fluidType.descriptionId(key);
        fluidType.translationKey(key);

        if (block != null) {
            block.translationKey(key);
        }

        return this;
    }

    @Override
    public BuilderBase<FlowingFluid> displayName(Component name) {
        fluidType.displayName(name);
        return super.displayName(name);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (langKey == null || displayName != null) {
            super.generateLang(lang);
        }
    }

    @HideFromJS
    public int getFuelTemperature() {
        return fuelTemperature;
    }

    public static class MoltenTypeBuilder extends FluidTypeBuilder {
        private final transient MoltenFluidBuilder owner;

        public MoltenTypeBuilder(MoltenFluidBuilder owner) {
            super(owner.id);
            this.owner = owner;
            temperature(1000);
            density(2000);
            viscosity(10000);
            lightLevel(10);
            motionScale(0.0023333333333333335);
            canSwim(false);
            canDrown(false);
            canExtinguish(false);
            canConvertToSource(false);
            supportsBoating(false);
            fallDistanceModifier(0F);
            pathType(PathType.LAVA);
            adjacentPathType(null);
            sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA);
            sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA);
        }

        @Override
        public FluidType createObject() {
            return new MoltenFluidType(properties, -1);
        }

        @Override
        public void generateLang(LangKubeEvent lang) {
            if (owner.langKey == null || displayName != null) {
                super.generateLang(lang);
            }
        }
    }

    public static class MoltenBucketBuilder extends FluidBucketItemBuilder {
        public MoltenBucketBuilder(FluidBuilder fluid) {
            super(fluid);
        }

        @Override
        public BucketItem createObject() {
            Fluid fluid = (Fluid) fluidBuilder.get();

            return new BucketItem(fluid, createItemProperties()) {
                @Override
                public Component getName(ItemStack stack) {
                    return Component.translatable(BUCKET_KEY, fluid.getFluidType().getDescription());
                }
            };
        }

        @Override
        public void generateLang(LangKubeEvent lang) {
        }
    }
}
