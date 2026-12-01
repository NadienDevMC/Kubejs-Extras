package nadiendev.kjsinfinityextras.compat.mekanismcommon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.Wrapper;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.chemical.ChemicalIngredient;
import mekanism.api.recipes.ingredients.chemical.SingleChemicalIngredient;
import mekanism.api.recipes.ingredients.chemical.TagChemicalIngredient;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public final class MekanismChemicalParsing {
    public static final long DEFAULT_AMOUNT = 1000L;

    private MekanismChemicalParsing() {
    }

    private record Amounted(long amount, String rest) {
    }

    private static Object unwrap(Object from) {
        while (from instanceof Wrapper w) {
            from = w.unwrap();
        }
        return from;
    }

    private static Amounted splitAmount(String str) {
        String s = str.trim();
        int x = s.indexOf('x');

        if (x > 0) {
            String number = s.substring(0, x).trim();

            if (!number.isEmpty() && number.chars().allMatch(c -> Character.isDigit(c) || c == '_' || c == '.')) {
                long amount = (long) Double.parseDouble(number.replace("_", ""));

                if (amount < 1L) {
                    throw new IllegalArgumentException("Chemical amount must be at least 1 in '" + str + "'");
                }

                return new Amounted(amount, s.substring(x + 1).trim());
            }
        }

        return new Amounted(DEFAULT_AMOUNT, s);
    }

    public static Holder<Chemical> chemical(String id) {
        ResourceLocation location = ResourceLocation.parse(id.trim());
        return MekanismAPI.CHEMICAL_REGISTRY.getHolder(location)
            .<Holder<Chemical>>map(h -> h)
            .orElseThrow(() -> new IllegalArgumentException("Unknown Mekanism chemical '" + id + "'"));
    }

    public static ChemicalStack stack(Context cx, Object raw) {
        final Object from = unwrap(raw);

        if (from instanceof ChemicalStack stack) {
            return stack;
        } else if (from instanceof Chemical chemical) {
            return new ChemicalStack(MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(chemical), DEFAULT_AMOUNT);
        } else if (from instanceof CharSequence cs) {
            return stackFromString(cs.toString());
        }

        JsonElement json = JsonUtils.of(cx, from);

        if (json instanceof JsonPrimitive primitive && primitive.isString()) {
            return stackFromString(primitive.getAsString());
        }

        if (json instanceof JsonObject object && !object.has("id") && object.has("chemical")) {
            object = object.deepCopy();
            object.add("id", object.remove("chemical"));
            json = object;
        }

        return ChemicalStack.CODEC.parse(JsonOps.INSTANCE, json)
            .getOrThrow(error -> new IllegalArgumentException("Invalid chemical stack " + from + ": " + error));
    }

    private static ChemicalStack stackFromString(String str) {
        Amounted a = splitAmount(str);

        if (a.rest.startsWith("#")) {
            throw new IllegalArgumentException("A chemical output can not be a tag: '" + str + "'");
        }

        return new ChemicalStack(chemical(a.rest), a.amount);
    }

    public static ChemicalStackIngredient stackIngredient(Context cx, Object raw) {
        final Object from = unwrap(raw);

        if (from instanceof ChemicalStackIngredient ingredient) {
            return ingredient;
        } else if (from instanceof ChemicalIngredient ingredient) {
            return new ChemicalStackIngredient(ingredient, DEFAULT_AMOUNT);
        } else if (from instanceof ChemicalStack stack) {
            return new ChemicalStackIngredient(new SingleChemicalIngredient(stack.getChemicalHolder()), stack.getAmount());
        } else if (from instanceof Chemical chemical) {
            return new ChemicalStackIngredient(new SingleChemicalIngredient(MekanismAPI.CHEMICAL_REGISTRY.wrapAsHolder(chemical)), DEFAULT_AMOUNT);
        } else if (from instanceof CharSequence cs) {
            return stackIngredientFromString(cs.toString());
        }

        JsonElement json = JsonUtils.of(cx, from);

        if (json instanceof JsonPrimitive primitive && primitive.isString()) {
            return stackIngredientFromString(primitive.getAsString());
        }

        if (json instanceof JsonObject object && !object.has("amount")) {
            object = object.deepCopy();
            object.addProperty("amount", DEFAULT_AMOUNT);
            json = object;
        }

        return ChemicalStackIngredient.CODEC.parse(JsonOps.INSTANCE, json)
            .getOrThrow(error -> new IllegalArgumentException("Invalid chemical ingredient " + from + ": " + error));
    }

    private static ChemicalStackIngredient stackIngredientFromString(String str) {
        Amounted a = splitAmount(str);
        ChemicalIngredient ingredient;

        if (a.rest.startsWith("#")) {
            ingredient = new TagChemicalIngredient(TagKey.create(MekanismAPI.CHEMICAL_REGISTRY_NAME, ResourceLocation.parse(a.rest.substring(1))));
        } else {
            ingredient = new SingleChemicalIngredient(chemical(a.rest));
        }

        return new ChemicalStackIngredient(ingredient, a.amount);
    }
}
