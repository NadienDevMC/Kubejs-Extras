// KubeJS Infinity Extras - Agritech: Two (agritechtwo) and Agritech: Evolved (agritechevolved)
// Both mods share the same API: use "agritechtwo" / "AgritechTwoEvents" for Agritech: Two and
// "agritechevolved" / "AgritechEvolvedEvents" for Agritech: Evolved.
//
// What is scriptable:
//   recipes  <modid>:crop / <modid>:tree   planters (basic and advanced), shown in the mods' JEI planter category
//   recipes  agritechevolved:durability_shapeless (Evolved only, crafting that damages a tool, e.g. hoe + dirt = farmland)
//   startup  fertilizers / soil_modifiers   NeoForge item data maps of each mod
//   tags     <modid>:dirt_soils, :tree_soils, :farmland_soils, ... soils accepted by recipes (ServerEvents.tags)
//   Evolved composter: uses the NeoForge "compostables" data map, scriptable with KubeJS itself:
//       ServerEvents.generateData('after_mods', e => e.setCompostable('minecraft:stick', 0.3, false))
//   Not scriptable: Evolved biomass burner fuels and capacitors (hard-coded items, values in the mod config file).

// ============================================================================
// kubejs/startup_scripts/agritech.js  (needs a game restart to change)
// ============================================================================

// Fertilizers: add(item or #tag, speedMultiplier, yieldMultiplier) - bone meal is 1.2 / 1.2
AgritechTwoEvents.registry('fertilizers', event => {
  event.add('minecraft:rotten_flesh', 1.05, 1.0)
  event.add('#c:fertilizers', 1.5, 1.3)
  event.remove('minecraft:bone_meal') // removes the mod's own entry
})

// Soil modifiers: add(item or #tag, growthModifier) - dirt 0.475, farmland ~0.5+, higher is faster.
// A soil must also be in a soil tag used by the recipes (e.g. agritechtwo:dirt_soils), see server script below.
AgritechTwoEvents.registry('soil_modifiers', event => {
  event.add('minecraft:clay', 0.6)
  event.add('minecraft:mud', 0.55)
  event.remove('minecraft:coarse_dirt')
})

AgritechEvolvedEvents.registry('fertilizers', event => {
  event.add('minecraft:glow_berries', 1.3, 1.1)
  event.remove('minecraft:bone_meal')
})

AgritechEvolvedEvents.registry('soil_modifiers', event => {
  event.add('minecraft:clay', 0.6)
  event.remove('minecraft:coarse_dirt')
})

// ============================================================================
// kubejs/server_scripts/agritech.js
// ============================================================================
ServerEvents.tags('item', event => {
  // make clay a valid soil for every crop recipe that uses the dirt soil tag
  event.add('agritechtwo:dirt_soils', 'minecraft:clay')
  event.add('agritechevolved:dirt_soils', 'minecraft:clay')
})

ServerEvents.recipes(event => {
  // Drops: 'item' (always 1), '3x item' (always 3), '1-3x item' (1 to 3), or a list of those.
  // More drops with the chained .output(item), .output(item, chance), .output(item, min, max)
  // or .output(item, min, max, chance) - chance is 0..1 (default 1), repeatable

  // ---------------------------------------------------------------------------
  // Agritech: Two
  // crop(drops, seed, soils?) - soils default to #agritechtwo:dirt_soils
  // ---------------------------------------------------------------------------
  event.recipes.agritechtwo.crop('1-3x minecraft:sweet_berries', 'minecraft:sweet_berries')
    .output('minecraft:dead_bush', 0.05)    // must be an item id (sweet_berry_bush is only a block)

  event.recipes.agritechtwo.crop('2x minecraft:cactus', 'minecraft:cactus', ['#agritechtwo:sand_soils'])

  event.recipes.agritechtwo.crop('1-4x minecraft:nether_wart', 'minecraft:nether_wart')
    .soils(['#agritechtwo:soul_sand_soils', 'minecraft:soul_soil']) // soils can also be chained

  // tree(drops, sapling, soils?) - soils default to #agritechtwo:tree_soils
  event.recipes.agritechtwo.tree('2-6x minecraft:oak_log', 'minecraft:oak_sapling')
    .output('minecraft:oak_sapling', 1, 2, 0.5)   // min, max, chance
    .output('minecraft:apple', 0.1)               // chance

  // ---------------------------------------------------------------------------
  // Agritech: Evolved (same crop / tree types, soil tags in the agritechevolved namespace)
  // ---------------------------------------------------------------------------
  event.recipes.agritechevolved.crop('minecraft:wheat', 'minecraft:wheat_seeds', ['#agritechevolved:farmland_soils'])
    .output('minecraft:wheat_seeds', 1, 2, 0.5)

  event.recipes.agritechevolved.tree('4x minecraft:cherry_log', 'minecraft:cherry_sapling')
    .output('minecraft:cherry_sapling', 0.4)
    .soils(['#agritechevolved:tree_soils', 'minecraft:moss_block'])

  // durability_shapeless(result, ingredients, tool, durabilityPerItem?)
  // every non-tool ingredient takes durabilityPerItem (default 1) from the tool instead of consuming it
  event.recipes.agritechevolved.durability_shapeless('minecraft:dirt_path', ['minecraft:grass_block'], '#minecraft:shovels')
  event.recipes.agritechevolved.durability_shapeless('2x minecraft:farmland', ['minecraft:dirt', 'minecraft:coarse_dirt'], '#minecraft:hoes', 2)
    .category('misc')          // crafting book category: building, redstone, equipment, misc (default)
    .group('kubejs_farmland')  // recipe book group
  event.recipes.agritechevolved.durability_shapeless('minecraft:farmland', ['minecraft:rooted_dirt'], '#minecraft:hoes')
    .durability(3)             // aliases: .durabilityPerItem(), .durability_per_item()

  // Remove recipes like any other
  event.remove({ type: 'agritechtwo:crop', input: 'minecraft:allium' })
  event.remove({ type: 'agritechevolved:tree', input: 'minecraft:acacia_sapling' })
})
