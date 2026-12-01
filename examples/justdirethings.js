// KubeJS Infinity Extras - Just Dire Things (justdirethings)
//
// What is scriptable:
//   recipes  justdirethings:goospread       goo block converts a block into another (JEI "Goo Spread")
//   recipes  justdirethings:goospread_tag   same, input is any block of a block tag (JEI "Goo Spread (Tag)")
//   recipes  justdirethings:fluiddrop       drop an item into a fluid source block to turn it into another fluid (JEI "Fluid Drop")
//   recipes  justdirethings:ability         smithing table: tool/armor + upgrade item (JEI "Ability Upgrade")
//   recipes  justdirethings:paxel           smithing table: pickaxe + axe + shovel = paxel (JEI "Paxel")
//   Not scriptable: goo tiers (4 fixed blocks), the Ore-to-Resource JEI page and the coal tier fuel
//   multipliers (hard-coded). Furnace burn times of the coals are the NeoForge "furnace_fuels" item data map.
//
// Blocks are block states: 'minecraft:stone' or 'minecraft:furnace[facing=north,lit=false]'.
// The input must be that exact state (properties not given use the block's default state).
// The recipe "id" field the mod needs is filled in automatically from the recipe id.

// ============================================================================
// kubejs/server_scripts/justdirethings.js
// ============================================================================

ServerEvents.recipes(event => {
  // Goo spread: goospread(output, input)
  //   .tier(1-4)        goo tier needed (default 1)
  //   .duration(ticks)  time to convert (default 2400; aliases .time() / .craftingDuration())
  event.recipes.justdirethings.goospread('minecraft:diamond_ore', 'minecraft:coal_ore')
    .tier(3)
    .duration(4800)
    .id('kubejs:goo_coal_to_diamond_ore')

  event.recipes.justdirethings.goospread('minecraft:mud', 'minecraft:dirt') // tier 1, 2400 ticks

  // Output with block state properties
  event.recipes.justdirethings.goospread('justdirethings:raw_coal_t2_ore[facing=north]', 'minecraft:coal_block')
    .tier(2)
    .time(3600)

  // Goo spread (tag): goospread_tag(output, '#block_tag') - same options
  event.recipes.justdirethings.goospread_tag('minecraft:sand', '#minecraft:terracotta')
    .tier(2)
    .duration(1200)

  // Fluid drop: fluiddrop(output, input, catalyst item) - output and input are fluid source blocks
  event.recipes.justdirethings.fluiddrop('justdirethings:refined_t2_fluid_block', 'minecraft:lava', 'justdirethings:coal_t2')
    .id('kubejs:lava_to_refined_t2')

  // Ability upgrade: ability(base, addition)
  //   .template(ingredient)  optional smithing template (default none)
  event.recipes.justdirethings.ability('justdirethings:ferricore_pickaxe', 'justdirethings:upgrade_oreminer')
  event.recipes.justdirethings.ability('justdirethings:blazegold_pickaxe', 'justdirethings:upgrade_smelter')
    .template('justdirethings:template_ferricore')

  // Paxel: paxel(result, template, base, addition) - the mod uses pickaxe, axe, shovel
  event.recipes.justdirethings.paxel('justdirethings:celestigem_paxel',
    'justdirethings:ferricore_pickaxe', 'justdirethings:ferricore_axe', 'justdirethings:ferricore_shovel')

  // Remove recipes as usual
  event.remove('justdirethings:budding_time_timeblock')
  event.remove('justdirethings:time_fluid_block-fluiddrop')
})
