package nadiendev.kjsinfinityextras.compat.jei.category;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScriptRecipe {
    @Nullable
    private ResourceLocation id;
    private final List<Ingredient> inputs = new ArrayList<>();
    private final List<ItemStack> outputs = new ArrayList<>();
    private final List<FluidStack> fluidInputs = new ArrayList<>();
    private final List<FluidStack> fluidOutputs = new ArrayList<>();
    private final List<Component> tooltip = new ArrayList<>();
    private final Map<String, Object> data = new HashMap<>();
    @Nullable
    private Object source;

    public ScriptRecipe id(String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);

        if (location == null) {
            ConsoleJS.CLIENT.warn("JEI script recipe: invalid id '" + id + "'");
        } else {
            this.id = location;
        }

        return this;
    }

    public ScriptRecipe input(Ingredient ingredient) {
        inputs.add(ingredient == null ? Ingredient.EMPTY : ingredient);
        return this;
    }

    public ScriptRecipe inputs(Ingredient... ingredients) {
        for (Ingredient ingredient : ingredients) {
            input(ingredient);
        }

        return this;
    }

    public ScriptRecipe output(ItemStack stack) {
        outputs.add(stack == null ? ItemStack.EMPTY : stack);
        return this;
    }

    public ScriptRecipe outputs(ItemStack... stacks) {
        for (ItemStack stack : stacks) {
            output(stack);
        }

        return this;
    }

    public ScriptRecipe fluidInput(FluidStack stack) {
        fluidInputs.add(stack == null ? FluidStack.EMPTY : stack);
        return this;
    }

    public ScriptRecipe fluidOutput(FluidStack stack) {
        fluidOutputs.add(stack == null ? FluidStack.EMPTY : stack);
        return this;
    }

    public ScriptRecipe tooltip(Component line) {
        if (line != null) {
            tooltip.add(line);
        }

        return this;
    }

    public ScriptRecipe data(String key, Object value) {
        if (key != null) {
            data.put(key, value);
        }

        return this;
    }

    @Nullable
    public ResourceLocation getId() {
        if (id == null && source instanceof RecipeHolder<?> holder) {
            return holder.id();
        }

        return id;
    }

    public List<Ingredient> getInputs() {
        return inputs;
    }

    public List<ItemStack> getOutputs() {
        return outputs;
    }

    public List<FluidStack> getFluidInputs() {
        return fluidInputs;
    }

    public List<FluidStack> getFluidOutputs() {
        return fluidOutputs;
    }

    public List<Component> getTooltip() {
        return tooltip;
    }

    public Map<String, Object> getData() {
        return data;
    }

    @Nullable
    public Object get(String key) {
        return data.get(key);
    }

    @Nullable
    public Object getSource() {
        return source;
    }

    @Nullable
    public Recipe<?> getRecipe() {
        return source instanceof RecipeHolder<?> holder ? holder.value() : null;
    }

    void setSource(@Nullable Object source) {
        this.source = source;
    }

    static ScriptRecipe fromHolder(RecipeHolder<?> holder) {
        ScriptRecipe recipe = new ScriptRecipe();
        recipe.setSource(holder);

        for (Ingredient ingredient : holder.value().getIngredients()) {
            recipe.input(ingredient);
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level != null) {
            ItemStack result = holder.value().getResultItem(minecraft.level.registryAccess());

            if (!result.isEmpty()) {
                recipe.output(result);
            }
        }

        return recipe;
    }

    @Override
    public String toString() {
        return "ScriptRecipe[" + getId() + "]";
    }
}
