package nadiendev.kjsinfinityextras.compat.hephaestus;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.client.ModelGenerator;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class SmelteryBlockBuilder extends BlockBuilder {
    @HideFromJS
    public static final List<SmelteryBlockBuilder> WITH_BLOCK_ENTITY = new ArrayList<>();

    public static final String SEARED_BRICKS = "hephaestus:block/smeltery/seared/bricks";

    protected transient String langKey;

    protected SmelteryBlockBuilder(ResourceLocation id) {
        super(id);
        hardness(3F);
        resistance(6F);
        requiresTool(true);
        stoneSoundType();
        tagBlock(new ResourceLocation[]{ResourceLocation.withDefaultNamespace("mineable/pickaxe")});
    }

    public SmelteryBlockBuilder bricks(String texture) {
        textures.put("bricks", texture);
        return this;
    }

    public SmelteryBlockBuilder lang(String key) {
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

    @HideFromJS
    @Nullable
    public ResourceKey<BlockEntityType<?>> blockEntityType() {
        return null;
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

    protected static ResourceKey<BlockEntityType<?>> hephaestusBlockEntity(String path) {
        return ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("hephaestus", path));
    }

    protected ResourceLocation model(String modModel) {
        if (textures.isEmpty()) {
            return ResourceLocation.parse(modModel);
        }

        return id.withPath("block/" + id.getPath() + "/" + modModel.substring(modModel.lastIndexOf('/') + 1));
    }

    protected abstract List<String> modModels();

    protected abstract String itemModel();

    @Override
    protected void generateBlockModels(KubeAssetGenerator generator) {
        if (textures.isEmpty()) {
            return;
        }

        Map<String, String> overrides = new LinkedHashMap<>(textures);

        for (String modModel : modModels()) {
            generator.blockModel(id.withPath(id.getPath() + "/" + modModel.substring(modModel.lastIndexOf('/') + 1)), m -> {
                m.parent(ResourceLocation.parse(modModel));
                m.textures(overrides);
            });
        }
    }

    @Override
    protected void generateItemModel(ModelGenerator m) {
        m.parent(model(itemModel()));
    }
}
