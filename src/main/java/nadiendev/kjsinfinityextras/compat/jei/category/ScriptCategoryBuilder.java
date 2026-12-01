package nadiendev.kjsinfinityextras.compat.jei.category;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeIngredientRole;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import nadiendev.kjsinfinityextras.compat.jei.JeiCallbacks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScriptCategoryBuilder {
    enum SlotKind {ITEM_INPUT, ITEM_OUTPUT, FLUID_INPUT, FLUID_OUTPUT}

    record SlotDef(SlotKind kind, int x, int y, int width, int height, long capacity) {
        RecipeIngredientRole role() {
            return kind == SlotKind.ITEM_INPUT || kind == SlotKind.FLUID_INPUT ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT;
        }

        int right() {
            return kind == SlotKind.ITEM_INPUT || kind == SlotKind.ITEM_OUTPUT ? x + 17 : x + width;
        }

        int bottom() {
            return kind == SlotKind.ITEM_INPUT || kind == SlotKind.ITEM_OUTPUT ? y + 17 : y + height;
        }
    }

    record Placed(IDrawable drawable, int x, int y) {
    }

    record TextDef(Component text, int x, int y, int color, boolean shadow) {
    }

    record TooltipArea(int x, int y, int width, int height, List<Component> lines) {
    }

    final ResourceLocation id;
    final IGuiHelper guiHelper;
    @Nullable
    Component title;
    @Nullable
    String langKey;
    @Nullable
    IDrawable icon;
    @Nullable
    IDrawable background;
    int width = -1;
    int height = -1;
    boolean slotBackgrounds = true;
    boolean shapeless;
    boolean border = true;
    final List<SlotDef> slots = new ArrayList<>();
    final List<Placed> drawables = new ArrayList<>();
    final List<TextDef> texts = new ArrayList<>();
    final List<TooltipArea> tooltipAreas = new ArrayList<>();
    @Nullable
    JeiCallbacks.Draw drawCallback;
    @Nullable
    JeiCallbacks.Tooltip tooltipCallback;
    @Nullable
    JeiCallbacks.Layout layoutCallback;
    @Nullable
    JeiCallbacks.RecipeMapper recipeMapper;
    final List<ResourceLocation> recipeTypes = new ArrayList<>();
    final List<ItemStack> catalysts = new ArrayList<>();
    final List<ScriptRecipe> recipes = new ArrayList<>();

    public ScriptCategoryBuilder(ResourceLocation id, IGuiHelper guiHelper) {
        this.id = id;
        this.guiHelper = guiHelper;
    }

    private String where() {
        return "JEI category '" + id + "'";
    }

    public ScriptCategoryBuilder title(Component title) {
        this.title = title;
        return this;
    }

    public ScriptCategoryBuilder lang(String key) {
        this.langKey = key == null || key.isEmpty() ? null : key;
        return this;
    }

    public ScriptCategoryBuilder icon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            ConsoleJS.CLIENT.warn(where() + ": empty icon item");
        } else {
            this.icon = guiHelper.createDrawableItemStack(stack);
        }

        return this;
    }

    public ScriptCategoryBuilder iconDrawable(IDrawable drawable) {
        this.icon = drawable;
        return this;
    }

    public ScriptCategoryBuilder background(IDrawable drawable) {
        this.background = drawable;
        return this;
    }

    public ScriptCategoryBuilder size(int width, int height) {
        if (width <= 0 || height <= 0) {
            ConsoleJS.CLIENT.warn(where() + ": invalid size " + width + "x" + height);
        } else {
            this.width = width;
            this.height = height;
        }

        return this;
    }

    public ScriptCategoryBuilder noSlotBackgrounds() {
        this.slotBackgrounds = false;
        return this;
    }

    public ScriptCategoryBuilder noBorder() {
        this.border = false;
        return this;
    }

    public ScriptCategoryBuilder shapeless() {
        this.shapeless = true;
        return this;
    }

    public ScriptCategoryBuilder inputSlot(int x, int y) {
        slots.add(new SlotDef(SlotKind.ITEM_INPUT, x, y, 16, 16, 0));
        return this;
    }

    public ScriptCategoryBuilder outputSlot(int x, int y) {
        slots.add(new SlotDef(SlotKind.ITEM_OUTPUT, x, y, 16, 16, 0));
        return this;
    }

    public ScriptCategoryBuilder fluidInputSlot(int x, int y, int width, int height, long capacity) {
        slots.add(new SlotDef(SlotKind.FLUID_INPUT, x, y, Math.max(1, width), Math.max(1, height), Math.max(1, capacity)));
        return this;
    }

    public ScriptCategoryBuilder fluidOutputSlot(int x, int y, int width, int height, long capacity) {
        slots.add(new SlotDef(SlotKind.FLUID_OUTPUT, x, y, Math.max(1, width), Math.max(1, height), Math.max(1, capacity)));
        return this;
    }

    public ScriptCategoryBuilder drawable(IDrawable drawable, int x, int y) {
        if (drawable == null) {
            ConsoleJS.CLIENT.warn(where() + ": null drawable");
        } else {
            drawables.add(new Placed(drawable, x, y));
        }

        return this;
    }

    public ScriptCategoryBuilder arrow(int x, int y) {
        return drawable(guiHelper.getRecipeArrow(), x, y);
    }

    public ScriptCategoryBuilder animatedArrow(int x, int y, int ticks) {
        return drawable(guiHelper.createAnimatedRecipeArrow(Math.max(1, ticks)), x, y);
    }

    public ScriptCategoryBuilder animatedFlame(int x, int y, int ticks) {
        return drawable(guiHelper.createAnimatedRecipeFlame(Math.max(1, ticks)), x, y);
    }

    public ScriptCategoryBuilder plus(int x, int y) {
        return drawable(guiHelper.getRecipePlusSign(), x, y);
    }

    public ScriptCategoryBuilder text(Component text, int x, int y) {
        return text(text, x, y, 0xFF404040, false);
    }

    public ScriptCategoryBuilder text(Component text, int x, int y, int color) {
        return text(text, x, y, color, false);
    }

    public ScriptCategoryBuilder text(Component text, int x, int y, int color, boolean shadow) {
        if (text != null) {
            texts.add(new TextDef(text, x, y, JeiDrawContext.opaque(color), shadow));
        }

        return this;
    }

    public ScriptCategoryBuilder tooltipArea(int x, int y, int width, int height, Component... lines) {
        tooltipAreas.add(new TooltipArea(x, y, width, height, List.of(lines)));
        return this;
    }

    public ScriptCategoryBuilder draw(JeiCallbacks.Draw callback) {
        this.drawCallback = callback;
        return this;
    }

    public ScriptCategoryBuilder tooltip(JeiCallbacks.Tooltip callback) {
        this.tooltipCallback = callback;
        return this;
    }

    public ScriptCategoryBuilder layout(JeiCallbacks.Layout callback) {
        this.layoutCallback = callback;
        return this;
    }

    public ScriptCategoryBuilder recipeType(String... types) {
        for (String type : types) {
            ResourceLocation location = type == null ? null : ResourceLocation.tryParse(type);

            if (location == null) {
                ConsoleJS.CLIENT.warn(where() + ": invalid recipe type '" + type + "'");
            } else {
                recipeTypes.add(location);
            }
        }

        return this;
    }

    public ScriptCategoryBuilder recipeMapper(JeiCallbacks.RecipeMapper mapper) {
        this.recipeMapper = mapper;
        return this;
    }

    public ScriptCategoryBuilder recipe(Consumer<ScriptRecipe> callback) {
        ScriptRecipe recipe = new ScriptRecipe();

        try {
            callback.accept(recipe);
            recipes.add(recipe);
        } catch (Throwable ex) {
            ConsoleJS.CLIENT.error(where() + ": recipe callback failed: " + ex);
        }

        return this;
    }

    public ScriptCategoryBuilder catalyst(ItemStack... stacks) {
        for (ItemStack stack : stacks) {
            if (stack != null && !stack.isEmpty()) {
                catalysts.add(stack);
            }
        }

        return this;
    }

    Component resolveTitle() {
        if (title != null) {
            return title;
        }

        if (langKey != null) {
            return Component.translatable(langKey);
        }

        return Component.translatableWithFallback("jei.category." + id.getNamespace() + "." + id.getPath().replace('/', '.'), ScriptLang.titleCase(id.getPath()));
    }

    int resolveWidth() {
        if (width > 0) {
            return width;
        }

        if (background != null) {
            return background.getWidth();
        }

        int w = 0;

        for (SlotDef slot : slots) {
            w = Math.max(w, slot.right() + 1);
        }

        for (Placed placed : drawables) {
            w = Math.max(w, placed.x() + placed.drawable().getWidth());
        }

        return w > 0 ? w : 100;
    }

    int resolveHeight() {
        if (height > 0) {
            return height;
        }

        if (background != null) {
            return background.getHeight();
        }

        int h = 0;

        for (SlotDef slot : slots) {
            h = Math.max(h, slot.bottom() + 1);
        }

        for (Placed placed : drawables) {
            h = Math.max(h, placed.y() + placed.drawable().getHeight());
        }

        return h > 0 ? h : 40;
    }

    public ScriptCategory build() {
        return new ScriptCategory(this);
    }
}
