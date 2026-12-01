// KubeJS Infinity Extras - The Twilight Forest (twilightforest)
//
// Value formats used below:
//   item input   : 'minecraft:arrow', '#c:gems/emerald'
//   item output  : 'twilightforest:beef_jerky', '2x minecraft:leather', Item.of('minecraft:leather', 2)
//   block / mob  : 'minecraft:stone', '#minecraft:logs', 'minecraft:pig', '#minecraft:skeletons'
//
// Nothing goes in startup_scripts: recipes, the portal activator and the data maps all live in server scripts and
// reload with /reload.

// =====================================================================================================
// kubejs/server_scripts/twilightforest_recipes.js
// =====================================================================================================
ServerEvents.recipes(event => {

    // ----------------------------------------------------------------------------- portal activator
    // By default the Twilight Forest portal is lit by throwing a diamond (tag #c:gems/diamond) into a 2x2 (or larger)
    // water pool surrounded by flowers / plants. portal_activator(item) REPLACES the activator with the given item or
    // tag (the item tag twilightforest:portal/activator is rebound after the data load). Several calls add up.
    // Options: .keepDefault() keeps the current activators (diamonds) and adds this one.
    event.recipes.twilightforest.portal_activator('minecraft:emerald')
    event.recipes.twilightforest.portal_activator('#c:gems/amethyst').keepDefault()

    // ------------------------------------------------------------------------------ uncrafting table
    // uncrafting(pattern, key, input): what the Uncrafting Table gives back (pattern + key, the result) for `input`;
    // the item does not need a crafting recipe. Shown in TF's "Uncrafting" JEI category.
    // Options: .inputCount(n) items needed (default 1, alias .count), .cost(n) XP levels (default -1 = computed by the
    //          table, alias .xp)
    event.recipes.twilightforest.uncrafting([
        'AAA',
        'A A',
        'AAA'
    ], {
        A: 'minecraft:arrow'
    }, 'minecraft:tipped_arrow')
        .inputCount(8)
        .cost(4)
    event.recipes.twilightforest.uncrafting(['GGG', 'GAG', 'GGG'], {
        G: 'minecraft:gold_block',
        A: 'minecraft:apple'
    }, 'minecraft:enchanted_golden_apple')
        .cost(10)
    event.recipes.twilightforest.uncrafting(['T'], { T: 'twilightforest:torchberries' }, 'twilightforest:charm_of_life_1')

    // Uncrafting is also controlled with item tags (ServerEvents.tags): twilightforest:banned_uncraftables,
    // twilightforest:banned_uncrafting_ingredients and twilightforest:uncrafting_ignores_cost.

    // ----------------------------------------------------------------------------------- drying rack
    // drying(result, input[, dryingTime]): dryingTime in ticks (default 6000 = 5 minutes), aliases .filterTime / .time
    event.recipes.twilightforest.drying('minecraft:leather', 'minecraft:rotten_flesh')
    event.recipes.twilightforest.drying('2x minecraft:dried_kelp', 'minecraft:kelp', 1200)
    event.recipes.twilightforest.drying('twilightforest:arctic_fur', '#minecraft:wool').dryingTime(2400)

    // ----------------------------------------------------------------------- smithing without a template
    // no_template_smithing(base, addition): the result is the base item with extra data components (this is how
    // Emperor's Cloth is applied). The base must not already have those components.
    // Options: .component(type, value?) adds one data component (repeatable; no value = an empty component)
    event.recipes.twilightforest.no_template_smithing('#minecraft:swords', 'minecraft:nether_star')
        .component('minecraft:enchantment_glint_override', true)
        .component('minecraft:rarity', 'epic')
    event.recipes.twilightforest.no_template_smithing('#c:armors', 'twilightforest:emperors_cloth')
        .component('twilightforest:emperors_cloth')

    // ------------------------------------------------------------------------------- crafting table
    // Scepter repair: scepter_repair(scepter, repair_ingredients, durability)
    //   One repair ingredient: put any number of them next to the scepter, each repairs `durability`.
    //   Several ingredients: all of them are needed once (shapeless) and repair `durability` in total.
    // Options: .addRepairIngredient(item) adds one more ingredient, .category('misc' | 'building' | 'redstone' |
    //          'equipment') or .equipmentCategory() / .buildingCategory() / .redstoneCategory()
    event.recipes.twilightforest.scepter_repair('twilightforest:lifedrain_scepter', 'minecraft:fermented_spider_eye', 20)
    event.recipes.twilightforest.scepter_repair('twilightforest:twilight_scepter', ['twilightforest:torchberries', 'minecraft:ender_pearl'], 50)
        .addRepairIngredient('#c:gems/diamond')
        .equipmentCategory()

    // Traveller's gear modifiers. The pattern / ingredients must contain the Traveller's item (boots, vest, goggles...)
    // that gets the modifier. modifier ids: twilightforest:auto_repair, double_jump, high_jump, step_up, water_walk,
    // swift_swim, stealth, haste, zoom, ... (data pack registry twilightforest:travellers_modifiers)

    // travellers_gear_modifier_shaped_recipe(modifier, pattern, key)
    // Options: .rotated() / .isRotated(true) marks a rotated copy of another recipe for the same modifier
    event.recipes.twilightforest.travellers_gear_modifier_shaped_recipe('twilightforest:auto_repair', [
        ' E ',
        'ITI',
        ' E '
    ], {
        E: 'minecraft:experience_bottle',
        I: 'twilightforest:ironwood_ingot',
        T: 'twilightforest:travellers_boots'
    })
    event.recipes.twilightforest.travellers_gear_modifier_shaped_recipe('twilightforest:auto_repair', ['IEI', ' T ', 'IEI'], {
        E: 'minecraft:experience_bottle',
        I: 'twilightforest:ironwood_ingot',
        T: 'twilightforest:travellers_boots'
    }).rotated()

    // travellers_gear_modifier_shapeless_recipe(modifier, ingredients)
    // Options: .addIngredient(item) adds one more ingredient
    event.recipes.twilightforest.travellers_gear_modifier_shapeless_recipe('twilightforest:swift_swim', [
        'twilightforest:travellers_vest',
        'minecraft:prismarine_crystals',
        'minecraft:nautilus_shell'
    ]).addIngredient('twilightforest:naga_scale')

    // Special (hard-coded) crafting recipes, no arguments: casket_repair_recipe, emperors_cloth_recipe,
    // essence_repair_recipe, magic_map_cloning_recipe, maze_map_cloning_recipe, moonworm_queen_repair_recipe,
    // travellers_vest_gloves_merge_recipe. Useful to bring one back after removing it.
    // Options: .category(...) / .equipmentCategory() ...
    event.remove({ type: 'twilightforest:magic_map_cloning_recipe' })
    event.recipes.twilightforest.magic_map_cloning_recipe().id('kubejs:magic_map_cloning')

    // Removing the mod's recipes works as usual
    event.remove({ type: 'twilightforest:drying', output: 'twilightforest:monster_jerky' })
    event.remove('twilightforest:uncrafting/written_book')
})

// =====================================================================================================
// kubejs/server_scripts/twilightforest_data.js
// =====================================================================================================
// The mod's data maps (what its Crumble Horn / Transformation Powder / Ominous Fire JEI categories show).
// Entries are merged into the mod's defaults; add() overrides an entry, remove() deletes one (defaults too).
// Ids or tags ('#...') on the left.

// Crumble Horn: add(block, result, chance) - chance 0..1 (default 0.2); result 'minecraft:air' breaks the block
TwilightForestEvents.crumbleHorn(event => {
    event.add('minecraft:stone_bricks', 'minecraft:cracked_stone_bricks', 0.3)
    event.add('#minecraft:planks', 'minecraft:air', 0.05)
    event.add('minecraft:sandstone', 'minecraft:sand')
    event.remove('minecraft:cobblestone')
})

// Transformation Powder: add(mob, result); addReversible(a, b) adds both directions
TwilightForestEvents.transformationPowder(event => {
    event.add('minecraft:sheep', 'twilightforest:bighorn_sheep')
    event.addReversible('minecraft:rabbit', 'twilightforest:dwarf_rabbit')
    event.remove('minecraft:bat')
})

// Ominous Fire (Exanimate Essence on a mob): add(mob, result)
TwilightForestEvents.ominousFire(event => {
    event.add('minecraft:zombie', 'minecraft:husk')
    event.remove('minecraft:villager')
})

// Ore Map colors: add(block, color) - color is a map color id (1-63) or a block whose map color is used
TwilightForestEvents.oreMapColor(event => {
    event.add('#c:ores/tin', 'minecraft:light_gray_wool')
    event.add('#c:ores/silver', 22)
    event.remove('#minecraft:coal_ores')
})

// Magic Map colors: add(biome, color[, brightness]) - brightness 0-3 (default 1)
TwilightForestEvents.magicMapColor(event => {
    event.add('twilightforest:enchanted_forest', 'minecraft:purple_wool', 2)
    event.add('twilightforest:clearing', 'minecraft:lime_wool')
})

// =====================================================================================================
// kubejs/server_scripts/twilightforest_tags.js (alternative portal activator, plain KubeJS)
// =====================================================================================================
// The activator is the item tag twilightforest:portal/activator, so it can also be edited with tags instead of
// portal_activator(...). Use one way or the other: portal_activator() recipes win, since they are applied last.
// ServerEvents.tags('item', event => {
//     event.removeAll('twilightforest:portal/activator')
//     event.add('twilightforest:portal/activator', 'minecraft:emerald')
// })

// =====================================================================================================
// kubejs/client_scripts/twilightforest_jei.js (optional)
// =====================================================================================================
// Twilight Forest has no JEI page for the portal. This adds an information page to whatever the activator is
// (read from the tag, so it follows portal_activator() / tag changes).
RecipeViewerEvents.addInformation('item', event => {
    event.add('#twilightforest:portal/activator', [
        'Throw this item into a 2x2 (or larger) pool of water surrounded by flowers or other small plants to open a portal to the Twilight Forest.'
    ])
})
