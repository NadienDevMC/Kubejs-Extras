package nadiendev.kjsinfinityextras.compat.hephaestus;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.block.BlockRenderType;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;

public class SmelteryWallBlockBuilder extends BlockBuilder {
    public static final ResourceLocation WALL_TAG = ResourceLocation.fromNamespaceAndPath("c", "smeltery_wall");
    public static final ResourceLocation FLOOR_TAG = ResourceLocation.fromNamespaceAndPath("c", "smeltery_floor");

    private transient boolean floor;
    private transient boolean glass;
    private transient String langKey;

    public SmelteryWallBlockBuilder(ResourceLocation id) {
        super(id);
        texture(SmelteryBlockBuilder.SEARED_BRICKS);
        hardness(3F);
        resistance(6F);
        requiresTool(true);
        stoneSoundType();
        tagBlock(new ResourceLocation[]{ResourceLocation.withDefaultNamespace("mineable/pickaxe")});
    }

    public SmelteryWallBlockBuilder floor() {
        this.floor = true;
        return this;
    }

    public SmelteryWallBlockBuilder wall() {
        this.floor = false;
        return this;
    }

    public SmelteryWallBlockBuilder glass() {
        this.glass = true;

        if (SmelteryBlockBuilder.SEARED_BRICKS.equals(baseTexture)) {
            texture("hephaestus:block/smeltery/seared_glass");
        }

        renderType(BlockRenderType.TRANSLUCENT);
        opaque(false);
        notSolid();
        glassSoundType();
        suffocating(false);
        viewBlocking(false);
        redstoneConductor(false);
        return this;
    }

    public SmelteryWallBlockBuilder lang(String key) {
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
        tagBlock(new ResourceLocation[]{floor ? FLOOR_TAG : WALL_TAG});
        return glass ? new TransparentBlock(createProperties()) : new Block(createProperties());
    }
}
