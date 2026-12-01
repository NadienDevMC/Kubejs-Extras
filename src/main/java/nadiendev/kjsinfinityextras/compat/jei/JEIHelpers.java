package nadiendev.kjsinfinityextras.compat.jei;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.ITickTimer;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import nadiendev.kjsinfinityextras.compat.jei.drawable.AnimatedDrawable;
import nadiendev.kjsinfinityextras.compat.jei.drawable.CompoundDrawable;
import nadiendev.kjsinfinityextras.compat.jei.drawable.EntityDrawable;
import nadiendev.kjsinfinityextras.compat.jei.drawable.ItemDrawable;
import nadiendev.kjsinfinityextras.compat.jei.drawable.LazyJeiDrawable;
import nadiendev.kjsinfinityextras.compat.jei.drawable.ScriptTickTimer;
import nadiendev.kjsinfinityextras.compat.jei.drawable.TextDrawable;
import nadiendev.kjsinfinityextras.compat.jei.drawable.TextureDrawable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public final class JEIHelpers {
    private JEIHelpers() {
    }

    public static TextureDrawable texture(String texture, int u, int v, int width, int height) {
        ResourceLocation location = texture == null ? null : ResourceLocation.tryParse(texture);

        if (location == null) {
            ConsoleJS.CLIENT.warn("JEIHelpers.texture: invalid texture '" + texture + "'");
            location = ResourceLocation.withDefaultNamespace("textures/misc/unknown_pack.png");
        }

        return new TextureDrawable(location, u, v, width, height);
    }

    public static ItemDrawable item(ItemStack stack) {
        return new ItemDrawable(stack);
    }

    public static IDrawable fluid(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            ConsoleJS.CLIENT.warn("JEIHelpers.fluid: empty fluid");
            return blank(16, 16);
        }

        FluidStack copy = stack.copy();
        return new LazyJeiDrawable(h -> h.getGuiHelper().createDrawableIngredient(NeoForgeTypes.FLUID_STACK, copy), 16, 16);
    }

    public static TextDrawable text(Component text) {
        return new TextDrawable(text);
    }

    public static CompoundDrawable compound() {
        return new CompoundDrawable();
    }

    public static CompoundDrawable stack(IDrawable... drawables) {
        CompoundDrawable compound = new CompoundDrawable();

        for (IDrawable drawable : drawables) {
            compound.add(drawable, 0, 0);
        }

        return compound;
    }

    public static EntityDrawable entity(String entityType, float scale) {
        return new EntityDrawable(entityType, scale);
    }

    public static IDrawable blank(int width, int height) {
        int w = Math.max(0, width);
        int h = Math.max(0, height);
        return new CompoundDrawable().size(Math.max(1, w), Math.max(1, h));
    }

    public static ScriptTickTimer timer(int ticks, int max, boolean countDown) {
        return new ScriptTickTimer(ticks, max, countDown);
    }

    public static IDrawable animated(IDrawableStatic drawable, ITickTimer timer, String direction) {
        if (drawable == null || timer == null) {
            ConsoleJS.CLIENT.warn("JEIHelpers.animated: needs a static drawable and a timer");
            return blank(1, 1);
        }

        return new AnimatedDrawable(drawable, timer, direction(direction));
    }

    public static IDrawable animatedTicks(IDrawableStatic drawable, int ticks, String direction) {
        if (drawable == null) {
            ConsoleJS.CLIENT.warn("JEIHelpers.animatedTicks: needs a static drawable");
            return blank(1, 1);
        }

        IDrawableAnimated.StartDirection dir = direction(direction);
        int max = dir == IDrawableAnimated.StartDirection.LEFT || dir == IDrawableAnimated.StartDirection.RIGHT ? drawable.getWidth() : drawable.getHeight();
        return new AnimatedDrawable(drawable, new ScriptTickTimer(ticks, Math.max(1, max), false), dir);
    }

    private static IDrawableAnimated.StartDirection direction(@Nullable String direction) {
        if (direction != null) {
            try {
                return IDrawableAnimated.StartDirection.valueOf(direction.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                ConsoleJS.CLIENT.warn("JEIHelpers: unknown direction '" + direction + "' (left, right, top, bottom), using left");
            }
        }

        return IDrawableAnimated.StartDirection.LEFT;
    }

    public static IDrawable arrow() {
        return new LazyJeiDrawable(h -> h.getGuiHelper().getRecipeArrow(), 24, 17);
    }

    public static IDrawable arrowFilled() {
        return new LazyJeiDrawable(h -> h.getGuiHelper().getRecipeArrowFilled(), 24, 17);
    }

    public static IDrawable animatedArrow(int ticks) {
        int t = Math.max(1, ticks);
        return new LazyJeiDrawable(h -> h.getGuiHelper().createAnimatedRecipeArrow(t), 24, 17);
    }

    public static IDrawable flame() {
        return new LazyJeiDrawable(h -> h.getGuiHelper().getRecipeFlameEmpty(), 14, 14);
    }

    public static IDrawable animatedFlame(int ticks) {
        int t = Math.max(1, ticks);
        return new LazyJeiDrawable(h -> h.getGuiHelper().createAnimatedRecipeFlame(t), 14, 14);
    }

    public static IDrawable plus() {
        return new LazyJeiDrawable(h -> h.getGuiHelper().getRecipePlusSign(), 13, 13);
    }

    public static IDrawable slot() {
        return new LazyJeiDrawable(h -> h.getGuiHelper().getSlotDrawable(), 18, 18);
    }

    public static IDrawable outputSlot() {
        return new LazyJeiDrawable(h -> h.getGuiHelper().getOutputSlot(), 26, 26);
    }

    @Nullable
    public static IJeiRuntime runtime() {
        return JeiState.runtime();
    }

    @Nullable
    public static IJeiHelpers jeiHelpers() {
        return JeiState.helpers();
    }

    @Nullable
    public static IGuiHelper guiHelper() {
        IJeiHelpers helpers = JeiState.helpers();
        return helpers == null ? null : helpers.getGuiHelper();
    }

    @Nullable
    public static RecipeType<?> recipeType(String category) {
        return JeiState.recipeType(JeiState.parseCategoryId(category));
    }

    public static List<ResourceLocation> categoryIds() {
        return JeiState.knownCategoryIds();
    }

    public static boolean isEarlyDeny() {
        return JeiState.isHooked();
    }

    public static IIngredientType<ItemStack> itemType() {
        return VanillaTypes.ITEM_STACK;
    }

    public static IIngredientType<FluidStack> fluidType() {
        return NeoForgeTypes.FLUID_STACK;
    }
}
