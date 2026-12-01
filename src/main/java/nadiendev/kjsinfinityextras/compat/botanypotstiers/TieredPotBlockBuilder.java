package nadiendev.kjsinfinityextras.compat.botanypotstiers;

import com.ultramega.botanypotstiers.common.impl.PotTier;
import com.ultramega.botanypotstiers.common.impl.block.TieredBotanyPotBlock;
import dev.latvian.mods.kubejs.client.ModelGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.botanypots.PotBlockBuilder;
import net.darkhax.botanypots.common.api.context.BotanyPotContext;
import net.darkhax.botanypots.common.api.data.recipes.crop.Crop;
import net.darkhax.botanypots.common.api.data.recipes.soil.Soil;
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

public class TieredPotBlockBuilder extends PotBlockBuilder {
    protected transient PotTier tier;

    public TieredPotBlockBuilder(ResourceLocation id) {
        super(id);
        tier = detectTier(id.getPath());
    }

    static PotTier detectTier(String path) {
        for (PotTier t : PotTier.values()) {
            if (path.startsWith(t.getName() + "_")) {
                return t;
            }
        }

        return PotTier.ELITE;
    }

    public TieredPotBlockBuilder tier(String tier) {
        this.tier = PotTier.valueOf(tier.toUpperCase(Locale.ROOT));
        return this;
    }

    @HideFromJS
    public PotTier getTier() {
        return tier;
    }

    @Override
    @HideFromJS
    public ResourceKey<BlockEntityType<?>> blockEntityType() {
        return ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("botanypotstiers", tier.getName() + "_botany_pot"));
    }

    @Override
    protected List<ResourceLocation> potTags() {
        List<ResourceLocation> tags = new ArrayList<>();
        tags.add(ResourceLocation.fromNamespaceAndPath("botanypots", "botany_pots"));
        tags.add(ResourceLocation.fromNamespaceAndPath("botanypotstiers", tier.getName() + (potType == PotType.HOPPER ? "_hopper_botany_pots" : "_botany_pots")));
        return tags;
    }

    @Override
    public Block createObject() {
        tagBoth(potTags().toArray(ResourceLocation[]::new));
        return new ScriptedTieredPotBlock(potProperties(), potType, tier, growthModifier, yieldModifier);
    }

    @Override
    protected String templateModel() {
        return "botanypotstiers:block/template/" + (potType == PotType.HOPPER ? "hopper_pot" : "pot");
    }

    @Override
    protected void extraTextures(ModelGenerator m) {
        m.texture("stripe", "botanypotstiers:block/" + tier.getName());
    }

    public static class ScriptedTieredPotBlock extends TieredBotanyPotBlock {
        private final float growth;
        private final float yield;

        public ScriptedTieredPotBlock(BlockBehaviour.Properties properties, PotType type, PotTier tier, float growth, float yield) {
            super(properties, type, tier);
            this.growth = growth;
            this.yield = yield;
        }

        @Override
        public float getGrowthModifier(BotanyPotContext context, Level level, Crop crop, @Nullable Soil soil) {
            return super.getGrowthModifier(context, level, crop, soil) + growth;
        }

        @Override
        public float getYieldModifier(BotanyPotContext context, Level level, Crop crop, @Nullable Soil soil) {
            return super.getYieldModifier(context, level, crop, soil) + yield;
        }
    }
}
