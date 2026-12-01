// KubeJS Infinity Extras - Botany Pots, Botany Pots: Mystical Agriculture, Botany Pots Tiers
// Requires: botanypots 21.1.x (+ bookshelf, prickle)
// Optional: botanypotsmystical 21.1.x (+ mysticalagriculture), botanypotstiers 7.0.x
//
// Works together with the "KubeJS Botany Pots" addon (kjsbotanypots): its DisplayState / DropItem / GrowthAmount
// bindings can be passed to every recipe below. crop / soil / fertilizer here accept everything its schemas accept,
// plus the options it is missing (light level, function, pot predicate, yield scale, cooldown, sound, ...).

// ============================================================================
// kubejs/startup_scripts/botanypots.js
// ============================================================================

// Custom Botany Pots: real pots (same menu, block entity, renderer and hopper behaviour as the built-in ones).
BotanyPotsEvents.registry('pots', event => {
  event.create('kubejs:gold_botany_pot')            // plain names get the "kubejs" namespace
    .potType('basic')                                // 'basic' (harvest by hand), 'hopper' (auto-harvest), 'waxed' (decorative); default: from the id
    .material('minecraft:block/gold_block')          // side/bottom texture (default minecraft:block/terracotta)
    .materialTop('minecraft:block/gold_block')       // rim texture (default: same as material)
    .growthModifier(0.5)                             // extra growth speed, added to the soil's growth modifier (default 0)
    .yieldModifier(0.25)                             // extra yield, added to the crop's base yield (default 0)
    .displayName('Golden Botany Pot')                // every normal KubeJS block option also works

  event.create('kubejs:gold_hopper_botany_pot')     // "hopper" in the id = hopper pot
    .material('minecraft:block/gold_block')
    .materialTop('botanypots:block/terracotta_pot_top')
    .growthModifier(0.5)

  event.create('kubejs:gold_waxed_botany_pot')      // "waxed" in the id = waxed pot
    .waxed()                                         // same as .potType('waxed'); .hopper() also exists
    .material('minecraft:block/gold_block')
})

// Same builder through the normal block registry:
StartupEvents.registry('block', event => {
  event.create('kubejs:obsidian_botany_pot', 'botanypots:pot')
    .material('minecraft:block/obsidian')
    .hardness(20)
})

// Item used by the fertilizer example in the server script below
StartupEvents.registry('item', event => {
  event.create('kubejs:super_fertilizer')
    .displayName('Super Fertilizer')
})

// ---- Botany Pots: Mystical Agriculture (needs botanypotsmystical)
// Overrides of config/botanypots-mysticalagriculture (in memory, applied before every recipe reload).
BotanyPotsMysticalEvents.registry('config', event => {
  event.requireSoilTier(false)                       // mystical crops grow on any dirt-like soil (default true)
  event.allowSeedDrops(true)                         // extra seed drops (default true)
  event.allowFertilizedEssenceDrops(false)           // fertilized essence drops (default true)
  event.tierGrowTime('mysticalagriculture:1', 600)   // growth ticks of every crop of that tier
  event.tierGrowTime('5', 2400)                      // plain number = mysticalagriculture:<n>
  event.tierGrowTime('mysticalagriculture:elemental', 1200)
  // event.tierGrowTime('mysticalagradditions:6', 3600) // with Mystical Agradditions
})

// ---- Botany Pots Tiers (needs botanypotstiers)
// Existing tiers: elite, ultra, mega (the mod has no way to add new tiers).
BotanyPotsTiersEvents.registry('tiers', event => {
  event.modify('elite')
    .speedMultiplier(3)       // default 2
    .outputMultiplier(2)      // default 2
  event.modify('ultra')
    .speedMultiplier(6)       // default 6
    .outputMultiplier(4)      // default 3
    .craftHopper(false)       // built-in ultra hopper pots can't be crafted
  event.modify('mega')
    .craftBasic(true)
    .craftHopper(true)
    .craftWaxed(false)        // built-in mega pots can't be waxed
})

// Tiered pots of the gold pots above. The upgrade items turn "<ns>:<name>" into "botanypotstiers:elite_<name>",
// then ultra_<name> and mega_<name>, so these ids make kubejs:gold_botany_pot upgradable.
BotanyPotsTiersEvents.registry('pots', event => {
  event.create('elite_gold_botany_pot')             // plain names get the "botanypotstiers" namespace; tier read from the prefix
    .material('minecraft:block/gold_block')
    .materialTop('minecraft:block/gold_block')
    .growthModifier(0.5)                             // added on top of the tier multipliers
  event.create('ultra_gold_botany_pot')
    .material('minecraft:block/gold_block')
  event.create('mega_gold_botany_pot')
    .material('minecraft:block/gold_block')
    .yieldModifier(1)
  event.create('elite_gold_hopper_botany_pot')      // hopper from the id
    .material('minecraft:block/gold_block')
  event.create('botanypotstiers:special_pot')
    .tier('ultra')                                   // explicit tier
    .potType('waxed')                                // explicit type
    .material('minecraft:block/diamond_block')
})

StartupEvents.registry('block', event => {
  event.create('botanypotstiers:elite_obsidian_botany_pot', 'botanypotstiers:pot')
    .material('minecraft:block/obsidian')
})

// ============================================================================
// kubejs/server_scripts/botanypots.js
// All of these are real Botany Pots recipes (shown in JEI).
// ============================================================================
ServerEvents.recipes(event => {
  // ---------------------------------------------------------------- displays (crop, block_derived_crop, soil, block_derived_soil)
  // A display is built with chained methods:
  //   .type(id)            display type: 'botanypots:simple' (default), 'botanypots:aging', 'botanypots:transitional',
  //                        'botanypots:textured_cube', 'botanypots:entity'
  //   .blockState(state)   block of simple/aging displays: 'minecraft:lava' or 'minecraft:farmland[moisture=7]';
  //                        alias .block_state(). Without .type(), a block with an "age" property is an aging display on
  //                        crops, everything else is a simple display
  //   .texture(id)         textured_cube texture
  //   .entity(id or nbt)   entity display; .spinSpeed(int) (default 0), .shouldTick(bool) (default true)
  //   .phases(...values)   transitional display: one display per growth phase
  // Render options (simple, aging, textured_cube):
  //   .renderFluid(bool)   render the fluid of the block state (default false; no argument = true)
  //   .scale(n) / .scale(x, y, z)    default 0.625 (entity displays: 0.5; entities support scale/offset only)
  //   .offset(x, y, z)     default 0, 0, 0
  //   .rotation(...rots)   'x_90', 'y_180', 'z_270'... applied in order (default none); alias .rotations()
  //   .color(c)            tint: '#RRGGBB', '#AARRGGBB', 0xRRGGBB, (r, g, b[, a]) or {red, green, blue, alpha}; alias .tint()
  //   .faces(...faces)     rendered faces: 'up', 'down', 'north', 'south', 'east', 'west' (default all)
  //   .options({...})      several at once with the JSON names (render_fluid, scale, offset, rotation, color, faces);
  //                        alias .renderOptions()
  // Option methods edit the display being built, or the last display already set (constructor / .display()). On block
  // derived recipes without a display they set the options of the derived display.
  // Calling .type() or .blockState() again once the current display has one starts a NEW display: on crops it is
  // stacked on the previous ones, on soils it replaces the display (soils have a single display). A type without a
  // block (entity, textured_cube, transitional) after .blockState() also starts a new display.
  // .display(value) replaces every display and .addDisplay(value) appends one; they take the same values as the
  // constructor (block id, 'block[state]', a list, a KubeJS Botany Pots DisplayState).

  // ---------------------------------------------------------------- crop
  // crop(input)                      display built with the chained methods
  // crop(input, display)
  // crop(input, soil, display)
  // crop(input, soil, display, drops)
  // crop(input, soil, display, drops, growTime)
  // crop(input, soil, display, drops, growTime, yield)
  // drops: '2x item', a list of those, or a DropItem. More drops with the chained .drop(item, chance?),
  //        .entityLootDrop(entity), .lootTableDrop(table) or .addDrop(value)
  event.recipes.botanypots.crop('minecraft:diamond', 'minecraft:wheat')
    .soil('#botanypots:soil/dirt')                   // default: #botanypots:soil/dirt
    .drop('minecraft:diamond')                       // appends an item drop, chance 1
    .drop('minecraft:emerald', 0.25)                 // appends an item drop with a chance (0-1)
    .growTime(2400)                                  // ticks (default 1200); aliases .growthTime(), .time()
    .baseYield(1.5)                                  // base yield (default 1)
    .yieldScale(2)                                   // multiplies pot/soil/attribute yield bonuses (default 1)
    .lightLevel(7)                                   // light emitted by the pot while growing, 0-15 (default 0)
    .function('kubejs:on_diamond_harvest')           // mcfunction run on harvest; alias .onHarvest()
    .potPredicate('#botanypots:botany_pots')         // block id, #tag or vanilla block predicate object; alias .pot()

  event.recipes.botanypots.crop('minecraft:redstone', '#c:storage_blocks/redstone', 'minecraft:redstone_block',
    '4x minecraft:redstone', 1800, 2)
    .drop('minecraft:glowstone_dust', 0.5)

  event.recipes.botanypots.crop('minecraft:carrot')
    .type('botanypots:aging')                        // grows through the "age" states of the block
    .blockState('minecraft:carrots')
    .scale(0.5)
    .drop('2x minecraft:carrot')

  event.recipes.botanypots.crop('minecraft:glow_berries')
    .blockState('minecraft:cave_vines[berries=true]') // simple display (default type)
    .rotation('x_180')                               // hangs upside down
    .offset(0, 0.5, 0)
    .color('#FFD080')
    .drop('minecraft:glow_berries')

  event.recipes.botanypots.crop('minecraft:cobweb')
    .blockState('minecraft:cobweb')                  // first display
    .type('botanypots:entity')                       // .type() again: a second, stacked display
    .entity('minecraft:spider')
    .spinSpeed(2)
    .scale(0.4)
    .entityLootDrop('minecraft:spider')              // mob loot (botanypots:entity)
    .lootTableDrop('minecraft:blocks/cobweb')        // botanypots:loot_table
    .addDrop('minecraft:string')                     // appends any drop value

  event.recipes.botanypots.crop('minecraft:oak_sapling')
    .type('botanypots:transitional')                 // one display per growth phase
    .phases('minecraft:oak_sapling', 'minecraft:oak_leaves', 'minecraft:oak_log')
    .drop('minecraft:oak_log')

  event.recipes.botanypots.crop('minecraft:amethyst_shard')
    .type('botanypots:textured_cube')
    .texture('minecraft:block/amethyst_block')
    .scale(0.4)
    .faces('up', 'north', 'south', 'east', 'west')
    .drop('minecraft:amethyst_shard')

  // ---------------------------------------------------------------- block_derived_crop
  // Display, drops and seed are taken from the block. block_derived_crop(block, input?, soil?)
  event.recipes.botanypots.block_derived_crop('minecraft:sweet_berry_bush')
  event.recipes.botanypots.block_derived_crop('minecraft:sugar_cane', 'minecraft:sugar_cane', '#botanypots:soil/sand')
    .growTime(1600)
    .lightLevel(0)
    .scale(0.5)                                      // no display set: options of the derived display
    .drop('minecraft:sugar', 0.1)                    // override the derived drops
    .onHarvest('kubejs:cane_harvest')
    .potPredicate('kubejs:gold_botany_pot')
    .baseYield(1)
    .yieldScale(1)
  event.recipes.botanypots.block_derived_crop('minecraft:bamboo')
    .blockState('minecraft:bamboo[leaves=large]')    // override the derived display
    .scale(0.4)                                      // options of that display

  // ---------------------------------------------------------------- soil
  // soil(input)                      display built with the chained methods
  // soil(input, display, growthModifier?, yieldModifier?)
  event.recipes.botanypots.soil('minecraft:diamond_block', 'minecraft:diamond_block', 0.5, 0.25)
  event.recipes.botanypots.soil('minecraft:glowstone', 'minecraft:glowstone')
    .growthModifier(0.25)                            // added growth speed (can be negative); alias .growth()
    .yieldModifier(0.5)                              // added yield, 0 or more (default 0)
    .lightLevel(15)                                  // light emitted by the pot (default 0)
  event.recipes.botanypots.soil('minecraft:lava_bucket')
    .type('botanypots:simple')
    .blockState('minecraft:lava')
    .renderFluid(true)
    .growthModifier(0.1)
  event.recipes.botanypots.soil('minecraft:moss_block')
    .blockState('minecraft:moss_block')
    .scale(0.625, 0.5, 0.625)
    .offset(0, -0.1, 0)
    .color(120, 200, 120)

  // ---------------------------------------------------------------- block_derived_soil
  // Display taken from the block. block_derived_soil(block, input?)
  event.recipes.botanypots.block_derived_soil('minecraft:mycelium')
  event.recipes.botanypots.block_derived_soil('minecraft:soul_soil', 'minecraft:soul_soil')
    .growthModifier(0.1)
    .yieldModifier(0.1)
    .lightLevel(3)
    .renderFluid(false)                              // no display set: options of the derived display
  event.recipes.botanypots.block_derived_soil('minecraft:mud', 'minecraft:mud')
    .blockState('minecraft:mud')                     // override the derived display
    .offset(0, -0.05, 0)

  // ---------------------------------------------------------------- fertilizer
  // fertilizer(heldItem, growth)
  // growth: integer = constant ticks, decimal = fraction of the total time (0-1), [min, max] = random ticks,
  //         or a KubeJS Botany Pots GrowthAmount
  event.recipes.botanypots.fertilizer('minecraft:glow_berries', 200)
  event.recipes.botanypots.fertilizer('minecraft:rotten_flesh', 0.1)
  event.recipes.botanypots.fertilizer('kubejs:super_fertilizer', [400, 800])
    .soilItem('#botanypots:soil/dirt')               // only on these soils; alias .soil()
    .seedItem('minecraft:wheat_seeds')               // only on these crops; aliases .seed(), .crop()
    .cooldown(40)                                    // ticks before the pot accepts fertilizer again (default 20)
    .spawnParticles(false)                           // default true; alias .particles()
    .notifySculk(false)                              // default true
    .sound('minecraft:item.bone_meal.use')           // sound id (category blocks), or .sound(id, category, volume?, pitch?)

  // ---------------------------------------------------------------- pot_interaction
  // pot_interaction(heldItem) - right-click a pot with the held item
  event.recipes.botanypots.pot_interaction('#minecraft:hoes')
    .soilItem('minecraft:coarse_dirt')               // soil required in the pot
    .newSoil('minecraft:dirt')                       // replaces the soil
    .damageHeld(true)                                // damages the held tool (default true)
    .sound('minecraft:item.hoe.till', 'blocks', 1, 1)  // id, category, volume, pitch
  event.recipes.botanypots.pot_interaction('minecraft:bone_meal')
    .seedItem('minecraft:wheat_seeds')               // crop required in the pot
    .newSeed('minecraft:carrot')                     // replaces the crop; alias .newCrop()
    .consumeHeld(true)                               // uses up one held item (default false)
    .extraDrops('minecraft:gameplay/fishing')        // loot table dropped on use; alias .lootTable()
    .notifySculk(false)

  // ---------------------------------------------------------------- botanypotsmystical:mystical_crop
  // Seeds, soil tier, growth time, display and drops come from the Mystical Agriculture crop.
  event.recipes.botanypotsmystical.mystical_crop('mysticalagriculture:diamond')
  event.recipes.botanypotsmystical.mystical_crop('mysticalagriculture:inferium')

  // Removing works like any other recipe type
  event.remove({ type: 'botanypots:crop', input: 'minecraft:melon_seeds' })
  event.remove('botanypots:mysticalagriculture/crop/dirt_seeds')

  // Recipes for the scripted pots
  event.shaped('kubejs:gold_botany_pot', ['G G', 'GPG', ' G '], { G: 'minecraft:gold_ingot', P: '#botanypots:botany_pots' })
  // Hopper / waxed versions, like Botany Pots' own: pot + hopper, pot + honeycomb
  event.shapeless('kubejs:gold_hopper_botany_pot', ['kubejs:gold_botany_pot', 'minecraft:hopper'])
  event.shapeless('kubejs:gold_waxed_botany_pot', ['kubejs:gold_botany_pot', 'minecraft:honeycomb'])
  event.shaped('kubejs:obsidian_botany_pot', ['O O', 'OPO', ' O '], { O: 'minecraft:obsidian', P: '#botanypots:botany_pots' })

  // Tiered pots: Botany Pots Tiers' own upgrade pattern (" A ", " P ", "B B")
  //   elite: ender pearl + iron blocks, ultra: nether star + diamond blocks, mega: enchanted golden apple + netherite blocks
  event.shaped('botanypotstiers:elite_gold_botany_pot', [' A ', ' P ', 'B B'], { A: 'minecraft:ender_pearl', B: 'minecraft:iron_block', P: 'kubejs:gold_botany_pot' })
  event.shaped('botanypotstiers:ultra_gold_botany_pot', [' A ', ' P ', 'B B'], { A: 'minecraft:nether_star', B: 'minecraft:diamond_block', P: 'botanypotstiers:elite_gold_botany_pot' })
  event.shaped('botanypotstiers:mega_gold_botany_pot', [' A ', ' P ', 'B B'], { A: 'minecraft:enchanted_golden_apple', B: 'minecraft:netherite_block', P: 'botanypotstiers:ultra_gold_botany_pot' })
  event.shaped('botanypotstiers:elite_obsidian_botany_pot', [' A ', ' P ', 'B B'], { A: 'minecraft:ender_pearl', B: 'minecraft:iron_block', P: 'kubejs:obsidian_botany_pot' })
  event.shapeless('botanypotstiers:elite_gold_hopper_botany_pot', ['botanypotstiers:elite_gold_botany_pot', 'minecraft:hopper'])
  // special_pot (ultra, waxed): a diamond-block pot
  event.shaped('botanypotstiers:special_pot', ['DAD', 'DPD', 'DHD'], {
    D: 'minecraft:diamond_block',
    A: 'minecraft:nether_star',
    P: '#botanypots:botany_pots',
    H: 'minecraft:honeycomb'
  })
})
