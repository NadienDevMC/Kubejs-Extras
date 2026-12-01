package nadiendev.kjsinfinityextras.compat.jei.category;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import nadiendev.kjsinfinityextras.compat.jei.JeiCallbacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ScriptCategory implements IRecipeCategory<ScriptRecipe> {
    private final ScriptCategoryBuilder def;
    private final RecipeType<ScriptRecipe> type;
    private final Component title;
    private final int width;
    private final int height;

    private final Set<Object> failed = new HashSet<>();

    ScriptCategory(ScriptCategoryBuilder def) {
        this.def = def;
        this.type = RecipeType.create(def.id.getNamespace(), def.id.getPath(), ScriptRecipe.class);
        this.title = def.resolveTitle();
        this.width = def.resolveWidth();
        this.height = def.resolveHeight();
    }

    @Override
    public RecipeType<ScriptRecipe> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public IDrawable getIcon() {
        return def.icon;
    }

    @Override
    public boolean needsRecipeBorder() {
        return def.border;
    }

    @Override
    @Nullable
    public ResourceLocation getRegistryName(ScriptRecipe recipe) {
        return recipe.getId();
    }

    public List<ItemStack> getCatalysts() {
        return def.catalysts;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ScriptRecipe recipe, IFocusGroup focuses) {
        int input = 0;
        int output = 0;
        int fluidInput = 0;
        int fluidOutput = 0;

        for (ScriptCategoryBuilder.SlotDef slot : def.slots) {
            IRecipeSlotBuilder slotBuilder = builder.addSlot(slot.role(), slot.x(), slot.y());

            switch (slot.kind()) {
                case ITEM_INPUT -> {
                    if (def.slotBackgrounds) {
                        slotBuilder.setStandardSlotBackground();
                    }

                    if (input < recipe.getInputs().size()) {
                        Ingredient ingredient = recipe.getInputs().get(input);

                        if (!ingredient.isEmpty()) {
                            slotBuilder.addIngredients(ingredient);
                        }
                    }

                    input++;
                }
                case ITEM_OUTPUT -> {
                    if (def.slotBackgrounds) {
                        slotBuilder.setOutputSlotBackground();
                    }

                    if (output < recipe.getOutputs().size()) {
                        ItemStack stack = recipe.getOutputs().get(output);

                        if (!stack.isEmpty()) {
                            slotBuilder.addItemStack(stack);
                        }
                    }

                    output++;
                }
                case FLUID_INPUT -> {
                    slotBuilder.setFluidRenderer(slot.capacity(), false, slot.width(), slot.height());

                    if (fluidInput < recipe.getFluidInputs().size()) {
                        addFluid(slotBuilder, recipe.getFluidInputs().get(fluidInput));
                    }

                    fluidInput++;
                }
                case FLUID_OUTPUT -> {
                    slotBuilder.setFluidRenderer(slot.capacity(), false, slot.width(), slot.height());

                    if (fluidOutput < recipe.getFluidOutputs().size()) {
                        addFluid(slotBuilder, recipe.getFluidOutputs().get(fluidOutput));
                    }

                    fluidOutput++;
                }
            }
        }

        if (def.shapeless) {
            builder.setShapeless();
        }

        if (def.layoutCallback != null) {
            try {
                def.layoutCallback.layout(new JeiLayoutContext(builder, recipe, focuses));
            } catch (Throwable ex) {
                fail(def.layoutCallback, "layout", ex);
            }
        }
    }

    private static void addFluid(IRecipeSlotBuilder slotBuilder, FluidStack stack) {
        if (!stack.isEmpty()) {
            slotBuilder.addIngredient(NeoForgeTypes.FLUID_STACK, stack);
        }
    }

    @Override
    public void draw(ScriptRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        if (def.background != null) {
            def.background.draw(graphics, 0, 0);
        }

        for (ScriptCategoryBuilder.Placed placed : def.drawables) {
            try {
                placed.drawable().draw(graphics, placed.x(), placed.y());
            } catch (Throwable ex) {
                fail(placed, "drawable", ex);
            }
        }

        if (!def.texts.isEmpty()) {
            var font = Minecraft.getInstance().font;

            for (ScriptCategoryBuilder.TextDef text : def.texts) {
                graphics.drawString(font, text.text(), text.x(), text.y(), text.color(), text.shadow());
            }
        }

        if (def.drawCallback != null) {
            try {
                def.drawCallback.draw(new JeiDrawContext(recipe, recipeSlotsView, graphics, mouseX, mouseY, width, height));
            } catch (Throwable ex) {
                fail(def.drawCallback, "draw", ex);
            }
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, ScriptRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        for (ScriptCategoryBuilder.TooltipArea area : def.tooltipAreas) {
            if (mouseX >= area.x() && mouseY >= area.y() && mouseX < area.x() + area.width() && mouseY < area.y() + area.height()) {
                tooltip.addAll(area.lines());
            }
        }

        if (!recipe.getTooltip().isEmpty()) {
            tooltip.addAll(recipe.getTooltip());
        }

        if (def.tooltipCallback != null) {
            try {
                def.tooltipCallback.tooltip(new JeiTooltipContext(recipe, recipeSlotsView, mouseX, mouseY, tooltip));
            } catch (Throwable ex) {
                fail(def.tooltipCallback, "tooltip", ex);
            }
        }
    }

    public List<ScriptRecipe> collectRecipes() {
        List<ScriptRecipe> list = new ArrayList<>(def.recipes);

        if (def.recipeTypes.isEmpty()) {
            return list;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            ConsoleJS.CLIENT.warn("JEI category '" + def.id + "': no client level, .recipeType() recipes are not loaded");
            return list;
        }

        for (ResourceLocation typeId : def.recipeTypes) {
            net.minecraft.world.item.crafting.RecipeType<?> recipeType = BuiltInRegistries.RECIPE_TYPE.get(typeId);

            if (recipeType == null) {
                ConsoleJS.CLIENT.warn("JEI category '" + def.id + "': unknown recipe type '" + typeId + "'");
                continue;
            }

            for (RecipeHolder<?> holder : minecraft.level.getRecipeManager().getRecipes()) {
                if (holder.value().getType() != recipeType) {
                    continue;
                }

                ScriptRecipe mapped = map(holder);

                if (mapped != null) {
                    list.add(mapped);
                }
            }
        }

        return list;
    }

    @Nullable
    private ScriptRecipe map(RecipeHolder<?> holder) {
        JeiCallbacks.RecipeMapper mapper = def.recipeMapper;

        if (mapper == null) {
            return ScriptRecipe.fromHolder(holder);
        }

        ScriptRecipe recipe = new ScriptRecipe();
        recipe.setSource(holder);

        try {
            mapper.map(holder, recipe);
            return recipe;
        } catch (Throwable ex) {
            fail(mapper, "recipeMapper (" + holder.id() + ")", ex);
            return null;
        }
    }

    private void fail(Object key, String what, Throwable ex) {
        if (failed.add(key)) {
            ConsoleJS.CLIENT.error("JEI category '" + def.id + "': " + what + " callback failed: " + ex);
        }
    }
}
