package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.titammods.block.SearedChuteBlockEntity;
import com.titammods.block.SearedDrainBlockEntity;
import com.titammods.block.SearedMachineBlock;
import dev.latvian.mods.kubejs.client.VariantBlockStateGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

public class SmelteryIoBlockBuilder extends SmelteryBlockBuilder {
    private transient boolean chute;

    public SmelteryIoBlockBuilder(ResourceLocation id) {
        super(id);
        opaque(false);
        notSolid();
        WITH_BLOCK_ENTITY.add(this);
    }

    public SmelteryIoBlockBuilder chute() {
        this.chute = true;
        return this;
    }

    public SmelteryIoBlockBuilder drain() {
        this.chute = false;
        return this;
    }

    private String kind() {
        return chute ? "chute" : "drain";
    }

    @Override
    public ResourceKey<BlockEntityType<?>> blockEntityType() {
        return hephaestusBlockEntity(chute ? "seared_chute" : "seared_drain");
    }

    @Override
    protected List<String> modModels() {
        return List.of("hephaestus:block/smeltery/io/" + kind() + "_inactive", "hephaestus:block/smeltery/io/" + kind() + "_active");
    }

    @Override
    protected String itemModel() {
        return modModels().getFirst();
    }

    @Override
    protected void generateBlockState(VariantBlockStateGenerator bs) {
        String[] facings = {"south", "west", "north", "east"};
        List<String> models = modModels();

        for (int formed = 0; formed < 2; formed++) {
            ResourceLocation model = model(models.get(formed));

            for (int i = 0; i < facings.length; i++) {
                int rotation = i * 90;
                bs.variant("in_structure=" + (formed == 1) + ",facing=" + facings[i], v -> {
                    var m = v.model(model);

                    if (rotation != 0) {
                        m.y(rotation);
                    }
                });
            }
        }
    }

    @Override
    public Block createObject() {
        tagBlock(new ResourceLocation[]{SmelteryWallBlockBuilder.WALL_TAG});
        return chute
            ? new SearedMachineBlock(createProperties().noOcclusion(), SearedChuteBlockEntity::new)
            : new SearedMachineBlock(createProperties().noOcclusion(), SearedDrainBlockEntity::new);
    }
}
