// KubeJS Infinity Extras - Excessive Utilities (excessive_utilities)
//
// Value formats used below:
//   item input   : 'minecraft:cobblestone', '#c:gems/lapis'
//   sized input  : '9x #c:gems/lapis' (enchanter left / right)
//   item output  : 'minecraft:gravel', '2x minecraft:sand', Item.of('minecraft:sand', 2)
//   fluid input  : '250x #c:lava', '100x minecraft:water', Fluid.of('minecraft:lava', 250)   (mB)
//   fluid output : '1000x minecraft:water', Fluid.of('minecraft:lava', 100)                (mB)
//   block        : 'minecraft:water', '#minecraft:logs' (world interaction conditions)

// =====================================================================================================
// startup_scripts/excessiveutilities.js
// =====================================================================================================
// The mod's data maps. Entries are merged into the mod's defaults; add() overrides, remove() deletes (defaults too).
// Ids or tags ('#...') on the left.

// Reversing Hoe: block -> block state it turns into
ExcessiveUtilitiesEvents.registry('reversing_hoe_conversion', event => {
    event.add('minecraft:mossy_cobblestone', 'minecraft:cobblestone')
    event.add('#minecraft:leaves', 'minecraft:oak_sapling[stage=0]')
    event.remove('minecraft:farmland')
})

// Items thrown into lava in the Nether -> item they turn into
ExcessiveUtilitiesEvents.registry('nether_lava_dunk_conversion', event => {
    event.add('minecraft:blaze_powder', '2x minecraft:blaze_rod')
    event.add('#c:ingots/copper', 'minecraft:netherite_scrap')
    event.remove('#c:nuggets/gold')
})

// Mobs spawned by the inversion ritual, with their weights
ExcessiveUtilitiesEvents.registry('inversion_ritual_enemy_weight', event => {
    event.add('minecraft:creeper', 8)
    event.add('minecraft:witch', 2.5)
    event.remove('minecraft:phantom')
})

// =====================================================================================================
// server_scripts/excessiveutilities.js
// =====================================================================================================
ServerEvents.recipes(event => {

    // ------------------------------------------------------------------------------------- machines

    // Crusher: crusher(primary_output, ingredient[, secondary_output, secondary_chance])
    // Options: .secondaryOutput(item), .secondaryChance(0..1) (default 0, so set it with a secondary output),
    //          .ticks(n) (default 200, alias .time), .fePerTick(n) (default 20, alias .energy)
    event.recipes.excessive_utilities.crusher('minecraft:gravel', 'minecraft:cobblestone')
    event.recipes.excessive_utilities.crusher('2x minecraft:sand', '#c:gravels', 'minecraft:flint', 0.25)
    event.recipes.excessive_utilities.crusher('4x minecraft:bone_meal', '#c:bones')
        .secondaryOutput('minecraft:bone_meal')
        .secondaryChance(0.5)
        .ticks(100)
        .fePerTick(40)

    // Enchanter: enchanter(output, left, right[, fePerTick, ticks])
    // Options: .fePerTick(n) (default 40), .ticks(n) (default 600), .enchantingPower(n) (bookshelf power needed, default 15)
    event.recipes.excessive_utilities.enchanter('excessive_utilities:block_of_enchanted_metal', '#c:storage_blocks/gold', '9x #c:gems/lapis')
    event.recipes.excessive_utilities.enchanter('2x minecraft:experience_bottle', '2x minecraft:glass_bottle', 'minecraft:emerald', 20, 200)
    event.recipes.excessive_utilities.enchanter('minecraft:enchanted_golden_apple', '8x minecraft:gold_block', 'minecraft:apple')
        .fePerTick(160)
        .ticks(1600)
        .enchantingPower(30)

    // Resonator: resonator(output, ingredient, gpCost) - gpCost is the grid power used (default 1)
    event.recipes.excessive_utilities.resonator('excessive_utilities:heating_coil', 'minecraft:copper_block', 16)
    event.recipes.excessive_utilities.resonator('minecraft:amethyst_shard', 'minecraft:quartz').gpCost(8)

    // World Interaction Upgrade: world_interaction_item(output[, on, adjacent]) / world_interaction_fluid(output[, on, adjacent])
    // Options (all optional): .on(block) block the machine sits on, .adjacent([blocks]) blocks around it (repeat an id
    // to require it several times), .behind(block) block behind it. Blocks may be tags: '#minecraft:logs'
    event.recipes.excessive_utilities.world_interaction_item('minecraft:cobblestone', 'minecraft:stone', ['minecraft:water', 'minecraft:lava'])
    event.recipes.excessive_utilities.world_interaction_item('minecraft:obsidian')
        .on('minecraft:crying_obsidian')
        .adjacent(['minecraft:lava', 'minecraft:lava'])
        .behind('#minecraft:logs')
    event.recipes.excessive_utilities.world_interaction_fluid('100x minecraft:lava', 'minecraft:magma_block', ['minecraft:lava'])
    event.recipes.excessive_utilities.world_interaction_fluid(Fluid.of('minecraft:water', 250)).behind('minecraft:ice')

    // ------------------------------------------------------------------------------- generator fuels
    // Energy and burn time are chained: .fePerTick(n) (alias .energy, default 40) and .duration(ticks)
    // (aliases .ticks / .time, default 400).

    // single_item_fuel(generator_type, ingredient)
    // generator_type: ender, explosive, pink, nether_star, frosty, halitosis, death
    event.recipes.excessive_utilities.single_item_fuel('death', 'minecraft:rotten_flesh')
        .fePerTick(40)
        .duration(200)
    event.recipes.excessive_utilities.single_item_fuel('frosty', 'minecraft:packed_ice')
        .fePerTick(40)
        .duration(400)
    event.recipes.excessive_utilities.single_item_fuel('pink', '#c:dyes/pink')
        .fePerTick(60)
        .duration(150)

    // item_and_fluid_fuel(generator_type, item_ingredient, fluid_ingredient)
    // generator_type: slimy, heated_redstone
    event.recipes.excessive_utilities.item_and_fluid_fuel('slimy', 'minecraft:slime_block', '1000x #c:milk')
        .fePerTick(40)
        .duration(900)
    event.recipes.excessive_utilities.item_and_fluid_fuel('heated_redstone', '#c:storage_blocks/redstone', '1000x #c:lava')
        .fePerTick(3200)
        .duration(1125)

    // magmatic_fuel(fluid_ingredient)  (Lava Generator)
    event.recipes.excessive_utilities.magmatic_fuel('10x minecraft:water')
        .fePerTick(20)
        .duration(5)

    // ------------------------------------------------------------------- shaped recipes (pattern + key)

    // QED: qed(result, pattern, key[, crystalTicks]) - needs Ender Flux Crystals around the QED
    // Options: .crystalTicks(n) (default 300)
    event.recipes.excessive_utilities.qed('excessive_utilities:ender_flux_crystal', [
        ' E ',
        'EDE',
        ' E '
    ], {
        E: '#c:ender_pearls',
        D: '#c:gems/diamond'
    }).crystalTicks(600)

    // Unstable ingot crafting: shaped_unstable(result, pattern, key)
    // Options: .stability('either' | 'stable' | 'unstable') (default 'either'): which unstable ingots are accepted
    event.recipes.excessive_utilities.shaped_unstable('minecraft:beacon', ['UUU', 'UNU', 'OOO'], {
        U: 'excessive_utilities:unstable_ingot',
        N: 'minecraft:nether_star',
        O: 'minecraft:obsidian'
    }).stability('unstable')

    // Division sigil crafting: shaped_division(result, pattern, key)
    // Options: .inversion('either' | 'inverted' | 'uninverted') (default 'either'): required state of the sigil
    event.recipes.excessive_utilities.shaped_division('excessive_utilities:unstable_ingot', ['I', 'S', 'D'], {
        I: '#c:ingots/iron',
        S: 'excessive_utilities:division_sigil',
        D: '#c:gems/diamond'
    }).inversion('uninverted')

    // Shaped recipes with a special tool: keep_paintbrush (paintbrush stays in the grid),
    // damage_glass_cutter (glass cutter takes damage), snow_globe (magical snow globe)
    event.recipes.excessive_utilities.keep_paintbrush('8x minecraft:white_wool', ['WWW', 'WPW', 'WWW'], {
        W: '#minecraft:wool',
        P: 'excessive_utilities:paintbrush'
    })
    event.recipes.excessive_utilities.damage_glass_cutter('4x minecraft:glass_pane', ['G', 'C'], {
        G: '#c:glass_blocks',
        C: 'excessive_utilities:glass_cutter'
    })
    event.recipes.excessive_utilities.snow_globe('minecraft:snow_block', ['SSS', 'SGS', 'SSS'], {
        S: 'minecraft:snowball',
        G: 'excessive_utilities:magical_snow_globe'
    })
})
