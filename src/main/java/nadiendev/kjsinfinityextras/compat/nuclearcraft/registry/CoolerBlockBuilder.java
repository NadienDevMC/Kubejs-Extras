package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import igentuman.nc.api.multiblock.part.CoolerDef;
import igentuman.nc.block.accelerator.CoolerBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class CoolerBlockBuilder extends BlockBuilder {
    public static final String DEFAULT_TEXTURE = "nuclearcraft:block/accelerator/cooler/iron";

    public final transient NCRadiation.Values radiation = new NCRadiation.Values();
    private transient long cooling = 100;
    private transient final List<String> rules = new ArrayList<>();

    public CoolerBlockBuilder(ResourceLocation id) {
        super(id);
        hardness = 3.5F;
        resistance = 6F;
        requiresTool = true;
        texture(DEFAULT_TEXTURE);
        tagBlock(new ResourceLocation[]{
            ResourceLocation.withDefaultNamespace("mineable/pickaxe"),
            ResourceLocation.fromNamespaceAndPath("nuclearcraft", "accelerator_coolers")
        });
    }

    public CoolerBlockBuilder cooling(long coolingPerTick) {
        this.cooling = coolingPerTick;
        return this;
    }

    public CoolerBlockBuilder heat(long coolingPerTick) {
        return cooling(coolingPerTick);
    }

    public CoolerBlockBuilder rules(String... rules) {
        this.rules.clear();
        this.rules.addAll(List.of(rules));
        return this;
    }

    public CoolerBlockBuilder radioactive(boolean radioactive) {
        radiation.radioactive(radioactive);
        return this;
    }

    public CoolerBlockBuilder radiation(String isotope, double atoms) {
        radiation.radiation(isotope, atoms);
        return this;
    }

    @Override
    public Block createObject() {
        return new CoolerBlock(createProperties(), new CoolerDef(id, cooling, List.copyOf(rules)));
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        super.generateData(generator);
        NCRadiation.write(generator, "block", id.toString(), radiation.map());
        NCRadiation.write(generator, "item", id.toString(), radiation.map());
    }
}
