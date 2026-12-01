package nadiendev.kjsinfinityextras.compat.twilightforest;

import com.mojang.datafixers.util.Pair;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.component.RecipeValidationContext;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public final class PortalActivators {
    private PortalActivators() {
    }

    public static final TagKey<Item> ACTIVATOR_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(TwilightForestPlugin.MOD_ID, "portal/activator"));

    private static final List<KubeRecipe> PENDING = new CopyOnWriteArrayList<>();

    static void clear() {
        PENDING.clear();
    }

    public static class PortalActivatorKubeRecipe extends KubeRecipe {
        @Override
        public void validate(RecipeValidationContext cx) {
            newRecipe = false;
            PENDING.add(this);
        }
    }

    static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
            return;
        }

        List<KubeRecipe> recipes = new ArrayList<>(PENDING);
        PENDING.clear();
        recipes.removeIf(r -> r.removed);

        if (recipes.isEmpty()) {
            return;
        }

        try {
            Registry<Item> registry = event.getRegistryAccess().registryOrThrow(Registries.ITEM);
            Set<Holder<Item>> items = new LinkedHashSet<>();
            boolean keepDefault = false;

            for (KubeRecipe recipe : recipes) {
                Boolean keep = recipe.getValue(TwilightForestSchemas.PORTAL_KEEP_DEFAULT);
                keepDefault |= keep != null && keep;
                Ingredient ingredient = recipe.getValue(TwilightForestSchemas.PORTAL_ACTIVATOR_ITEM);

                if (ingredient != null) {
                    for (ItemStack stack : resolve(ingredient)) {
                        if (!stack.isEmpty()) {
                            items.add(stack.getItemHolder());
                        }
                    }
                }
            }

            Set<Holder<Item>> result = new LinkedHashSet<>();

            if (keepDefault) {
                registry.getTag(ACTIVATOR_TAG).ifPresent(set -> set.forEach(result::add));
            }

            result.addAll(items);

            if (result.isEmpty()) {
                ConsoleJS.SERVER.warn("[Twilight Forest] portal_activator recipes matched no items; the portal activator was not changed");
                return;
            }

            Map<TagKey<Item>, List<Holder<Item>>> tags = new HashMap<>();
            registry.getTags().forEach((Pair<TagKey<Item>, HolderSet.Named<Item>> pair) -> tags.put(pair.getFirst(), pair.getSecond().stream().toList()));
            tags.put(ACTIVATOR_TAG, List.copyOf(result));
            registry.bindTags(tags);

            ConsoleJS.SERVER.info("[Twilight Forest] Portal activator set to " + result.stream()
                .map(h -> h.unwrapKey().map(k -> k.location().toString()).orElse("?"))
                .collect(Collectors.joining(", ", "[", "]")));
        } catch (Exception ex) {
            ConsoleJS.SERVER.error("[Twilight Forest] Failed to apply portal_activator recipes: " + ex.getMessage());
        }
    }

    private static List<ItemStack> resolve(Ingredient ingredient) {
        if (ingredient.isCustom()) {
            return ingredient.getCustomIngredient().getItems().toList();
        }

        List<ItemStack> stacks = new ArrayList<>();

        for (Ingredient.Value value : ingredient.getValues()) {
            stacks.addAll(value.getItems());
        }

        return stacks;
    }
}
