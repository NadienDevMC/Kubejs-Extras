package nadiendev.kjsinfinityextras.compat.enchanted;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.block.BlockItemBuilder;
import dev.latvian.mods.kubejs.block.BlockTintFunction;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.color.SimpleColor;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.favouriteless.enchanted.common.blocks.chalk.AbstractChalkBlock;
import net.favouriteless.enchanted.common.blocks.chalk.ChalkCircleBlock;
import net.favouriteless.enchanted.common.items.ChalkItem;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ChalkBlockBuilder extends BlockBuilder {
    private transient ResourceLocation particle;
    private transient String itemTexture = "enchanted:item/ritual_chalk";
    private transient String langKey;

    public ChalkBlockBuilder(ResourceLocation id) {
        super(id);
        noDrops();
        tint = new BlockTintFunction.Fixed(new SimpleColor(0xF0F0F0));
    }

    @Override
    protected ItemBuilder getOrCreateItemBuilder() {
        if (itemBuilder == null) {
            itemBuilder = new ChalkItemBuilder(id);
        }

        return itemBuilder;
    }

    public ChalkBlockBuilder chalkColor(Object color) {
        int rgb;

        if (color instanceof Number number) {
            rgb = number.intValue();
        } else {
            rgb = (int) Long.parseLong(String.valueOf(color).trim().replace("#", "").replace("0x", ""), 16);
        }

        tint = new BlockTintFunction.Fixed(new SimpleColor(rgb & 0xFFFFFF));
        return this;
    }

    public ChalkBlockBuilder particle(ResourceLocation particle) {
        this.particle = particle;
        return this;
    }

    public ChalkBlockBuilder itemTexture(String texture) {
        this.itemTexture = texture;
        return this;
    }

    public ChalkBlockBuilder uses(int uses) {
        itemBuilder.maxDamage(uses);
        return this;
    }

    public ChalkBlockBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Block transformObject(Block obj) {
        return ScriptLang.applyKey(super.transformObject(obj), langKey);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (ScriptLang.generatesBuilderLang(this, langKey)) {
            super.generateLang(lang);
        }
    }

    @Override
    public Block createObject() {
        SimpleParticleType type = null;

        if (particle != null) {
            ParticleType<?> found = BuiltInRegistries.PARTICLE_TYPE.get(particle);

            if (found instanceof SimpleParticleType simple) {
                type = simple;
            } else {
                KubeJSInfinityExtras.LOGGER.warn("Chalk '{}': '{}' is not a simple particle type, no particles", id, particle);
            }
        }

        return new ChalkCircleBlock(type);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        generator.blockState(id, state -> {
            for (int glyph = 0; glyph < 48; glyph++) {
                ResourceLocation model = ResourceLocation.fromNamespaceAndPath("enchanted", "block/glyph_" + (glyph % 12));
                int rotation = (glyph % 4) * 90;
                state.variant("glyph=" + glyph, variant -> {
                    var m = variant.model(model);

                    if (rotation != 0) {
                        m.y(rotation);
                    }
                });
            }
        });

        generator.itemModel(id, model -> {
            model.parent(KubeAssetGenerator.GENERATED_ITEM_MODEL);
            model.texture("layer0", itemTexture);
        });
    }

    public static class ChalkItemBuilder extends BlockItemBuilder {
        public ChalkItemBuilder(ResourceLocation id) {
            super(id);
            unstackable();
            maxDamage(40);
        }

        @Override
        public Item createObject() {
            return new ChalkItem((AbstractChalkBlock) blockBuilder.get(), createItemProperties());
        }

        @Override
        public void generateLang(LangKubeEvent lang) {
            if (!(blockBuilder instanceof ChalkBlockBuilder chalk) || ScriptLang.generatesBuilderLang(chalk, chalk.langKey)) {
                super.generateLang(lang);
            }
        }
    }
}
