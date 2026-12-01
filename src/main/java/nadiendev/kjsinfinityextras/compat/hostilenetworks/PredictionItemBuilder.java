package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.color.SimpleColor;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import dev.latvian.mods.kubejs.item.ItemTintFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class PredictionItemBuilder extends ItemBuilder {
    static final int DEFAULT_COLOR = 0x5FD7E8;
    private static final String DEFAULT_COLOR_HEX = "0x5FD7E8";
    static final String DEFAULT_TEXTURE = "hostilenetworks:item/prediction";

    private boolean customTexture;
    private boolean customLang;

    public PredictionItemBuilder(ResourceLocation id) {
        super(id);
    }

    public PredictionItemBuilder lang(String key) {
        translationKey(key);
        this.customLang = true;
        return this;
    }

    @Override
    public PredictionItemBuilder texture(String tex) {
        customTexture = true;
        super.texture(tex);
        return this;
    }

    @Override
    public PredictionItemBuilder texture(String[] keys, String tex) {
        customTexture = true;
        super.texture(keys, tex);
        return this;
    }

    @Override
    protected void generateItemModels(KubeAssetGenerator generator) {
        if (!customTexture) {
            baseTexture = DEFAULT_TEXTURE;
        }

        super.generateItemModels(generator);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (!customLang) {
            super.generateLang(lang);
        }
    }

    @Override
    public Item createObject() {
        if (tint == null && !customTexture) {
            tint = new ItemTintFunction.Fixed(new SimpleColor(0xFF000000 | DEFAULT_COLOR));
        }

        return new Item(createItemProperties());
    }
}
