package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeMachine.Built;
import nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeMachine.Category;
import nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeMachine.Field;
import nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeMachine.InputSlot;
import nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeMachine.Kind;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.args;
import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.array;
import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.built;
import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.error;
import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.id;
import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.oneOrArray;
import static nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeContext.quote;

final class RecipeMachines {
    static final String EC = "extendedcrafting";
    static final String VANILLA = "vanilla";

    private static final Map<String, RecipeMachine> BY_ID = new LinkedHashMap<>();
    private static final List<Category> CATEGORIES = new ArrayList<>();

    private static final String[] TEMPERATURES = {null, "normal", "hot", "superheated", "chilled"};
    private static final String[] TEMPERATURE_OPTIONS = {"option.default", "option.normal", "option.hot", "option.superheated", "option.chilled"};
    private static final List<String> MESH_TYPES = List.of("cloth", "iron", "gold", "diamond", "blazing");
    private static final List<String> EXTRACTOR_SIDES = List.of("down", "up", "north", "south", "west", "east");
    static final RecipeMachine DEFAULT;

    private RecipeMachines() {
    }

    static RecipeMachine byId(String id) {
        return BY_ID.getOrDefault(id, DEFAULT);
    }

    static RecipeMachine find(String id) {
        RecipeMachine machine = BY_ID.get(id);
        return machine != null && available(machine.category()) ? machine : null;
    }

    static boolean available(String category) {
        for (Category c : CATEGORIES) {
            if (c.id().equals(category)) {
                return c.modId() == null || ModList.get().isLoaded(c.modId());
            }
        }

        return false;
    }

    static List<Category> categories() {
        List<Category> out = new ArrayList<>();

        for (Category category : CATEGORIES) {
            if (available(category.id())) {
                out.add(category);
            }
        }

        return out;
    }

    static List<RecipeMachine> machines(String category) {
        List<RecipeMachine> out = new ArrayList<>();

        for (RecipeMachine machine : BY_ID.values()) {
            if (machine.category().equals(category)) {
                out.add(machine);
            }
        }

        return out;
    }

    static {
        category(EC, EC, "category.extendedcrafting");
        category(VANILLA, null, "category.vanilla");
        extendedCrafting();
        vanilla();
        ae2();
        nuclearCraft();
        mekanism();
        hephaestus();
        twilightForest();
        xyCraft();
        adAstra();
        excessiveUtilities();
        irregularImplements();
        createAddition();
        farmingForBlockheads();
        enchanted();
        agritech();
        botanyPots();
        justDireThings();
        justDynaThings();
        ftbStuff();
        masterfulBotany();
        apotheosis();
        DEFAULT = BY_ID.get(EC + ".basic");
    }

    private static void category(String id, String modId, String labelKey) {
        CATEGORIES.add(new Category(id, modId, labelKey));
    }

    private static void extendedCrafting() {
        String[] names = {"basic", "advanced", "elite", "ultimate"};

        for (int tier = 1; tier <= 4; tier++) {
            int t = tier;
            def(EC, names[tier - 1], null).label("mode." + names[tier - 1]).square(tier * 2 + 1).out(1)
                .shape().choice("tier", null, null, "tier.exact", "tier.any")
                .build(ctx -> ecTable(ctx, t, ctx.choice("tier") == 0 ? ".tier(" + t + ")" : "", "table"));
        }

        def(EC, "ender", null).label("mode.ender").square(3).out(1).shape()
            .field("craftingTime", Kind.INT, "craftingTime", "field.craftingTime.tooltip")
            .build(ctx -> ecTable(ctx, 0, ctx.chains(), "ender_crafter"));
        def(EC, "flux", null).label("mode.flux").square(3).out(1).shape()
            .field("powerRequired", Kind.INT, "powerRequired", "field.powerRequired.tooltip")
            .field("powerRate", Kind.INT, "powerRate", "field.powerRate.tooltip")
            .build(ctx -> ecTable(ctx, 0, ctx.chains(), "flux_crafter"));
        def(EC, "combination", null).label("mode.combination").square(7).core().out(1)
            .field("powerCost", Kind.INT, "powerCost", "field.powerCost.tooltip")
            .field("powerRate", Kind.INT, "powerRate", "field.powerRate.tooltip")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<ItemStack> pedestals = new ArrayList<>();

                for (int i = 0; i < 49; i++) {
                    pedestals.add(ctx.square(i));
                }

                return ec(ctx, out, "combination", KubeRecipeWriter.combination(ctx.core, pedestals, ctx.chains(), ctx.ops));
            });
        def(EC, "compressor", null).label("mode.compressor").core().catalyst().out(1)
            .field("inputCount", Kind.INT, null, "field.inputCount.tooltip")
            .field("powerCost", Kind.INT, "powerCost", "field.powerCost.tooltip")
            .field("powerRate", Kind.INT, "powerRate", "field.powerRate.tooltip")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                String suffix = ctx.catalyst.isEmpty() ? "" : ".catalyst(" + quote(KubeRecipeWriter.ingredientString(ctx.catalyst, false, ctx.ops)) + ")";
                String count = ctx.number("inputCount");
                int inputCount = count != null && Long.parseLong(count) > 0 ? (int) Math.min(Integer.MAX_VALUE, Long.parseLong(count)) : ctx.core.getCount();
                return ec(ctx, out, "compressor", KubeRecipeWriter.compressor(ctx.core, inputCount, suffix + ctx.chains(), ctx.ops));
            });
    }

    private static Built ecTable(RecipeContext ctx, int tier, String suffix, String kind) {
        ItemStack out = ctx.requireOut(0);
        boolean shapeless = ctx.choice("shape") == 1;
        String type = (shapeless ? "shapeless_" : "shaped_") + kind;
        return ec(ctx, out, type, KubeRecipeWriter.table(ctx::square, ctx.machine.square(), shapeless, true, suffix, ctx.ops));
    }

    private static Built ec(RecipeContext ctx, ItemStack out, String type, KubeRecipeWriter.Recipe recipe) {
        if (recipe.error() != null) {
            throw new RecipeContext.RecipeError(recipe.error());
        }

        return built("recipes.extendedcrafting." + type + "(" + ctx.item(out) + ", " + recipe.arguments() + ")" + recipe.suffix(),
            "extendedcrafting/" + type, id(out));
    }

    private static void vanilla() {
        def(VANILLA, "shaped", "event.shaped(result, pattern, key)").square(3).out(1).build(ctx -> vanillaGrid(ctx, false));
        def(VANILLA, "shapeless", "event.shapeless(result, ingredients)").square(3).out(1).build(ctx -> vanillaGrid(ctx, true));

        String[][] cooking = {{"smelting", "smelting"}, {"blasting", "blasting"}, {"smoking", "smoking"}, {"campfire_cooking", "campfireCooking"}};

        for (String[] type : cooking) {
            def(VANILLA, type[0], "event." + type[1] + "(result, ingredient)").in(4, 3).out(1)
                .n("xp", "xp").i("cookingTime", "cookingTime")
                .build(ctx -> {
                    ItemStack out = ctx.requireOut(0);
                    return built(type[1] + "(" + args(ctx.item(out), ctx.ing(ctx.requireIn(0))) + ")" + ctx.chains(), "minecraft/" + type[0], id(out));
                });
        }

        def(VANILLA, "stonecutting", "event.stonecutting(result, ingredient)").in(4, 3).out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("stonecutting(" + args(ctx.item(out), ctx.ing(ctx.requireIn(0))) + ")", "minecraft/stonecutting", id(out));
            });
        def(VANILLA, "smithing", "event.smithing(result, template, base, addition)")
            .in(4, 2, "template").in(4, 4, "base").in(4, 6, "addition").out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                String base = ctx.ing(ctx.requireIn(1));
                String addition = ctx.ing(ctx.requireIn(2));
                String call = ctx.in(0).isEmpty() ? args(ctx.item(out), base, addition) : args(ctx.item(out), ctx.ing(ctx.in(0)), base, addition);
                return built("smithing(" + call + ")", "minecraft/smithing_transform", id(out));
            });
    }

    private static Built vanillaGrid(RecipeContext ctx, boolean shapeless) {
        ItemStack out = ctx.requireOut(0);
        KubeRecipeWriter.Recipe recipe = KubeRecipeWriter.table(ctx::square, 3, shapeless, true, "", ctx.ops);

        if (recipe.error() != null) {
            throw new RecipeContext.RecipeError(recipe.error());
        }

        String type = shapeless ? "shapeless" : "shaped";
        return built(type + "(" + ctx.item(out) + ", " + recipe.arguments() + ")", "minecraft/" + type, id(out));
    }

    private static void ae2() {
        category("ae2", "ae2", null);
        def("ae2", "inscriber", "event.recipes.ae2.inscriber(result, middle).top(x).bottom(y)")
            .in(2, 4, "top").in(4, 4, "middle").in(6, 4, "bottom").out(1)
            .choice("mode", "choice.mode", "press() / inscribe()", "option.default", "option.press", "option.inscribe")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                StringBuilder call = new StringBuilder("recipes.ae2.inscriber(" + args(ctx.item(out), ctx.ing(ctx.requireIn(1))) + ")");

                if (!ctx.in(0).isEmpty()) {
                    call.append(".top(").append(ctx.ing(ctx.in(0))).append(')');
                }

                if (!ctx.in(2).isEmpty()) {
                    call.append(".bottom(").append(ctx.ing(ctx.in(2))).append(')');
                }

                switch (ctx.choice("mode")) {
                    case 1 -> call.append(".press()");
                    case 2 -> call.append(".inscribe()");
                    default -> {
                    }
                }

                return built(call.toString(), "ae2/inscriber", id(out));
            });
        simple("ae2", "ae2", "charger", false);
        def("ae2", "transform", "event.recipes.ae2.transform(result, ingredients)").grid(3, 3, 2, 3).out(1)
            .choice("circumstance", "choice.circumstance", "explosion()", "option.water", "option.explosion")
            .t("fluid", null)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> ingredients = new ArrayList<>();

                for (int i = 0; i < ctx.machine.inputs().size(); i++) {
                    ItemStack stack = ctx.in(i);

                    for (int n = 0; n < Math.min(stack.getCount(), 16); n++) {
                        ingredients.add(ctx.ing(stack));
                    }
                }

                if (ingredients.isEmpty()) {
                    throw noInputs();
                }

                String fluid = ctx.idText("fluid", true, false);
                boolean explosion = ctx.choice("circumstance") == 1;

                if (explosion && fluid != null) {
                    throw error("explosion_or_fluid", "Choose either an explosion or a fluid, not both.");
                }

                String suffix = explosion ? ".explosion()" : fluid != null ? ".fluid(" + fluid + ")" : "";
                return built("recipes.ae2.transform(" + args(ctx.item(out), array(ingredients)) + ")" + suffix, "ae2/transform", id(out));
            });
        def("ae2", "entropy", "event.recipes.ae2.entropy(outputBlock, inputBlock).mode(m)").in(4, 3, "input").out(1)
            .choice("entropyMode", "choice.mode", "mode('heat' | 'cool')", "option.default", "option.heat", "option.cool")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                String call = "recipes.ae2.entropy(" + args(ctx.block(out, Component.translatable("gui.kjsinfinityextras.recipe_maker.output")),
                    ctx.block(ctx.requireIn(0), ctx.slotName(0))) + ")";
                int mode = ctx.choice("entropyMode");
                call += mode == 1 ? ".mode('heat')" : mode == 2 ? ".mode('cool')" : "";
                return built(call, "ae2/entropy", id(out));
            });
    }

    private static void nuclearCraft() {
        category("nuclearcraft", "nuclearcraft", null);
        nc("alloy_smelter", 2, 1, false, false);
        nc("analyzer", 1, 1, false, false);
        nc("assembler", 4, 1, false, false);
        nc("centrifuge", 0, 0, true, true);
        nc("chemical_reactor", 0, 0, true, true);
        nc("crystallizer", 0, 1, true, false);
        nc("decay_hastener", 1, 1, false, false);
        nc("electrolyzer", 0, 0, true, true);
        nc("extractor", 1, 1, false, true);
        nc("fluid_enricher", 1, 0, true, true);
        nc("fluid_infuser", 1, 1, true, false);
        nc("fuel_reprocessor", 1, 4, false, false);
        nc("gas_scrubber", 0, 0, true, true);
        nc("ingot_former", 0, 1, true, false);
        nc("irradiator", 1, 1, false, false);
        nc("isotope_separator", 1, 2, false, false);
        nc("leacher", 1, 0, true, true);
        nc("manufactory", 1, 1, false, false);
        nc("melter", 1, 0, false, true);
        nc("msr_controller", 1, 1, false, false);
        nc("pressurizer", 1, 1, false, false);
        nc("pump", 1, 0, false, true);
        nc("rock_crusher", 1, 3, false, false);
        nc("steam_turbine", 0, 0, true, true);
        nc("subatomic_liquifier", 1, 0, false, true);
        nc("supercooler", 0, 0, true, true);

        simple("nuclearcraft", "nuclearcraft", "fission_reactor", false).i("time", "time").i("power", "power").i("heat", "heat").rebuild();
        simple("nuclearcraft", "nuclearcraft", "nuclear_blast", false).n("chance", "chance").rebuild();
        simple("nuclearcraft", "nuclearcraft", "kugelblitz_chamber", false).n("timeModifier", "timeModifier").n("powerModifier", "powerModifier").rebuild();
    }

    private static void nc(String type, int itemIn, int itemOut, boolean fluidIn, boolean fluidOut) {
        Def def = def("nuclearcraft", type, "event.recipes.nuclearcraft." + type + "(outputs, inputs)");

        switch (itemIn) {
            case 1 -> def.in(4, 3);
            case 2 -> def.in(4, 2).in(4, 4);
            case 4 -> def.grid(3, 2, 2, 2);
            default -> {
            }
        }

        def.out(itemOut);

        if (fluidIn) {
            def.t("fluidsIn", null);
        }

        if (fluidOut) {
            def.t("fluidsOut", null);
        }

        def.i("time", "time").i("energy", "energy").build(ctx -> {
            List<String> outputs = ctx.outputs();
            List<String> inputs = ctx.inputs(true);

            if (fluidOut) {
                outputs.addAll(ctx.fluids("fluidsOut", false));
            }

            if (fluidIn) {
                inputs.addAll(ctx.fluids("fluidsIn", false));
            }

            if (inputs.isEmpty()) {
                throw noInputs();
            }

            if (outputs.isEmpty()) {
                throw noOutputs();
            }

            ItemStack first = ctx.firstOutput();
            ResourceLocation outputId = !first.isEmpty() ? id(first) : ctx.amountId("fluidsOut");
            return built("recipes.nuclearcraft." + type + "(" + args(oneOrArray(outputs), oneOrArray(inputs)) + ")" + ctx.chains(),
                "nuclearcraft/" + type, outputId);
        });
    }

    private static void mekanism() {
        category("mekmm", "mekmm", null);
        def("mekmm", "planting", "event.recipes.mekmm.planting(result, seed, chemical)").in(4, 3, "seed").out(2)
            .t("chemicalIn", null).n("secondaryChance", null)
            .choice("perTickUsage", "choice.perTickUsage", "perTickUsage(false)", "option.default", "option.no")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                StringBuilder call = new StringBuilder("recipes.mekmm.planting(" + args(ctx.item(out), ctx.sized(ctx.requireIn(0)),
                    ctx.amountString("chemicalIn", true)) + ")");
                String chance = ctx.number("secondaryChance");

                if (!ctx.out(1).isEmpty()) {
                    call.append(".secondaryOutput(").append(ctx.item(ctx.out(1))).append(')');
                    call.append(".secondaryChance(").append(chance != null ? chance : "1").append(')');
                }

                if (ctx.choice("perTickUsage") == 1) {
                    call.append(".perTickUsage(false)");
                }

                return built(call.toString(), "mekmm/planting", id(out));
            });
        simple("mekmm", "mekmm", "recycler", true).n("chance", "chance").rebuild();
        def("mekmm", "stamper", "event.recipes.mekmm.stamper(result, input, mold)").in(4, 2, "input").in(4, 5, "mold").out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.mekmm.stamper(" + args(ctx.item(out), ctx.sized(ctx.requireIn(0)), ctx.ing(ctx.requireIn(1))) + ")",
                    "mekmm/stamper", id(out));
            });
        simple("mekmm", "mekmm", "lathe", true);
        simple("mekmm", "mekmm", "rolling_mill", true);
        def("mekmm", "pressing", "event.recipes.mekmm.pressing(result, primary, secondary, tertiary)")
            .in(4, 2, "primary").in(4, 4, "secondary").in(4, 6, "tertiary").out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.mekmm.pressing(" + args(ctx.item(out), ctx.sized(ctx.requireIn(0)), ctx.sized(ctx.requireIn(1)),
                    ctx.sized(ctx.requireIn(2))) + ")", "mekmm/pressing", id(out));
            });

        category("mekanismelements", "mekanismelements", null);
        def("mekanismelements", "adsorption", "event.recipes.mekanismelements.adsorption(chemical, item, fluid)").in(4, 3, "input")
            .t("chemicalOut", null).t("fluidIn", null)
            .build(ctx -> built("recipes.mekanismelements.adsorption(" + args(ctx.amountString("chemicalOut", true),
                ctx.sized(ctx.requireIn(0)), ctx.amountString("fluidIn", true)) + ")", "mekanismelements/adsorption", ctx.amountId("chemicalOut")));
        def("mekanismelements", "chemical_demolition", "event.recipes.mekanismelements.chemical_demolition(main, secondary, item, chemical)")
            .in(4, 3, "input").out(2).t("chemicalIn", null)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.mekanismelements.chemical_demolition(" + args(ctx.item(out), ctx.item(ctx.requireOut(1)),
                    ctx.sized(ctx.requireIn(0)), ctx.amountString("chemicalIn", true)) + ")", "mekanismelements/chemical_demolition", id(out));
            });
        def("mekanismelements", "infinity_ore_reprocessing", "event.recipes.mekanismelements.infinity_ore_reprocessing(result, item, chemical)")
            .in(4, 3, "input").out(1).t("chemicalIn", null)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.mekanismelements.infinity_ore_reprocessing(" + args(ctx.item(out), ctx.sized(ctx.requireIn(0)),
                    ctx.amountString("chemicalIn", true)) + ")", "mekanismelements/infinity_ore_reprocessing", id(out));
            });
        def("mekanismelements", "radiation_irradiating", "event.recipes.mekanismelements.radiation_irradiating(chemical, item, chemical)")
            .in(4, 3, "input").t("chemicalOut", null).t("chemicalIn", null)
            .build(ctx -> built("recipes.mekanismelements.radiation_irradiating(" + args(ctx.amountString("chemicalOut", true),
                ctx.sized(ctx.requireIn(0)), ctx.amountString("chemicalIn", true)) + ")", "mekanismelements/radiation_irradiating",
                ctx.amountId("chemicalOut")));
    }

    private static void hephaestus() {
        category("hephaestus", "hephaestus", null);
        def("hephaestus", "melting", "event.recipes.hephaestus.melting(fluid, ingredient)").in(4, 3, "input")
            .t("fluidOut", null).t("fuel", null).i("temperature", "temperature").i("time", "time")
            .choice("damageable", "choice.damageable", "damageable(true)", "option.default", "option.yes")
            .build(ctx -> {
                StringBuilder call = new StringBuilder("recipes.hephaestus.melting(" + args(ctx.fluid("fluidOut", true), ctx.ing(ctx.requireIn(0))) + ")");
                String fuel = ctx.fluid("fuel", false);

                if (fuel != null) {
                    call.append(".fuel(").append(fuel).append(')');
                }

                call.append(ctx.chains());

                if (ctx.choice("damageable") == 1) {
                    call.append(".damageable(true)");
                }

                return built(call.toString(), "hephaestus/melting", ctx.amountId("fluidOut"));
            });
        casting("casting_table", "coolingTime");
        casting("casting_basin", "time");
        def("hephaestus", "alloying", "event.recipes.hephaestus.alloying(fluid, fluids)")
            .t("fluidOut", null).t("fluidsIn", null).i("temperature", "temperature")
            .build(ctx -> built("recipes.hephaestus.alloying(" + args(ctx.fluid("fluidOut", true), array(ctx.fluids("fluidsIn", true))) + ")"
                + ctx.chains(), "hephaestus/alloying", ctx.amountId("fluidOut")));
    }

    private static void casting(String type, String timeMethod) {
        def("hephaestus", type, "event.recipes.hephaestus." + type + "(result, fluid).cast(x)").in(4, 3, "cast").out(1)
            .t("fluidIn", null).i(timeMethod, timeMethod)
            .choice("castConsumed", "choice.castConsumed", "castConsumed(true)", "option.default", "option.yes")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                StringBuilder call = new StringBuilder("recipes.hephaestus." + type + "(" + args(ctx.item(out), ctx.fluid("fluidIn", true)) + ")");

                if (!ctx.in(0).isEmpty()) {
                    call.append(".cast(").append(ctx.ing(ctx.in(0))).append(')');

                    if (ctx.choice("castConsumed") == 1) {
                        call.append(".castConsumed(true)");
                    }
                }

                call.append(ctx.chains());
                return built(call.toString(), "hephaestus/" + type, id(out));
            });
    }

    private static void twilightForest() {
        category("twilightforest", "twilightforest", null);
        def("twilightforest", "uncrafting", "event.recipes.twilightforest.uncrafting(pattern, key, input)").square(3).in(7, 4, "uncrafted")
            .i("count", null).i("cost", "cost")
            .build(ctx -> {
                ItemStack input = ctx.requireIn(0);
                KubeRecipeWriter.Recipe recipe = KubeRecipeWriter.table(ctx::square, 3, false, true, "", ctx.ops);

                if (recipe.error() != null) {
                    throw new RecipeContext.RecipeError(recipe.error());
                }

                String count = ctx.number("count");

                if (count == null && input.getCount() > 1) {
                    count = Integer.toString(input.getCount());
                }

                String call = "recipes.twilightforest.uncrafting(" + recipe.arguments() + ", " + ctx.ing(input) + ")"
                    + (count != null ? ".inputCount(" + count + ")" : "") + ctx.chains();
                return built(call, "twilightforest/uncrafting", id(input));
            });
        simple("twilightforest", "twilightforest", "drying", false).i("dryingTime", "dryingTime").rebuild();

        def("twilightforest", "portal_activator", "event.recipes.twilightforest.portal_activator(item).keepDefault()").in(4, 3, "input")
            .choice("keepDefault", "choice.keepDefault", "keepDefault()", "option.no", "option.yes")
            .build(ctx -> {
                ItemStack input = ctx.requireIn(0);
                return built("recipes.twilightforest.portal_activator(" + ctx.ing(input) + ")" + (ctx.choice("keepDefault") == 1 ? ".keepDefault()" : ""),
                    "twilightforest/portal_activator", id(input));
            });
    }

    private static void xyCraft() {
        String ns = "xycraft_machines";
        category(ns, ns, null);

        def(ns, "extractor", "event.recipes.xycraft_machines.extractor(output, targetBlock).catalyst(x).adjacent(x)")
            .in(5, 2, "target").in(5, 6, "catalyst").in(2, 3).in(2, 4, "adjacent").in(2, 5)
            .out(1).t("fluidOut", null).i("ticks", "ticks").t("directions", null)
            .build(ctx -> {
                String target = ctx.block(ctx.requireIn(0), ctx.slotName(0));
                String out = !ctx.out(0).isEmpty() ? ctx.item(ctx.out(0)) : ctx.fluid("fluidOut", true);
                ResourceLocation outputId = !ctx.out(0).isEmpty() ? id(ctx.out(0)) : ctx.amountId("fluidOut");
                StringBuilder call = new StringBuilder("recipes.xycraft_machines.extractor(" + args(out, target) + ")");

                if (!ctx.in(1).isEmpty()) {
                    String fluid = containedFluid(ctx.in(1));
                    call.append(fluid != null ? ".catalystFluid(" + fluid + ")" : ".catalyst(" + ctx.block(ctx.in(1), ctx.slotName(1)) + ")");
                }

                for (int i = 2; i < 5; i++) {
                    if (!ctx.in(i).isEmpty()) {
                        String fluid = containedFluid(ctx.in(i));
                        call.append(fluid != null ? ".adjacentFluid(" + fluid + ")" : ".adjacent(" + ctx.block(ctx.in(i), ctx.slotName(i)) + ")");
                    }
                }

                call.append(ctx.chains());
                String directions = ctx.text("directions");

                if (directions != null) {
                    List<String> sides = new ArrayList<>();

                    for (String side : directions.toLowerCase(Locale.ROOT).split("[,\\s]+")) {
                        if (side.isEmpty()) {
                            continue;
                        }

                        if (!EXTRACTOR_SIDES.contains(side)) {
                            throw error("bad_direction", "Unknown side '%s' (down, up, north, south, west, east).", side);
                        }

                        sides.add(quote(side));
                    }

                    if (!sides.isEmpty()) {
                        call.append(".validDirections(").append(array(sides)).append(')');
                    }
                }

                return built(call.toString(), ns + "/extractor", outputId);
            });
        def(ns, "isolator", "event.recipes.xycraft_machines.isolator(xynergy, targetBlock)").in(4, 3, "target").i("xynergy", null)
            .build(ctx -> {
                ItemStack target = ctx.requireIn(0);
                String xynergy = ctx.number("xynergy");

                if (xynergy == null) {
                    throw RecipeContext.error("xynergy", "Write the Xynergy amount.");
                }

                return built("recipes.xycraft_machines.isolator(" + args(xynergy, ctx.block(target, ctx.slotName(0))) + ")",
                    ns + "/isolator", id(target));
            });
    }

    private static void adAstra() {
        String ns = "ad_astra";
        category(ns, ns, null);
        simple(ns, ns, "compressing", false).i("cookingTime", "cookingTime").i("energy", "energy").rebuild();
        def(ns, "alloying", "event.recipes.ad_astra.alloying(result, ingredients)").grid(3, 2, 2, 2).out(1)
            .i("cookingTime", "cookingTime").i("energy", "energy")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> inputs = ctx.inputs(false);

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.ad_astra.alloying(" + args(ctx.item(out), array(inputs)) + ")" + ctx.chains(), ns + "/alloying", id(out));
            });
        def(ns, "cryo_freezing", "event.recipes.ad_astra.cryo_freezing(fluid, ingredient)").in(4, 3, "input")
            .t("fluidOut", null).i("cookingTime", "cookingTime").i("energy", "energy")
            .build(ctx -> built("recipes.ad_astra.cryo_freezing(" + args(ctx.fluid("fluidOut", true), ctx.ing(ctx.requireIn(0))) + ")"
                + ctx.chains(), ns + "/cryo_freezing", ctx.amountId("fluidOut")));

        def(ns, "nasa_workbench", "event.recipes.ad_astra.nasa_workbench(result, 14 ingredients)")
            .in(1, 4, "nose").in(2, 3).in(2, 5).in(3, 3).in(3, 5).in(4, 3).in(4, 5)
            .in(5, 2).in(5, 3).in(5, 5).in(5, 6).in(6, 2).in(6, 4, "engine").in(6, 6).out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> inputs = new ArrayList<>();

                for (int i = 0; i < 14; i++) {
                    inputs.add(ctx.ing(ctx.requireIn(i)));
                }

                return built("recipes.ad_astra.nasa_workbench(" + args(ctx.item(out), array(inputs)) + ")", ns + "/nasa_workbench", id(out));
            });
    }

    private static void excessiveUtilities() {
        String ns = "excessive_utilities";
        category(ns, ns, null);
        def(ns, "crusher", "event.recipes.excessive_utilities.crusher(result, ingredient).secondaryOutput(x)").in(4, 3).out(2)
            .n("secondaryChance", null).i("ticks", "ticks").i("fePerTick", "fePerTick")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                StringBuilder call = new StringBuilder("recipes.excessive_utilities.crusher(" + args(ctx.item(out), ctx.ing(ctx.requireIn(0))) + ")");
                String chance = ctx.number("secondaryChance");

                if (!ctx.out(1).isEmpty()) {
                    call.append(".secondaryOutput(").append(ctx.item(ctx.out(1))).append(')');
                    call.append(".secondaryChance(").append(chance != null ? chance : "1").append(')');
                }

                return built(call + ctx.chains(), ns + "/crusher", id(out));
            });
        def(ns, "enchanter", "event.recipes.excessive_utilities.enchanter(result, left, right)").in(4, 2, "left").in(4, 4, "right").out(1)
            .i("fePerTick", "fePerTick").i("ticks", "ticks").i("enchantingPower", "enchantingPower")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.excessive_utilities.enchanter(" + args(ctx.item(out), ctx.sized(ctx.requireIn(0)), ctx.sized(ctx.requireIn(1)))
                    + ")" + ctx.chains(), ns + "/enchanter", id(out));
            });
        simple(ns, ns, "resonator", false).i("gpCost", "gpCost").rebuild();
    }

    private static void irregularImplements() {
        String ns = "irregular_implements";
        category(ns, ns, null);
        def(ns, "imbuing", "event.recipes.irregular_implements.imbuing(result, center, outer)")
            .in(4, 4, "center").in(2, 4).in(4, 2).in(4, 6).out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> outer = new ArrayList<>();

                for (int i = 1; i < 4; i++) {
                    if (!ctx.in(i).isEmpty()) {
                        outer.add(ctx.ing(ctx.in(i)));
                    }
                }

                if (outer.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.irregular_implements.imbuing(" + args(ctx.item(out), ctx.ing(ctx.requireIn(0)), array(outer)) + ")",
                    ns + "/imbuing", id(out));
            });
    }

    private static void createAddition() {
        String ns = "createaddition";
        category(ns, ns, null);
        simple(ns, ns, "rolling", false);
        simple(ns, ns, "charging", false).i("energy", "energy").i("maxChargeRate", "maxChargeRate").rebuild();
    }

    private static void farmingForBlockheads() {
        String ns = "farmingforblockheads";
        category(ns, ns, null);
        def(ns, "market", "event.recipes.farmingforblockheads.market(result).payment(x)").in(4, 3, "payment").out(1)
            .t("category", null).t("preset", null)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                StringBuilder call = new StringBuilder("recipes.farmingforblockheads.market(" + ctx.item(out) + ")");
                String category = ctx.idText("category", false, false);
                String preset = ctx.idText("preset", false, false);

                if (category != null) {
                    call.append(".category(").append(category).append(')');
                }

                if (preset != null) {
                    call.append(".preset(").append(preset).append(')');
                }

                if (!ctx.in(0).isEmpty()) {
                    call.append(".payment(").append(ctx.sized(ctx.in(0))).append(')');
                }

                return built(call.toString(), ns + "/market", id(out));
            });
    }

    private static void enchanted() {
        String ns = "enchanted";
        category(ns, ns, null);
        simple(ns, ns, "byproduct", false);
        def(ns, "distilling", "event.recipes.enchanted.distilling(results, ingredients)").in(4, 2).in(4, 3).in(4, 4).out(4)
            .i("duration", "duration").i("power", "power")
            .build(ctx -> {
                List<String> outputs = ctx.outputs();
                List<String> inputs = ctx.inputs(true);

                if (outputs.isEmpty()) {
                    throw noOutputs();
                }

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.enchanted.distilling(" + args(array(outputs), array(inputs)) + ")" + ctx.chains(), ns + "/distilling",
                    id(ctx.firstOutput()));
            });
        kettle("kettle");
        kettle("witch_cauldron");
        def(ns, "spinning", "event.recipes.enchanted.spinning(result, 3 ingredients)").in(4, 2).in(4, 3).in(4, 4).out(1)
            .i("power", "power").i("duration", "duration")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> inputs = List.of(ctx.sized(ctx.requireIn(0)), ctx.sized(ctx.requireIn(1)), ctx.sized(ctx.requireIn(2)));
                return built("recipes.enchanted.spinning(" + args(ctx.item(out), array(inputs)) + ")" + ctx.chains(), ns + "/spinning", id(out));
            });
    }

    private static void kettle(String type) {
        def("enchanted", type, "event.recipes.enchanted." + type + "(result, ingredients)").grid(3, 2, 2, 3).out(1)
            .i("power", "power")
            .choice("requiresBottle", "choice.requiresBottle", "requiresBottle(true)", "option.default", "option.yes")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> inputs = ctx.inputs(true);

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.enchanted." + type + "(" + args(ctx.item(out), array(inputs)) + ")" + ctx.chains()
                    + (ctx.choice("requiresBottle") == 1 ? ".requiresBottle(true)" : ""), "enchanted/" + type, id(out));
            });
    }

    private static void agritech() {
        for (String ns : new String[]{"agritechtwo", "agritechevolved"}) {
            category(ns, ns, null);
            plant(ns, "crop", "seed");
            plant(ns, "tree", "sapling");
        }

        def("agritechevolved", "durability_shapeless", "event.recipes.agritechevolved.durability_shapeless(result, ingredients, tool)")
            .in(2, 4, "tool").grid(4, 3, 2, 3).out(1).i("durability", "durability")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                ItemStack tool = ctx.requireIn(0);
                List<String> inputs = new ArrayList<>();

                for (int i = 1; i < ctx.machine.inputs().size(); i++) {
                    if (!ctx.in(i).isEmpty()) {
                        inputs.add(ctx.ing(ctx.in(i)));
                    }
                }

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.agritechevolved.durability_shapeless(" + args(ctx.item(out), array(inputs), ctx.ing(tool)) + ")"
                    + ctx.chains(), "agritechevolved/durability_shapeless", id(out));
            });
    }

    private static void plant(String ns, String type, String seedLabel) {
        def(ns, type, "event.recipes." + ns + "." + type + "(drops, " + seedLabel + ").soils([soil])")
            .in(4, 3, seedLabel).in(6, 3, "soil").out(4)
            .build(ctx -> {
                List<String> drops = ctx.outputs();

                if (drops.isEmpty()) {
                    throw noOutputs();
                }

                String call = "recipes." + ns + "." + type + "(" + args(oneOrArray(drops), ctx.ing(ctx.requireIn(0))) + ")"
                    + (ctx.in(1).isEmpty() ? "" : ".soils([" + ctx.ing(ctx.in(1)) + "])");
                return built(call, ns + "/" + type, id(ctx.firstOutput()));
            });
    }

    private static void botanyPots() {
        String ns = "botanypots";
        category(ns, ns, null);
        def(ns, "crop", "event.recipes.botanypots.crop(seed).blockState(x).soil(x).drop(x)").in(4, 3, "seed").in(6, 3, "soil").out(4)
            .t("display", null).i("growTime", "growTime")
            .build(ctx -> {
                ItemStack seed = ctx.requireIn(0);
                StringBuilder call = new StringBuilder("recipes.botanypots.crop(" + ctx.ing(seed) + ").blockState(" + display(ctx, seed) + ")");

                if (!ctx.in(1).isEmpty()) {
                    call.append(".soil(").append(ctx.ing(ctx.in(1))).append(')');
                }

                List<String> drops = ctx.outputs();

                if (drops.isEmpty()) {
                    throw noOutputs();
                }

                for (String drop : drops) {
                    call.append(".drop(").append(drop).append(')');
                }

                return built(call + ctx.chains(), ns + "/crop", id(ctx.firstOutput()));
            });
        def(ns, "soil", "event.recipes.botanypots.soil(input).blockState(x)").in(4, 3, "soil")
            .t("display", null).n("growthModifier", "growthModifier").n("yieldModifier", "yieldModifier")
            .build(ctx -> {
                ItemStack soil = ctx.requireIn(0);
                return built("recipes.botanypots.soil(" + ctx.ing(soil) + ").blockState(" + display(ctx, soil) + ")" + ctx.chains(),
                    ns + "/soil", id(soil));
            });
    }

    private static String display(RecipeContext ctx, ItemStack stack) {
        String display = ctx.text("display");

        if (display != null) {
            return quote(display);
        }

        if (stack.getItem() instanceof BlockItem) {
            return ctx.block(stack, ctx.slotName(0));
        }

        throw error("missing_field", "Fill in the %s field.", ctx.fieldName("display"));
    }

    private static void justDireThings() {
        String ns = "justdirethings";
        category(ns, ns, null);
        def(ns, "goospread", "event.recipes.justdirethings.goospread(outputBlock, inputBlock)").in(4, 3, "input").out(1)
            .i("tier", "tier").i("duration", "duration")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.justdirethings.goospread(" + args(ctx.block(out, Component.translatable("gui.kjsinfinityextras.recipe_maker.output")),
                    ctx.block(ctx.requireIn(0), ctx.slotName(0))) + ")" + ctx.chains(), ns + "/goospread", id(out));
            });
        def(ns, "ability", "event.recipes.justdirethings.ability(base, addition).template(x)")
            .in(4, 2, "template").in(4, 4, "base").in(4, 6, "addition")
            .build(ctx -> {
                ItemStack base = ctx.requireIn(1);
                String call = "recipes.justdirethings.ability(" + args(ctx.ing(base), ctx.ing(ctx.requireIn(2))) + ")"
                    + (ctx.in(0).isEmpty() ? "" : ".template(" + ctx.ing(ctx.in(0)) + ")");
                return built(call, ns + "/ability", id(base));
            });
        def(ns, "paxel", "event.recipes.justdirethings.paxel(result, template, base, addition)")
            .in(4, 2, "template").in(4, 4, "base").in(4, 6, "addition").out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.justdirethings.paxel(" + args(ctx.item(out), ctx.ing(ctx.requireIn(0)), ctx.ing(ctx.requireIn(1)),
                    ctx.ing(ctx.requireIn(2))) + ")", ns + "/paxel", id(out));
            });
    }

    private static void justDynaThings() {
        String ns = "justdynathings";
        category(ns, ns, null);
        def(ns, "reforger", "event.recipes.justdynathings.reforger(outputBlock, inputBlock, catalyst)")
            .in(4, 2, "input").in(4, 4, "catalyst").out(1).i("chance", "chance")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.justdynathings.reforger(" + args(ctx.block(out, Component.translatable("gui.kjsinfinityextras.recipe_maker.output")),
                    ctx.block(ctx.requireIn(0), ctx.slotName(0)), ctx.ing(ctx.requireIn(1))) + ")" + ctx.chains(), ns + "/reforger", id(out));
            });
        def(ns, "paradox_mixer", "event.recipes.justdynathings.paradox_mixer(fluid, fluid, catalyst)").in(4, 3, "catalyst")
            .t("fluidOut", null).t("fluidIn", null)
            .build(ctx -> built("recipes.justdynathings.paradox_mixer(" + args(ctx.fluid("fluidOut", true), ctx.fluid("fluidIn", true),
                ctx.ing(ctx.requireIn(0))) + ")", ns + "/paradox_mixer", ctx.amountId("fluidOut")));
    }

    private static void ftbStuff() {
        String ns = "ftbstuff";
        category(ns, ns, null);
        def(ns, "dripper", "event.recipes.ftbstuff.dripper(outputBlock, inputBlock, fluid)").in(4, 3, "input").out(1)
            .t("fluidIn", null).n("chance", "chance")
            .choice("consumeFluidOnFail", "choice.consumeFluidOnFail", "consumeFluidOnFail(true)", "option.default", "option.yes")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.ftbstuff.dripper(" + args(ctx.block(out, Component.translatable("gui.kjsinfinityextras.recipe_maker.output")),
                    ctx.block(ctx.requireIn(0), ctx.slotName(0)), ctx.fluid("fluidIn", true)) + ")" + ctx.chains()
                    + (ctx.choice("consumeFluidOnFail") == 1 ? ".consumeFluidOnFail(true)" : ""), ns + "/dripper", id(out));
            });

        def(ns, "hammer", "event.recipes.ftbstuff.hammer([results], ingredient)").in(4, 3, "input").out(4)
            .build(ctx -> {
                List<String> results = ctx.outputs();

                if (results.isEmpty()) {
                    throw noOutputs();
                }

                return built("recipes.ftbstuff.hammer(" + args(array(results), ctx.ing(ctx.requireIn(0))) + ")", ns + "/hammer",
                    id(ctx.firstOutput()));
            });
        chanceFields(def(ns, "crook", "event.recipes.ftbstuff.crook([{ item, chance }], ingredient)").in(4, 3, "input").out(4))
            .i("max", "max")
            .choice("replaceDrops", "choice.replaceDrops", "replaceDrops(true/false)", "option.default", "option.yes", "option.no")
            .build(ctx -> built("recipes.ftbstuff.crook(" + args(array(chanceOutputs(ctx)), ctx.ing(ctx.requireIn(0))) + ")" + ctx.chains()
                + yesNo(ctx, "replaceDrops"), ns + "/crook", id(ctx.firstOutput())));
        chanceFields(def(ns, "sluice", "event.recipes.ftbstuff.sluice([{ item, chance }], ingredient, fluid, [meshes])").in(4, 3, "input").out(4))
            .t("fluidIn", null).field("meshes", Kind.TEXT, null, "field.meshes.tooltip")
            .i("maxResults", "maxResults").n("timeModifier", "processingTimeMultiplier")
            .build(ctx -> built("recipes.ftbstuff.sluice(" + args(array(chanceOutputs(ctx)), ctx.ing(ctx.requireIn(0)), ctx.fluid("fluidIn", true),
                meshes(ctx)) + ")" + ctx.chains(), ns + "/sluice", id(ctx.firstOutput())));
        energyFields(def(ns, "supercooler", "event.recipes.ftbstuff.supercooler(result, [ingredients], fluid, energy)")
            .in(4, 2).in(4, 3).in(4, 4).out(1).t("fluidIn", null))
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> inputs = ctx.inputs(false);

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.ftbstuff.supercooler(" + args(ctx.item(out), array(inputs), ctx.fluid("fluidIn", true), energy(ctx)) + ")",
                    ns + "/supercooler", id(out));
            });
        energyFields(def(ns, "fusing_machine", "event.recipes.ftbstuff.fusing_machine(fluidResult, [ingredients], energy)")
            .in(4, 2).in(4, 3).in(4, 4).t("fluidOut", null))
            .build(ctx -> {
                List<String> inputs = ctx.inputs(false);

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.ftbstuff.fusing_machine(" + args(ctx.fluid("fluidOut", true), array(inputs), energy(ctx)) + ")",
                    ns + "/fusing_machine", ctx.amountId("fluidOut"));
            });
        def(ns, "jar", "event.recipes.ftbstuff.jar([items], [fluids]).inputItems([x]).inputFluids([x])").grid(3, 2, 2, 3).out(4)
            .t("fluidsIn", null).t("fluidsOut", null).choice("temperature", "choice.temperature", "temperature('...')", TEMPERATURE_OPTIONS)
            .i("time", "time").t("stage", "stage")
            .choice("canRepeat", "choice.canRepeat", "canRepeat(true/false)", "option.default", "option.yes", "option.no")
            .build(ctx -> {
                List<String> items = ctx.outputs();
                List<String> fluids = ctx.fluids("fluidsOut", false);
                List<String> inputItems = ctx.inputs(true);
                List<String> inputFluids = ctx.fluids("fluidsIn", false);

                if (items.isEmpty() && fluids.isEmpty()) {
                    throw noOutputs();
                }

                if (inputItems.isEmpty() && inputFluids.isEmpty()) {
                    throw noInputs();
                }

                StringBuilder call = new StringBuilder("recipes.ftbstuff.jar(" + args(array(items), array(fluids)) + ")");

                if (!inputItems.isEmpty()) {
                    call.append(".inputItems(").append(array(inputItems)).append(')');
                }

                if (!inputFluids.isEmpty()) {
                    call.append(".inputFluids(").append(array(inputFluids)).append(')');
                }

                call.append(temperature(ctx)).append(ctx.chains()).append(yesNo(ctx, "canRepeat"));
                return built(call.toString(), ns + "/jar", items.isEmpty() ? ctx.amountId("fluidsOut") : id(ctx.firstOutput()));
            });
        def(ns, "wooden_basin", "event.recipes.ftbstuff.wooden_basin(fluid, inputBlock)").in(4, 3, "input")
            .t("fluidOut", null).t("blockState", null).n("chance", "chance").n("consumeChance", "blockConsumeChance")
            .choice("dropItems", "choice.dropItems", "dropItems(true/false)", "option.default", "option.yes", "option.no")
            .build(ctx -> built("recipes.ftbstuff.wooden_basin(" + args(ctx.fluid("fluidOut", true), blockState(ctx)) + ")" + ctx.chains()
                + yesNo(ctx, "dropItems"), ns + "/wooden_basin", blockStateId(ctx)));
        def(ns, "temperature_source", "event.recipes.ftbstuff.temperature_source(blockState).temperature(x).displayItem(x)")
            .in(4, 3, "input").out(1).t("blockState", null)
            .choice("temperature", "choice.temperature", "temperature('...')", TEMPERATURE_OPTIONS).n("efficiency", "efficiency")
            .choice("hideFromJei", "choice.hideFromJei", "hideFromJei(true)", "option.default", "option.yes")
            .build(ctx -> {
                StringBuilder call = new StringBuilder("recipes.ftbstuff.temperature_source(" + blockState(ctx) + ")");
                call.append(temperature(ctx)).append(ctx.chains());

                if (!ctx.out(0).isEmpty()) {
                    call.append(".displayItem(").append(ctx.item(ctx.out(0))).append(')');
                }

                if (ctx.choice("hideFromJei") == 1) {
                    call.append(".hideFromJei(true)");
                }

                return built(call.toString(), ns + "/temperature_source", blockStateId(ctx));
            });
    }

    private static Def chanceFields(Def def) {
        for (int i = 1; i <= 4; i++) {
            def.field("chance" + i, Kind.NUMBER, null, "field.outputChance.tooltip");
        }

        return def;
    }

    private static List<String> chanceOutputs(RecipeContext ctx) {
        List<String> out = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            ItemStack stack = ctx.out(i);

            if (!stack.isEmpty()) {
                String chance = ctx.number("chance" + (i + 1));
                out.add("{ item: " + ctx.item(stack) + ", chance: " + (chance != null ? chance : "1") + " }");
            }
        }

        if (out.isEmpty()) {
            throw noOutputs();
        }

        return out;
    }

    private static Def energyFields(Def def) {
        return def.field("fePerTick", Kind.INT, null, "field.ftbEnergy.tooltip").field("ticks", Kind.INT, null, "field.ftbEnergy.tooltip");
    }

    private static String energy(RecipeContext ctx) {
        return "{ fePerTick: " + requireNumber(ctx, "fePerTick") + ", ticksToProcess: " + requireNumber(ctx, "ticks") + " }";
    }

    private static String requireNumber(RecipeContext ctx, String field) {
        String value = ctx.number(field);

        if (value == null) {
            throw error("missing_field", "Fill in the %s field.", ctx.fieldName(field));
        }

        return value;
    }

    private static String meshes(RecipeContext ctx) {
        List<String> out = new ArrayList<>();

        for (String mesh : ctx.requireText("meshes").split("[,\\s]+")) {
            if (mesh.isEmpty()) {
                continue;
            }

            if (!MESH_TYPES.contains(mesh)) {
                throw error("bad_mesh", "%s: unknown mesh \"%s\" (cloth, iron, gold, diamond, blazing).", ctx.fieldName("meshes"), mesh);
            }

            out.add(quote(mesh));
        }

        if (out.isEmpty()) {
            throw error("missing_field", "Fill in the %s field.", ctx.fieldName("meshes"));
        }

        return array(out);
    }

    private static String temperature(RecipeContext ctx) {
        String temperature = TEMPERATURES[ctx.choice("temperature")];
        return temperature == null ? "" : ".temperature(" + quote(temperature) + ")";
    }

    private static String yesNo(RecipeContext ctx, String field) {
        int choice = ctx.choice(field);
        return choice == 0 ? "" : "." + field + "(" + (choice == 1) + ")";
    }

    private static String blockState(RecipeContext ctx) {
        String text = ctx.text("blockState");
        return text != null ? quote(text) : ctx.block(ctx.requireIn(0), ctx.slotName(0));
    }

    private static ResourceLocation blockStateId(RecipeContext ctx) {
        String text = ctx.text("blockState");

        if (text == null) {
            return id(ctx.requireIn(0));
        }

        String block = text.startsWith("#") ? text.substring(1) : text;
        int end = block.indexOf('[');
        ResourceLocation id = ResourceLocation.tryParse(end >= 0 ? block.substring(0, end) : block);

        if (id == null) {
            throw error("bad_id", "%s: \"%s\" is not a valid id.", ctx.fieldName("blockState"), text);
        }

        return id;
    }

    private static void masterfulBotany() {
        String ns = "masterfulbotany";
        category(ns, ns, null);
        def(ns, "infuser", "event.recipes.masterfulbotany.infuser(result, ingredients).mana(n)").grid(3, 2, 2, 3).out(1)
            .i("mana", "mana")
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                List<String> inputs = ctx.inputs(false);

                if (inputs.isEmpty()) {
                    throw noInputs();
                }

                return built("recipes.masterfulbotany.infuser(" + args(ctx.item(out), array(inputs)) + ")" + ctx.chains(), ns + "/infuser", id(out));
            });
    }

    private static void apotheosis() {
        String ns = "apotheosis";
        category(ns, ns, null);
        def(ns, "salvaging", "event.recipes.apotheosis.salvaging(outputs, input)").in(4, 3, "input").out(4)
            .build(ctx -> {
                List<String> outputs = new ArrayList<>();

                for (int i = 0; i < 4; i++) {
                    ItemStack stack = ctx.out(i);

                    if (!stack.isEmpty()) {
                        outputs.add(quote((stack.getCount() > 1 ? stack.getCount() + "x " : "") + id(stack)));
                    }
                }

                if (outputs.isEmpty()) {
                    throw noOutputs();
                }

                return built("recipes.apotheosis.salvaging(" + args(array(outputs), ctx.ing(ctx.requireIn(0))) + ")", ns + "/salvaging",
                    id(ctx.firstOutput()));
            });
        def(ns, "sized_upgrade_recipe", "event.recipes.apotheosis.sized_upgrade_recipe(result, template, base, addition)")
            .in(4, 2, "template").in(4, 4, "base").in(4, 6, "addition").out(1)
            .build(ctx -> {
                ItemStack out = ctx.requireOut(0);
                return built("recipes.apotheosis.sized_upgrade_recipe(" + args(ctx.item(out), ctx.ing(ctx.requireIn(0)), ctx.ing(ctx.requireIn(1)),
                    ctx.sized(ctx.requireIn(2))) + ")", ns + "/sized_upgrade_recipe", id(out));
            });
    }

    private static RecipeContext.RecipeError noInputs() {
        return error("no_inputs", "Add at least one ingredient.");
    }

    private static RecipeContext.RecipeError noOutputs() {
        return error("no_outputs", "Add at least one output.");
    }

    private static Def simple(String category, String ns, String type, boolean sized) {
        Def def = def(category, type, "event.recipes." + ns + "." + type + "(result, ingredient)").in(4, 3).out(1);
        def.build(ctx -> {
            ItemStack out = ctx.requireOut(0);
            ItemStack in = ctx.requireIn(0);
            return built("recipes." + ns + "." + type + "(" + args(ctx.item(out), sized ? ctx.sized(in) : ctx.ing(in)) + ")" + ctx.chains(),
                ns + "/" + type, id(out));
        });
        return def;
    }

    private static Def def(String category, String name, String signature) {
        return new Def(category, name, signature);
    }

    private static String containedFluid(ItemStack stack) {
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        return fluid.isEmpty() ? null : quote(BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString());
    }

    private static final class Def {
        private final String id;
        private final String category;
        private final String signature;
        private final List<InputSlot> inputs = new ArrayList<>();
        private final List<Field> fields = new ArrayList<>();
        private String labelKey;
        private int square;
        private boolean core;
        private boolean catalyst;
        private int outputs;
        private Function<RecipeContext, Built> builder;

        Def(String category, String name, String signature) {
            this.id = category + "." + name;
            this.category = category;
            this.signature = signature;
            this.labelKey = "machine." + id;
        }

        Def label(String key) {
            labelKey = key;
            return this;
        }

        Def square(int size) {
            square = size;
            return this;
        }

        Def core() {
            core = true;
            return this;
        }

        Def catalyst() {
            catalyst = true;
            return this;
        }

        Def in(int row, int col) {
            return in(row, col, null);
        }

        Def in(int row, int col, String label) {
            inputs.add(new InputSlot(row * 9 + col, label));
            return this;
        }

        Def grid(int row, int col, int rows, int cols) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    in(row + r, col + c);
                }
            }

            return this;
        }

        Def out(int count) {
            outputs = Math.min(count, RecipeMachine.MAX_OUTPUTS);
            return this;
        }

        Def i(String name, String method) {
            return field(name, Kind.INT, method, null);
        }

        Def n(String name, String method) {
            return field(name, Kind.NUMBER, method, null);
        }

        Def t(String name, String method) {
            return field(name, Kind.TEXT, method, null);
        }

        Def field(String name, Kind kind, String method, String tooltipKey) {
            fields.add(new Field(name, kind, method, List.of(), null, tooltipKey));
            return this;
        }

        Def choice(String name, String choiceKey, String method, String... options) {
            fields.add(new Field(name, Kind.CHOICE, method, List.of(options), choiceKey, null));
            return this;
        }

        Def shape() {
            return choice("shape", null, null, "shaped", "shapeless");
        }

        Def build(Function<RecipeContext, Built> builder) {
            this.builder = builder;
            return rebuild();
        }

        Def rebuild() {
            if (fields.size() > RecipeMachine.MAX_FIELDS) {
                throw new IllegalStateException("Too many fields in " + id);
            }

            BY_ID.put(id, new RecipeMachine(id, category, labelKey, signature, square, core, catalyst, List.copyOf(inputs), outputs,
                List.copyOf(fields), builder));
            return this;
        }
    }
}
