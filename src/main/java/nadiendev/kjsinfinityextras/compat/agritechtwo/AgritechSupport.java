package nadiendev.kjsinfinityextras.compat.agritechtwo;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.ChainFunctions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

public final class AgritechSupport {
    public static final String FERTILIZERS = "fertilizers";
    public static final String SOIL_MODIFIERS = "soil_modifiers";

    public final String modId;
    public final EventGroup group;
    public final TargetedEventHandler<String> registry;
    public final RecipeComponentType<PlanterDrop> dropType;

    public final RecipeSchema crop;
    public final RecipeSchema tree;

    private final AgritechDataMapKubeEvent.Data data = new AgritechDataMapKubeEvent.Data();

    public AgritechSupport(String modId, String eventGroupName) {
        this.modId = modId;
        this.group = EventGroup.of(eventGroupName);
        this.registry = group.startup("registry", () -> AgritechDataMapKubeEvent.class).requiredTarget(EventTargetType.STRING);
        this.dropType = RecipeComponentType.unit(KubeJSInfinityExtras.id(modId + "_drop"), PlanterDropComponent::new);

        RecipeComponent<List<PlanterDrop>> drops = dropType.instance().asListOrSelf();
        RecipeComponent<List<Ingredient>> ingredients = IngredientComponent.INGREDIENT.instance().asListOrSelf();

        RecipeKey<List<PlanterDrop>> cropDrops = drops.key("drops", ComponentRole.OUTPUT);
        RecipeKey<Ingredient> seed = IngredientComponent.INGREDIENT.key("seed", ComponentRole.INPUT);
        RecipeKey<List<Ingredient>> cropSoils = ingredients.key("soils", ComponentRole.INPUT).optional(List.of(soilTag("dirt_soils"))).alwaysWrite();

        this.crop = new RecipeSchema(cropDrops, seed, cropSoils)
            .constructor(cropDrops, seed)
            .constructor(cropDrops, seed, cropSoils)
            .function(outputFunction(cropDrops))
            .uniqueId(seed);

        RecipeKey<List<PlanterDrop>> treeDrops = drops.key("drops", ComponentRole.OUTPUT);
        RecipeKey<Ingredient> sapling = IngredientComponent.INGREDIENT.key("sapling", ComponentRole.INPUT);
        RecipeKey<List<Ingredient>> treeSoils = ingredients.key("soils", ComponentRole.INPUT).optional(List.of(soilTag("tree_soils"))).alwaysWrite();

        this.tree = new RecipeSchema(treeDrops, sapling, treeSoils)
            .constructor(treeDrops, sapling)
            .constructor(treeDrops, sapling, treeSoils)
            .function(outputFunction(treeDrops))
            .uniqueId(sapling);
    }

    private static RecipeFunctionInstance outputFunction(RecipeKey<List<PlanterDrop>> drops) {
        return ChainFunctions.function("output", 4, (cx, args) -> {
            PlanterDrop base = PlanterDropComponent.wrapDrop(cx, ChainFunctions.arg(args, 0));
            List<Number> numbers = ChainFunctions.numbers(args, 1);
            int min = base.min();
            int max = base.max();
            float chance = base.chance();

            if (numbers.size() == 1) {
                chance = numbers.get(0).floatValue();
            } else if (numbers.size() >= 2) {
                min = numbers.get(0).intValue();
                max = Math.max(min, numbers.get(1).intValue());

                if (numbers.size() >= 3) {
                    chance = numbers.get(2).floatValue();
                }
            }

            if (chance < 0F || chance > 1F) {
                ConsoleJS.SERVER.error(".output(" + args.getFirst() + "): chance " + chance + " must be between 0 and 1, clamped");
                chance = Math.clamp(chance, 0F, 1F);
            }

            ChainFunctions.append(cx.recipe(), drops, new PlanterDrop(base.item(), min, max, chance));
        });
    }

    private Ingredient soilTag(String path) {
        return Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(modId, path)));
    }

    public void registerEvents(EventGroupRegistry registry) {
        registry.register(group);
    }

    public void initStartup() {
        for (String target : new String[]{FERTILIZERS, SOIL_MODIFIERS}) {
            try {
                registry.post(ScriptType.STARTUP, target, new AgritechDataMapKubeEvent(target, data));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run {} '{}' startup scripts", modId, target, ex);
            }
        }
    }

    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(dropType);
    }

    public RecipeNamespace registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(modId);
        namespace.register("crop", crop);
        namespace.register("tree", tree);
        return namespace;
    }

    public void generateData(KubeDataGenerator generator) {
        writeDataMap(generator, FERTILIZERS, data.fertilizers, data.removedFertilizers);
        writeDataMap(generator, SOIL_MODIFIERS, data.soils, data.removedSoils);
    }

    private void writeDataMap(KubeDataGenerator generator, String name, Map<String, JsonObject> values, List<String> removed) {
        if (values.isEmpty() && removed.isEmpty()) {
            return;
        }

        JsonObject json = new JsonObject();
        json.addProperty("replace", false);

        JsonObject valuesJson = new JsonObject();
        values.forEach(valuesJson::add);
        json.add("values", valuesJson);

        if (!removed.isEmpty()) {
            JsonArray removeJson = new JsonArray();
            removed.forEach(removeJson::add);
            json.add("remove", removeJson);
        }

        generator.json(ResourceLocation.fromNamespaceAndPath(modId, "data_maps/item/" + name), json);
    }
}
