package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import nadiendev.kjsinfinityextras.compat.ChainFunctions;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public interface FarmingForBlockheadsSchemas {
    String DEFAULT_CATEGORY = "farmingforblockheads:other";

    String DEFAULT_PRESET = "kjsinfinityextras:default";

    Codec<ItemStack> RESULT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(ItemStack::getItemHolder),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount),
        DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
    ).apply(instance, ItemStack::new));

    RecipeComponent<ItemStack> RESULT_COMPONENT = ItemStackComponent.ITEM_STACK.instance().withCodec(RESULT_CODEC);

    RecipeKey<ItemStack> RESULT = RESULT_COMPONENT.key("result", ComponentRole.OUTPUT);
    RecipeKey<String> CATEGORY = StringComponent.ID.key("category", ComponentRole.OTHER).optional(DEFAULT_CATEGORY).alwaysWrite();
    RecipeKey<String> PRESET = StringComponent.ID.key("preset", ComponentRole.OTHER).optional(DEFAULT_PRESET).alwaysWrite();
    RecipeKey<MarketPayment> PAYMENT = MarketPaymentComponent.TYPE.key("payment", ComponentRole.INPUT).defaultOptional().functionNames("payment", "price", "cost");
    RecipeKey<ItemStack> ICON = ItemStackComponent.ITEM_STACK.key("icon", ComponentRole.OTHER).defaultOptional();
    RecipeKey<Integer> SORT_INDEX = NumberComponent.INT.key("sortIndex", ComponentRole.OTHER).defaultOptional().functionNames("sortIndex", "sort_index");

    RecipeSchema MARKET = new RecipeSchema(RESULT, CATEGORY, PRESET, PAYMENT, ICON, SORT_INDEX)
        .constructor(RESULT)
        .constructor(RESULT, CATEGORY)
        .constructor(RESULT, CATEGORY, PRESET)
        .constructor(RESULT, CATEGORY, PRESET, PAYMENT)
        .function(paymentTooltipFunction())
        .uniqueId(RESULT);

    static RecipeFunctionInstance paymentTooltipFunction() {
        return ChainFunctions.function("paymentTooltip", 1, (cx, args) -> {
            MarketPayment payment = cx.recipe().getValue(PAYMENT);

            if (payment == null) {
                ConsoleJS.SERVER.error(".paymentTooltip(...) on " + cx.recipe().type.id + " needs .payment(...) before it, ignored");
                return;
            }

            Component tooltip = MarketPaymentComponent.toComponent(cx, ChainFunctions.arg(args, 0));
            cx.recipe().setValue(PAYMENT, new MarketPayment(payment.ingredient(), payment.count(), Optional.of(tooltip)));
        });
    }
}
