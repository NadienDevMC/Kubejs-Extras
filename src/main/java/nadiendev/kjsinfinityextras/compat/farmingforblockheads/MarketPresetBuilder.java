package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public class MarketPresetBuilder {
    public final ResourceLocation id;
    private boolean enabled = true;
    private Ingredient ingredient = Ingredient.of(Items.EMERALD);
    private int count = 1;
    private Component tooltip;

    public MarketPresetBuilder(ResourceLocation id) {
        this.id = id;
    }

    public MarketPresetBuilder enabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public MarketPresetBuilder payment(Ingredient ingredient) {
        return payment(ingredient, 1);
    }

    public MarketPresetBuilder payment(Ingredient ingredient, int count) {
        this.ingredient = ingredient;
        this.count = Math.max(1, count);
        return this;
    }

    public MarketPresetBuilder paymentTooltip(Component tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @HideFromJS
    public JsonObject toJson(RegistryOps<JsonElement> ops) {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.add("payment", MarketPayment.CODEC.encodeStart(ops, new MarketPayment(ingredient, count, Optional.ofNullable(tooltip))).getOrThrow());
        return json;
    }
}
