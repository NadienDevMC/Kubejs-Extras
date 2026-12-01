package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import dev.latvian.mods.kubejs.color.SimpleColor;
import dev.latvian.mods.kubejs.fluid.FluidBuilder;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import net.minecraft.resources.ResourceLocation;

public class NCFluidBuilder extends FluidBuilder {
    public final transient NCRadiation.Values radiation = new NCRadiation.Values();

    public NCFluidBuilder(ResourceLocation id) {
        super(id);
        liquid();
    }

    private NCFluidBuilder textures(String still, String flowing) {
        stillTexture(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "block/fluid/" + still));
        flowingTexture(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "block/fluid/" + flowing));
        return this;
    }

    public NCFluidBuilder liquid() {
        return textures("liquid_still", "liquid_flow");
    }

    public NCFluidBuilder molten() {
        fluidType.temperature(1300);
        fluidType.lightLevel(10);
        return textures("molten_still", "molten_flow");
    }

    public NCFluidBuilder gas() {
        fluidType.density(-1000);
        return textures("gas", "gas");
    }

    public NCFluidBuilder steam() {
        fluidType.density(-1000);
        fluidType.temperature(800);
        return textures("steam", "steam");
    }

    public NCFluidBuilder color(int rgb) {
        tint(new SimpleColor(0xFF000000 | rgb));
        return this;
    }

    public NCFluidBuilder temperature(int kelvin) {
        fluidType.temperature(kelvin);
        return this;
    }

    public NCFluidBuilder radioactive(boolean radioactive) {
        radiation.radioactive(radioactive);
        return this;
    }

    public NCFluidBuilder radiation(String isotope, double atoms) {
        radiation.radiation(isotope, atoms);
        return this;
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        super.generateData(generator);
        NCRadiation.write(generator, "fluid", id.toString(), radiation.map());
    }
}
