// kubejs/client_scripts/jei.js
//
// KubeJS Infinity Extras - JEI (jei)
//
// Everything here is CLIENT side: put it in kubejs/client_scripts/. JEI only exists on the client, so the JEIEvents
// group and the JEIHelpers binding are not available in server or startup scripts.
//
// JEIEvents run every time JEI loads: when you join a world, after /reload (JEI reloads with the new recipes) and with
// /kube_jei reload. Order of one load:
//   denyCategories, denyRecipes, configure, registerItemSubtypes, registerFluidSubtypes, registerIngredients,
//   registerExtraIngredients, registerIngredientAliases, registerModInfo, registerAdvancedSearch, registerCategories,
//   registerVanillaCategoryExtensions, registerCatalysts, registerAdvanced, registerRecipes, registerTransferHandlers,
//   registerGuiHandlers, registerRuntime, runtimeAvailable  (and runtimeUnavailable when JEI stops)
//
// Every event has e.jeiHelpers / e.guiHelper / e.ingredientManager (null before registerCategories) and the
// registration events also have e.registration: the exact object JEI hands to an IModPlugin, for anything the
// shortcuts below do not cover.
//
// KubeJS' own RecipeViewerEvents (addEntries, removeEntries, addInformation, groupEntries, registerSubtypes,
// removeCategories, removeRecipes) still work: use them for item entries and information pages. The deny events below
// are the "early" version of removeCategories / removeRecipes.
//
// Value formats:
//   category id : 'minecraft:smelting', 'create:crushing', 'kubejs:grinding'. An id without namespace ('grinding')
//                 means the script category kubejs:grinding if it exists, else minecraft:grinding.
//                 /kube_jei categories lists every id (click to copy).
//   item        : 'minecraft:furnace', Item.of('minecraft:diamond', 2)
//   ingredient  : 'minecraft:cobblestone', '#c:ingots/iron'
//   fluid       : Fluid.of('minecraft:water', 1000)
//   text        : Text.of('Hello').gold(), Text.translate('my.key')
//
// Command (client side, no permission needed):
//   /kube_jei reload       reloads client scripts, then restarts JEI (every JEIEvents listener runs again)
//   /kube_jei reload all   also runs the server /reload (server scripts, recipes, tags) when you are allowed to;
//                          JEI then restarts by itself once the new recipes arrive
//   /kube_jei categories   lists every JEI category id
//
// After editing this file use /kube_jei reload (plain /kubejs reload client_scripts does not restart JEI).

// =====================================================================================================
// Deny: remove categories and recipes BEFORE JEI processes them
// =====================================================================================================
// How it works: KubeJS Infinity Extras wraps every JEI plugin. While a plugin registers, denied categories are dropped from
// addRecipeCategories (JEI never knows them: no recipe maps, catalysts, transfer handlers or click areas), and denied
// recipes are filtered out of addRecipes before JEI builds their layouts and ingredient lookups. Catalysts,
// transfer handlers, click areas, decorators and recipe manager plugins of denied categories are skipped too.
// This is cheaper than hiding after loading (RecipeViewerEvents.removeCategories / removeRecipes). If a future JEI
// version breaks the wrapping, the same rules fall back to hiding once JEI has loaded (logged in latest.log);
// JEIHelpers.isEarlyDeny() tells which mode is active.
JEIEvents.denyCategories(e => {
    // by id
    e.deny('minecraft:smoking', 'minecraft:blasting')
    // every category of a mod (by category id namespace)
    // e.denyNamespace('create')
    // by callback: (id) => boolean
    e.denyIf(id => id.endsWith('_fuel') && id != 'minecraft:fuel')
})

JEIEvents.denyRecipes(e => {
    // every recipe of a category (the category stays registered, JEI hides it while empty)
    e.deny('minecraft:campfire_cooking')

    // recipes of one category matching a callback: (id, recipe) => boolean. id is '' when the recipe has none.
    e.deny('minecraft:smelting', (id, recipe) => id.includes('from_smelting_deepslate'))

    // recipe ids, in every category
    e.denyId('minecraft:iron_ingot_from_nuggets', 'minecraft:gold_ingot_from_nuggets')

    // every recipe whose id has this namespace
    // e.denyNamespace('somemod')

    // any category: (category, id, recipe) => boolean
    e.denyIf((category, id, recipe) => category == 'minecraft:stonecutting' && id.includes('cut_copper'))
})

// =====================================================================================================
// Configure / ingredients
// =====================================================================================================
JEIEvents.configure(e => {
    // e.registration is IJeiFeatures
    // e.disableInventoryEffectRendererGuiHandler()
})

JEIEvents.registerItemSubtypes(e => {
    // e.registration is ISubtypeRegistration. For components-based subtypes prefer
    // RecipeViewerEvents.registerSubtypes('item', ...) from KubeJS.
})

JEIEvents.registerFluidSubtypes(e => {
    // e.registration is ISubtypeRegistration, e.fluidHelper is JEI's IPlatformFluidHelper
})

JEIEvents.registerIngredients(e => {
    // e.registration is IModIngredientRegistration (new ingredient types, rarely needed from scripts)
})

JEIEvents.registerExtraIngredients(e => {
    // extra stacks in the ingredient list
    e.addItems(Item.of('minecraft:diamond_sword[damage=500]'))
    e.addFluids(Fluid.of('minecraft:lava', 1000))
})

JEIEvents.registerIngredientAliases(e => {
    // e.registration is IIngredientAliasRegistration (extra search terms)
})

JEIEvents.registerModInfo(e => {
    // e.registration is IModInfoRegistration (aliases for @mod search)
})

JEIEvents.registerAdvancedSearch(e => {
    // e.registration is IAdvancedSearchRegistration
})

// =====================================================================================================
// Custom categories
// =====================================================================================================
JEIEvents.registerCategories(e => {
    // ---------------------------------------------------------------- a fully scripted category
    // Title: without .title()/.lang() the key jei.category.kubejs.grinding is used, falling back to "Grinding" (title
    // case of the id), so no lang file is needed. .lang('my.key') uses your own key; .title(Text.of(...)) a fixed text.
    e.create('kubejs:grinding')
        .icon('minecraft:grindstone')                // or .iconDrawable(JEIHelpers.entity(...)); none = first catalyst
        .size(120, 44)                               // default: background size, else bounds of slots/drawables
        .inputSlot(10, 14)                           // filled by recipe inputs in order
        .inputSlot(28, 14)
        .outputSlot(94, 14)                          // filled by recipe outputs in order
        .animatedArrow(56, 14, 100)                  // JEI's arrow, fills every 100 ticks
        .text(Text.of('Grind!'), 4, 34, 0x606060)
        .tooltipArea(56, 14, 24, 17, Text.of('Takes 5 seconds'))
        .catalyst('minecraft:grindstone')
        .draw(ctx => {
            // every frame, per recipe. ctx.recipe, ctx.graphics, ctx.mouseX/Y, ctx.width/height, ctx.slots
            let time = ctx.recipe.get('time')
            if (time) ctx.rightText(Text.of(`${time / 20}s`), 118, 34, 0x404040)
            if (ctx.isHovered(56, 14, 24, 17)) ctx.fill(56, 14, 24, 17, 0x30FFFFFF)
        })
        .tooltip(ctx => {
            // mouse over the recipe (outside slots)
            if (ctx.isHovered(0, 30, 50, 14)) ctx.add(Text.of('Hand-cranked').gray())
        })
        // recipes can be added right here...
        .recipe(r => r.id('kubejs:grinding/gravel').input('minecraft:cobblestone').output('minecraft:gravel').data('time', 100))

    // ---------------------------------------------------------------- category with fluids, a texture and an entity
    e.create('kubejs:melting')
        .lang('jei.kubejs.melting')                  // translate it in kubejs/assets/kubejs/lang/en_us.json
        .iconDrawable(JEIHelpers.fluid(Fluid.of('minecraft:lava', 1000)))
        .size(140, 60)
        .inputSlot(6, 22)
        .fluidOutputSlot(110, 4, 16, 52, 4000)       // x, y, width, height, capacity in mB
        .drawable(JEIHelpers.animatedTicks(JEIHelpers.texture('minecraft:textures/gui/sprites/container/furnace/burn_progress.png', 0, 0, 24, 16).textureSize(24, 16), 80, 'left'), 30, 22)
        .drawable(JEIHelpers.animated(
            JEIHelpers.texture('minecraft:textures/gui/sprites/container/furnace/lit_progress.png', 0, 0, 14, 14).textureSize(14, 14),
            JEIHelpers.timer(200, 14, true), 'top'), 7, 42)
        .drawable(JEIHelpers.entity('minecraft:blaze', 18).spin(45), 60, 6)
        .catalyst('minecraft:cauldron')
        .noBorder()

    // ---------------------------------------------------------------- category fed by a real recipe type
    // Every recipe of the vanilla recipe type is shown. Default mapping: recipe ingredients -> input slots, result ->
    // first output slot. .recipeMapper((recipe, out) => ...) builds the shown recipe yourself (recipe is the RecipeHolder).
    e.create('kubejs:stonecutter_view')
        .title(Text.of('Stonecutter (compact)'))
        .icon('minecraft:stonecutter')
        .background(JEIHelpers.compound()
            .add(JEIHelpers.slot(), 0, 0)
            .add(JEIHelpers.arrow(), 24, 0)
            .add(JEIHelpers.outputSlot(), 54, -4)
            .size(84, 22))
        .noSlotBackgrounds()                         // the background already draws the slots
        .inputSlot(1, 1)
        .outputSlot(59, 1)
        .recipeType('minecraft:stonecutting')
        .recipeMapper((recipe, out) => {
            out.input(recipe.value().getIngredients().get(0))
            out.output(recipe.value().getResultItem(Client.level.registryAccess()))
        })

    // ---------------------------------------------------------------- full control of the layout
    e.create('kubejs:ritual')
        .icon('minecraft:enchanting_table')
        .size(100, 60)
        .layout(ctx => {
            // ctx.builder is JEI's IRecipeLayoutBuilder; shortcuts: ctx.input / ctx.output / ctx.fluid / ctx.catalyst
            let inputs = ctx.recipe.inputs
            for (let i = 0; i < inputs.size(); i++) ctx.input(4 + i * 18, 4, inputs.get(i))
            let outputs = ctx.recipe.outputs
            for (let i = 0; i < outputs.size(); i++) ctx.output(80, 22 + i * 18, outputs.get(i))
            ctx.catalyst(40, 40, 'minecraft:enchanting_table')
        })

    // raw IRecipeCategory objects can be added with e.add(category); e.registration is IRecipeCategoryRegistration
})

JEIEvents.registerVanillaCategoryExtensions(e => {
    // e.registration.craftingCategory / smithingCategory / brewingCategory (IExtendable... categories)
})

JEIEvents.registerCatalysts(e => {
    // item catalysts of one or more categories
    e.add('minecraft:furnace', 'kubejs:melting')
    e.add('minecraft:blast_furnace', 'grinding')     // 'grinding' = kubejs:grinding (script category)
    e.addFluid(Fluid.of('minecraft:lava', 1000), 'kubejs:melting')
})

JEIEvents.registerRecipes(e => {
    // recipes of script categories, chained
    e.add('kubejs:grinding').input('minecraft:gravel').output('minecraft:sand').data('time', 60)
    e.add('kubejs:grinding').input('#c:ores/iron').input('minecraft:flint').output(Item.of('minecraft:raw_iron', 2))
        .tooltip(Text.of('Ore doubling').green())

    e.add('kubejs:melting').id('kubejs:melting/stone').input('#c:cobblestones').fluidOutput(Fluid.of('minecraft:lava', 250))

    e.add('kubejs:ritual').inputs('minecraft:diamond', 'minecraft:emerald', 'minecraft:gold_ingot').output('minecraft:nether_star')

    // raw objects of the class a category expects (advanced): e.addRaw('some:category', [obj1, obj2])
    // e.registration is IRecipeRegistration (e.registration.vanillaRecipeFactory, ...)
})

JEIEvents.registerTransferHandlers(e => {
    // menu class, menu type ('' if none), category, recipe slot start, recipe slot count, inventory start, inventory count
    e.add('net.minecraft.world.inventory.FurnaceMenu', 'minecraft:furnace', 'kubejs:melting', 0, 1, 3, 36)
})

JEIEvents.registerGuiHandlers(e => {
    // clicking that area of the screen opens the categories
    e.clickArea('net.minecraft.client.gui.screens.inventory.FurnaceScreen', 78, 32, 28, 23, 'kubejs:melting', 'minecraft:smelting')
})

JEIEvents.registerAdvanced(e => {
    // e.registration is IAdvancedRegistration: recipe manager plugins, category decorators, recipe buttons
})

JEIEvents.registerRuntime(e => {
    // e.registration is IRuntimeRegistration (replace JEI's overlays; rarely needed)
})

// =====================================================================================================
// Runtime
// =====================================================================================================
JEIEvents.runtimeAvailable(e => {
    // e.runtime is IJeiRuntime; e.recipeManager, e.ingredientManager, e.jeiHelpers
    console.info(`JEI loaded with ${e.categoryIds.length} categories (early deny: ${e.earlyDeny})`)

    // runtime changes happen after loading (prefer the deny events to remove content)
    // e.hideCategory('minecraft:brewing')
    // e.showCategories('kubejs:grinding')
    // e.showRecipes('minecraft:gravel', true)
    // e.setFilterText('@kubejs')
})

JEIEvents.runtimeUnavailable(e => {
    // JEI stopped (left the world, or restarting)
})

// =====================================================================================================
// JEIHelpers binding (any client script, any time)
// =====================================================================================================
//   JEIHelpers.texture(path, u, v, w, h)          region of a texture (.textureSize(w, h), default 256x256)
//   JEIHelpers.item(item)                         item icon (.scale(f), .noDecorations())
//   JEIHelpers.fluid(fluid)                       fluid icon (16x16)
//   JEIHelpers.text(text)                         text (.color(rgb), .shadow())
//   JEIHelpers.entity(type, scale)                entity (.size(w, h), .rotation(deg), .pitch(deg), .spin(deg/s), .offset(x, y))
//   JEIHelpers.compound()                         .add(drawable, x, y) parts, .size(w, h)
//   JEIHelpers.stack(a, b, ...)                   overlays at 0, 0
//   JEIHelpers.blank(w, h)                        empty space
//   JEIHelpers.timer(ticks, max, countDown)       looping tick timer (.value, .maxValue, .progress)
//   JEIHelpers.animated(static, timer, dir)       reveals a texture following a timer (dir: left, right, top, bottom)
//   JEIHelpers.animatedTicks(static, ticks, dir)  same with a new timer
//   JEIHelpers.arrow() / arrowFilled() / animatedArrow(ticks) / flame() / animatedFlame(ticks) / plus()
//   JEIHelpers.slot() / outputSlot()              JEI's own drawables
//   JEIHelpers.runtime() / jeiHelpers() / guiHelper() / recipeType(id) / categoryIds() / isEarlyDeny()
//   JEIHelpers.itemType() / fluidType()           JEI ingredient types (for raw registration calls)
