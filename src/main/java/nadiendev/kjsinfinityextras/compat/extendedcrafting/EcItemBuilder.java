package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public abstract class EcItemBuilder extends ItemBuilder {
    private transient String langKey;

    protected EcItemBuilder(ResourceLocation id, String defaultTexture) {
        super(id);
        texture(defaultTexture);
    }

    public EcItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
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

    public static class Catalyst extends EcItemBuilder {
        public Catalyst(ResourceLocation id) {
            super(id, "extendedcrafting:item/basic_catalyst");
        }
    }

    public static class Component extends EcItemBuilder {
        public Component(ResourceLocation id) {
            super(id, "extendedcrafting:item/basic_component");
        }
    }
}
