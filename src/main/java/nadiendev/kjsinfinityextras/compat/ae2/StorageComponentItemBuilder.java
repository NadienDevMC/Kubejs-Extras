package nadiendev.kjsinfinityextras.compat.ae2;

import appeng.items.materials.StorageComponentItem;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class StorageComponentItemBuilder extends ItemBuilder {
    private int kilobytes = 1;
    private boolean customTexture;

    public StorageComponentItemBuilder(ResourceLocation id) {
        super(id);
    }

    public StorageComponentItemBuilder kilobytes(int kilobytes) {
        if (kilobytes < 1) {
            throw new IllegalArgumentException("Storage component '" + id + "': kilobytes must be at least 1");
        }

        this.kilobytes = kilobytes;
        return this;
    }

    public StorageComponentItemBuilder capacity(int kilobytes) {
        return kilobytes(kilobytes);
    }

    @Override
    public StorageComponentItemBuilder texture(String tex) {
        customTexture = true;
        super.texture(tex);
        return this;
    }

    @Override
    protected void generateItemModels(KubeAssetGenerator generator) {
        if (!customTexture) {
            baseTexture = "ae2:item/cell_component_" + StorageCellItemBuilder.tier(kilobytes);
        }

        super.generateItemModels(generator);
    }

    @Override
    public Item transformObject(Item obj) {
        return ScriptLang.applyKey(super.transformObject(obj), langKey);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (ScriptLang.generatesBuilderLang(this, langKey)) {
            super.generateLang(lang);
        }
    }

    private transient String langKey;

    public StorageComponentItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Item createObject() {
        return new StorageComponentItem(createItemProperties(), kilobytes);
    }
}
