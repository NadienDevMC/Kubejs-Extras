package nadiendev.kjsinfinityextras.compat.botanypots;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.block.BlockRenderType;
import dev.latvian.mods.kubejs.client.ModelGenerator;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.darkhax.botanypots.common.api.context.BotanyPotContext;
import net.darkhax.botanypots.common.api.data.recipes.crop.Crop;
import net.darkhax.botanypots.common.api.data.recipes.soil.Soil;
import net.darkhax.botanypots.common.impl.block.BotanyPotBlock;
import net.darkhax.botanypots.common.impl.block.PotType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PotBlockBuilder extends BlockBuilder {
    @HideFromJS
    public static final List<PotBlockBuilder> ALL = new ArrayList<>();

    public static final ResourceLocation BOTANY_POT_BLOCK_ENTITY = ResourceLocation.fromNamespaceAndPath("botanypots", "botany_pot");

    protected transient PotType potType;
    protected transient boolean potTypeSet;
    protected transient String material = "minecraft:block/terracotta";
    protected transient String materialTop;
    protected transient float growthModifier;
    protected transient float yieldModifier;

    public PotBlockBuilder(ResourceLocation id) {
        super(id);
        hardness(1.25F);
        resistance(4.2F);
        opaque(false);
        notSolid();
        renderType(BlockRenderType.CUTOUT);
        potType = detectType(id.getPath());
        ALL.add(this);
    }

    static PotType detectType(String path) {
        if (path.contains("hopper")) {
            return PotType.HOPPER;
        }

        return path.contains("waxed") ? PotType.WAXED : PotType.BASIC;
    }

    public PotBlockBuilder potType(String type) {
        this.potType = PotType.valueOf(type.toUpperCase(Locale.ROOT));
        this.potTypeSet = true;
        return this;
    }

    public PotBlockBuilder hopper() {
        return potType("hopper");
    }

    public PotBlockBuilder waxed() {
        return potType("waxed");
    }

    public PotBlockBuilder material(String texture) {
        this.material = texture;
        return this;
    }

    public PotBlockBuilder materialTop(String texture) {
        this.materialTop = texture;
        return this;
    }

    public PotBlockBuilder growthModifier(float modifier) {
        this.growthModifier = modifier;
        return this;
    }

    public PotBlockBuilder yieldModifier(float modifier) {
        this.yieldModifier = modifier;
        return this;
    }

    @HideFromJS
    public PotType getPotType() {
        return potType;
    }

    @HideFromJS
    public ResourceKey<BlockEntityType<?>> blockEntityType() {
        return ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, BOTANY_POT_BLOCK_ENTITY);
    }

    @HideFromJS
    @Nullable
    public Block getOrNull() {
        try {
            return get();
        } catch (Exception ex) {
            return null;
        }
    }

    protected BlockBehaviour.Properties potProperties() {
        BlockBehaviour.Properties properties = createProperties().noOcclusion();

        if (lightLevel <= 0F) {
            properties.lightLevel(BotanyPotBlock.LIGHT_LEVEL);
        }

        return properties;
    }

    protected List<ResourceLocation> potTags() {
        List<ResourceLocation> tags = new ArrayList<>();
        tags.add(ResourceLocation.fromNamespaceAndPath("botanypots", "botany_pots"));

        tags.add(ResourceLocation.fromNamespaceAndPath("botanypotstiers", potType == PotType.HOPPER ? "regular_hopper_botany_pots" : "regular_botany_pots"));
        return tags;
    }

    @Override
    public Block createObject() {
        tagBoth(potTags().toArray(ResourceLocation[]::new));
        return new ScriptedPotBlock(potProperties(), potType, growthModifier, yieldModifier);
    }

    protected String templateModel() {
        return "botanypots:block/template/" + (potType == PotType.HOPPER ? "hopper_pot" : "pot");
    }

    protected void extraTextures(ModelGenerator m) {
    }

    @Override
    protected void generateBlockModels(KubeAssetGenerator generator) {
        generator.blockModel(id, m -> {
            if (modelGenerator != null) {
                modelGenerator.accept(m);
                return;
            }

            m.parent(ResourceLocation.parse(templateModel()));
            m.texture("material", material);
            m.texture("material_top", materialTop != null ? materialTop : material);
            m.texture("particle", material);
            extraTextures(m);
            m.custom(json -> json.addProperty("render_type", "minecraft:cutout"));
        });
    }

    public static class ScriptedPotBlock extends BotanyPotBlock {
        private final float growth;
        private final float yield;

        public ScriptedPotBlock(BlockBehaviour.Properties properties, PotType type, float growth, float yield) {
            super(properties, type);
            this.growth = growth;
            this.yield = yield;
        }

        @Override
        public float getGrowthModifier(BotanyPotContext context, Level level, Crop crop, @Nullable Soil soil) {
            return growth;
        }

        @Override
        public float getYieldModifier(BotanyPotContext context, Level level, Crop crop, @Nullable Soil soil) {
            return yield;
        }
    }
}
