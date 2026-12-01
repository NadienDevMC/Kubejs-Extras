package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.titammods.block.SmelteryControllerBlock;
import dev.latvian.mods.kubejs.client.VariantBlockStateGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

public class SmelteryControllerBlockBuilder extends SmelteryBlockBuilder {
    private static final String BASE = "hephaestus:block/smeltery/controller/";

    public SmelteryControllerBlockBuilder(ResourceLocation id) {
        super(id);
        WITH_BLOCK_ENTITY.add(this);
    }

    @Override
    public ResourceKey<BlockEntityType<?>> blockEntityType() {
        return hephaestusBlockEntity("smeltery_controller");
    }

    @Override
    protected List<String> modModels() {
        return List.of(BASE + "smeltery_unformed", BASE + "smeltery_inactive", BASE + "smeltery_active");
    }

    @Override
    protected String itemModel() {
        return BASE + "smeltery_inactive";
    }

    @Override
    protected void generateBlockState(VariantBlockStateGenerator bs) {
        String[] facings = {"north", "east", "south", "west"};
        ResourceLocation unformed = model(BASE + "smeltery_unformed");
        ResourceLocation inactive = model(BASE + "smeltery_inactive");
        ResourceLocation active = model(BASE + "smeltery_active");

        for (int i = 0; i < facings.length; i++) {
            int rotation = i * 90;
            String facing = facings[i];

            for (boolean burning : new boolean[]{false, true}) {
                variant(bs, "active=" + burning + ",facing=" + facing + ",in_structure=false", unformed, rotation);
                variant(bs, "active=" + burning + ",facing=" + facing + ",in_structure=true", burning ? active : inactive, rotation);
            }
        }
    }

    private static void variant(VariantBlockStateGenerator bs, String key, ResourceLocation model, int rotation) {
        bs.variant(key, v -> {
            var m = v.model(model);

            if (rotation != 0) {
                m.y(rotation);
            }
        });
    }

    @Override
    public Block createObject() {
        return new SmelteryControllerBlock(createProperties());
    }
}
