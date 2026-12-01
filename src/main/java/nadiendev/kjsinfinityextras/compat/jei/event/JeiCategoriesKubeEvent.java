package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptCategoryBuilder;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class JeiCategoriesKubeEvent extends JeiRegistrationKubeEvent<IRecipeCategoryRegistration> {
    private final List<ScriptCategoryBuilder> builders = new ArrayList<>();

    public JeiCategoriesKubeEvent(IRecipeCategoryRegistration registration) {
        super(registration);
    }

    @Override
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return getRegistration().getJeiHelpers();
    }

    public ScriptCategoryBuilder create(String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id.contains(":") ? id : "kubejs:" + id);

        if (location == null) {
            ConsoleJS.CLIENT.error("JEIEvents.registerCategories: invalid category id '" + id + "', using 'kubejs:invalid'");
            location = ResourceLocation.fromNamespaceAndPath("kubejs", "invalid");
        }

        ScriptCategoryBuilder builder = new ScriptCategoryBuilder(location, getRegistration().getJeiHelpers().getGuiHelper());
        builders.add(builder);
        return builder;
    }

    public JeiCategoriesKubeEvent add(IRecipeCategory<?> category) {
        if (category != null) {
            getRegistration().addRecipeCategories(category);
        }

        return this;
    }

    public List<ScriptCategoryBuilder> getBuilders() {
        return builders;
    }
}
