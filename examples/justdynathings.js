// KubeJS Infinity Extras - Just Dyna Things (justdynathings), Just Dire Things addon
//
// What is scriptable:
//   recipes  justdynathings:paradox_mixer   Paradox Mixer: fluid + catalyst item -> fluid (JEI)
//   recipes  justdynathings:reforger        Reforger: block (or block tag) + catalyst -> block (or random block of a tag) (JEI)
//   startup  thermo_heat_sources / thermo_coolants / ferricore_repair / blazegold_repair / eclipsealloy_repair
//            the mod's data maps (Thermo Generator, Ferricore / Blazegold / Eclipse Alloy anvils)
//   Not scriptable: the fuel JEI pages (built from Just Dire Things' hard-coded coal tiers).
//   Just Dire Things recipes (goospread, fluiddrop, ...): see justdirethings.js.

// ============================================================================
// kubejs/startup_scripts/justdynathings.js  (needs a game restart to change)
// ============================================================================

// Every registry: e.create(id or '#tag').<value>(n) adds or replaces an entry, e.remove(id) removes one
// (also the mod's own ones). Entries use the block / fluid / item's own name, nothing to translate.

// Thermo Generator heat sources (blocks): .heatEfficiency(n) - lava 1.0, campfire 0.5, coal block T4 10.5
JustDynaThingsEvents.registry('thermo_heat_sources', e => {
  e.create('minecraft:soul_fire').heatEfficiency(1.5)
  e.create('minecraft:soul_campfire').heatEfficiency(0.75)
  e.create('#minecraft:campfires').heatEfficiency(0.5)
  e.remove('minecraft:magma_block')
})

// Thermo Generator coolants (fluids): .coolantEfficiency(n) - water 1.0, time fluid 5.0
JustDynaThingsEvents.registry('thermo_coolants', e => {
  e.create('justdirethings:refined_t2_fluid_source').coolantEfficiency(3.0)
})

// Ferricore Anvil repair items (items): .durability(n) - iron ingot 64, ferricore ingot 128
JustDynaThingsEvents.registry('ferricore_repair', e => {
  e.create('minecraft:iron_block').durability(576)
  e.create('#c:ingots/steel').durability(96)
})

// Blazegold Anvil repair fluids (fluids): .efficiency(n) - lava 1.0, refined T4 fluid 7.5
JustDynaThingsEvents.registry('blazegold_repair', e => {
  e.create('justdirethings:unrefined_t2_fluid_source').efficiency(1.5)
})

// Eclipse Alloy Anvil repair fluids (fluids): .percentage(0-99) - time fluid 10
JustDynaThingsEvents.registry('eclipsealloy_repair', e => {
  e.create('justdirethings:polymorphic_fluid_source').percentage(5)
})

// ============================================================================
// kubejs/server_scripts/justdynathings.js
// ============================================================================

ServerEvents.recipes(event => {
  // Paradox Mixer: paradox_mixer(output fluid, input fluid, catalyst item)
  event.recipes.justdynathings.paradox_mixer(
    Fluid.of('justdirethings:refined_t2_fluid_source', 1000),
    Fluid.of('minecraft:lava', 1000),
    'justdirethings:coal_t2'
  ).id('kubejs:paradox/lava_to_refined_t2')

  event.recipes.justdynathings.paradox_mixer(
    Fluid.of('justdirethings:time_fluid_source', 1000),
    Fluid.of('minecraft:water', 1000),
    '#c:gems/diamond'
  )

  // Reforger: reforger(output, input, catalyst)
  //   output / input: block id or block tag ('#c:ores_in_ground/stone' = a random block of the tag)
  //   .chance(0-100)  chance (%) that the catalyst is used up (default 50; alias .chanceToUse())
  event.recipes.justdynathings.reforger('minecraft:deepslate', 'minecraft:cobbled_deepslate', 'minecraft:flint')
    .chance(25)

  event.recipes.justdynathings.reforger('#c:ores_in_ground/deepslate', 'minecraft:deepslate', 'justdirethings:celestigem')
    .chance(75)
    .id('kubejs:reforger/deepslate_ores')

  event.recipes.justdynathings.reforger('justdirethings:raw_coal_t1_ore', '#minecraft:coal_ores', 'justdirethings:coal_t1')

  // Remove recipes as usual
  event.remove('justdynathings:reforger/stone_to_stone_with_diamond')
  event.remove('justdynathings:paradox_mixer/time_fluid_source_from_polymorphic_fluid_source_with_time_crystal')
})
