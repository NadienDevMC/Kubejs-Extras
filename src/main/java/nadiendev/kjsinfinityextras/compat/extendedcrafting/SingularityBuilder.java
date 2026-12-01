package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import com.blakebr0.cucumber.crafting.ingredient.IngredientWithCount;
import com.blakebr0.extendedcrafting.config.ModConfigs;
import com.blakebr0.extendedcrafting.crafting.recipe.CompressorRecipe;
import com.blakebr0.extendedcrafting.singularity.Singularity;
import com.blakebr0.extendedcrafting.singularity.SingularityUtils;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class SingularityBuilder {
    static final List<SingularityBuilder> ALL = new ArrayList<>();

    private static final Pattern LANG_KEY = Pattern.compile("^[a-z0-9_]+(\\.[a-z0-9_]+)+$");

    public final ResourceLocation id;
    private String name;
    private String langKey;
    private int overlayColor = 0xFFFFFF;
    private int underlayColor = 0xA0A0A0;
    private String tag;
    private final List<String> items = new ArrayList<>();
    private int materialCount = -1;
    private boolean inUltimateSingularity = true;
    private boolean recipe = true;
    private String catalyst;
    private int powerCost = -1;
    private int powerRate = -1;

    public SingularityBuilder(ResourceLocation id) {
        this.id = id;
    }

    public SingularityBuilder name(String name) {
        if (LANG_KEY.matcher(name).matches()) {
            return lang(name);
        }

        this.name = name;
        return this;
    }

    public SingularityBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    @HideFromJS
    public String translationKey() {
        return langKey != null ? langKey : "singularity." + id.getNamespace() + "." + id.getPath();
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        ScriptLang.generate(event, id.getNamespace(), translationKey(), langKey, name, id.getPath());
    }

    public SingularityBuilder colors(Object overlay, Object underlay) {
        this.overlayColor = parseColor(overlay);
        this.underlayColor = parseColor(underlay);
        return this;
    }

    public SingularityBuilder color(Object color) {
        int c = parseColor(color);
        this.overlayColor = c;
        int r = ((c >> 16) & 0xFF) * 2 / 3;
        int g = ((c >> 8) & 0xFF) * 2 / 3;
        int b = (c & 0xFF) * 2 / 3;
        this.underlayColor = (r << 16) | (g << 8) | b;
        return this;
    }

    public SingularityBuilder ingredient(String ingredient) {
        this.items.clear();
        this.tag = null;

        if (ingredient.startsWith("#")) {
            this.tag = ingredient.substring(1);
        } else {
            this.items.add(ingredient);
        }

        return this;
    }

    public SingularityBuilder items(String... ids) {
        this.tag = null;
        this.items.clear();
        this.items.addAll(List.of(ids));
        return this;
    }

    public SingularityBuilder materialCount(int count) {
        this.materialCount = count;
        return this;
    }

    public SingularityBuilder count(int count) {
        return materialCount(count);
    }

    public SingularityBuilder inUltimateSingularity(boolean value) {
        this.inUltimateSingularity = value;
        return this;
    }

    public SingularityBuilder catalyst(String catalyst) {
        this.catalyst = catalyst;
        return this;
    }

    public SingularityBuilder powerCost(int powerCost) {
        this.powerCost = powerCost;
        return this;
    }

    public SingularityBuilder energy(int powerCost) {
        return powerCost(powerCost);
    }

    public SingularityBuilder powerRate(int powerRate) {
        this.powerRate = powerRate;
        return this;
    }

    public SingularityBuilder noRecipe() {
        this.recipe = false;
        return this;
    }

    @HideFromJS
    public Singularity build() {
        int[] colors = {overlayColor & 0xFFFFFF, underlayColor & 0xFFFFFF};

        if (tag != null) {
            return new Singularity(id, translationKey(), colors, tag, materialCount, inUltimateSingularity);
        }

        Ingredient ingredient = Ingredient.EMPTY;
        List<Item> resolved = new ArrayList<>();

        for (String item : items) {
            Item value = BuiltInRegistries.ITEM.get(ResourceLocation.parse(item));

            if (value == Items.AIR) {
                KubeJSInfinityExtras.LOGGER.warn("Singularity '{}': unknown item '{}'", id, item);
            } else {
                resolved.add(value);
            }
        }

        if (!resolved.isEmpty()) {
            ingredient = Ingredient.of(resolved.toArray(Item[]::new));
        }

        return new Singularity(id, translationKey(), colors, ingredient, materialCount, inUltimateSingularity);
    }

    @HideFromJS
    @Nullable
    public RecipeHolder<CompressorRecipe> buildRecipe(Singularity singularity) {
        if (!recipe || !ModConfigs.SINGULARITY_DEFAULT_RECIPES.get()) {
            return null;
        }

        Ingredient.Value value;

        if (tag != null) {
            var tagKey = ItemTags.create(ResourceLocation.parse(tag));

            if (BuiltInRegistries.ITEM.getTag(tagKey).isEmpty()) {
                KubeJSInfinityExtras.LOGGER.warn("Singularity '{}': tag '#{}' is empty, no compressor recipe generated", id, tag);
                return null;
            }

            value = new Ingredient.TagValue(tagKey);
        } else {
            Ingredient ingredient = singularity.getIngredient();

            if (ingredient.isEmpty()) {
                return null;
            }

            value = ingredient.getValues()[0];
        }

        String catalystId = catalyst != null ? catalyst : ModConfigs.SINGULARITY_DEFAULT_CATALYST.get();
        Ingredient catalystIngredient = catalystId.startsWith("#")
            ? Ingredient.of(ItemTags.create(ResourceLocation.parse(catalystId.substring(1))))
            : Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(catalystId)));

        int cost = powerCost >= 0 ? powerCost : ModConfigs.SINGULARITY_POWER_REQUIRED.get();
        int rate = powerRate >= 0 ? powerRate : ModConfigs.COMPRESSOR_POWER_RATE.get();
        var inputs = NonNullList.of(IngredientWithCount.EMPTY, new IngredientWithCount(value, singularity.getIngredientCount()));
        var recipeId = KubeJSInfinityExtras.id("singularity/" + id.getNamespace() + "/" + id.getPath());

        return new RecipeHolder<>(recipeId, new CompressorRecipe(inputs, SingularityUtils.getItemForSingularity(singularity), catalystIngredient, cost, rate));
    }

    static int parseColor(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }

        String s = String.valueOf(value).trim();

        if (s.startsWith("#")) {
            s = s.substring(1);
        } else if (s.startsWith("0x") || s.startsWith("0X")) {
            s = s.substring(2);
        }

        return (int) Long.parseLong(s, 16);
    }
}
