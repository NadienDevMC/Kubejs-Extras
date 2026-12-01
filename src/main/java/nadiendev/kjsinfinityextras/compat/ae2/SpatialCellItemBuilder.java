package nadiendev.kjsinfinityextras.compat.ae2;

import appeng.items.storage.SpatialStorageCellItem;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class SpatialCellItemBuilder extends ItemBuilder {
    private int size = 2;
    private boolean customTexture;

    public SpatialCellItemBuilder(ResourceLocation id) {
        super(id);
        maxStackSize(1);
    }

    public SpatialCellItemBuilder size(int size) {
        if (size < 1) {
            throw new IllegalArgumentException("Spatial cell '" + id + "': size must be at least 1");
        }

        this.size = size;
        return this;
    }

    public SpatialCellItemBuilder maxRegion(int size) {
        return size(size);
    }

    @Override
    public SpatialCellItemBuilder texture(String tex) {
        customTexture = true;
        super.texture(tex);
        return this;
    }

    @Override
    protected void generateItemModels(KubeAssetGenerator generator) {
        if (!customTexture) {
            baseTexture = "ae2:item/spatial_storage_cell_" + (size <= 2 ? 2 : size <= 16 ? 16 : 128);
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

    public SpatialCellItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Item createObject() {
        return new SpatialStorageCellItem(createItemProperties(), size);
    }
}
