package nadiendev.kjsinfinityextras.compat;

import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class OwnedRecipeNamespace extends RecipeNamespace {
    private final Map<String, RecipeSchema> owned = new HashMap<>();

    private OwnedRecipeNamespace(RecipeNamespace original) {
        super(original.storage, original.name);
    }

    public static OwnedRecipeNamespace install(RecipeSchemaRegistry registry, String namespace) {
        RecipeNamespace current = registry.namespace(namespace);

        if (current instanceof OwnedRecipeNamespace existing) {
            return existing;
        }

        OwnedRecipeNamespace replacement = new OwnedRecipeNamespace(current);

        for (Entry<String, RecipeSchemaType> entry : current.entrySet()) {
            replacement.putDirect(entry.getKey(), entry.getValue());
        }

        current.storage.namespaces.put(namespace, replacement);
        return replacement;
    }

    public OwnedRecipeNamespace own(String id, RecipeSchema schema) {
        owned.put(id, schema);
        register(id, schema);
        return this;
    }

    private void putDirect(String key, RecipeSchemaType value) {
        super.put(key, value);
    }

    @Override
    public RecipeSchemaType put(String key, RecipeSchemaType value) {
        RecipeSchema schema = owned.get(key);

        if (schema != null && value != null && value.schema != schema) {
            KubeJSInfinityExtras.LOGGER.debug("Keeping KubeJS Infinity Extras' schema for {}:{} over a later registration", name, key);
            return get(key);
        }

        return super.put(key, value);
    }
}
