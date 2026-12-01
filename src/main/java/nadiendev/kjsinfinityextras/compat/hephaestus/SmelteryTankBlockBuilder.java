package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.titammods.block.SmelteryTankBlock;
import com.titammods.item.SmelteryTankItem;
import dev.latvian.mods.kubejs.block.BlockItemBuilder;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.client.VariantBlockStateGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;
import java.util.Locale;

public class SmelteryTankBlockBuilder extends SmelteryBlockBuilder {
    private static final List<String> STYLES = List.of("ingot", "fuel", "ingot_gauge", "fuel_gauge");

    private transient String style = "ingot";

    public SmelteryTankBlockBuilder(ResourceLocation id) {
        super(id);
        opaque(false);
        notSolid();
        noDrops();
        WITH_BLOCK_ENTITY.add(this);
    }

    public SmelteryTankBlockBuilder style(String style) {
        String value = style.toLowerCase(Locale.ROOT);

        if (STYLES.contains(value)) {
            this.style = value;
        } else {
            HephaestusJson.error("Smeltery tank '" + id + "': unknown style '" + style + "', expected one of " + STYLES);
        }

        return this;
    }

    public SmelteryTankBlockBuilder fuel() {
        return style("fuel");
    }

    private String modelName() {
        return style.endsWith("_gauge") ? style : style + "_tank";
    }

    @Override
    protected ItemBuilder getOrCreateItemBuilder() {
        if (itemBuilder == null) {
            itemBuilder = new TankItemBuilder(id);
        }

        return itemBuilder;
    }

    @Override
    public ResourceKey<BlockEntityType<?>> blockEntityType() {
        return hephaestusBlockEntity("smeltery_tank");
    }

    @Override
    protected List<String> modModels() {
        return List.of("hephaestus:block/smeltery/tank/" + modelName());
    }

    @Override
    protected String itemModel() {
        return modModels().getFirst();
    }

    @Override
    protected void generateBlockState(VariantBlockStateGenerator bs) {
        bs.simpleVariant("", model(itemModel()));
    }

    @Override
    public Block createObject() {
        tagBlock(new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath("c", "smeltery_tanks"), SmelteryWallBlockBuilder.WALL_TAG});
        return new SmelteryTankBlock(createProperties().noOcclusion());
    }

    public static class TankItemBuilder extends BlockItemBuilder {
        public TankItemBuilder(ResourceLocation id) {
            super(id);
        }

        @Override
        public Item createObject() {
            return new SmelteryTankItem(blockBuilder.get(), createItemProperties());
        }

        @Override
        public void generateLang(LangKubeEvent lang) {
            if (!(blockBuilder instanceof SmelteryBlockBuilder block) || block.langKey == null || block.displayName != null) {
                super.generateLang(lang);
            }
        }
    }
}
