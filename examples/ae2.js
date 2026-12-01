// KubeJS Infinity Extras - Applied Energistics 2
// Requires: ae2 19.2.x (+ guideme)

// ============================================================================
// kubejs/startup_scripts/ae2.js
// ============================================================================

// Storage cells: real AE2 cells (drives, ME chests, cell workbench, LED, byte/type tooltip).
// All the usual KubeJS item options (.displayName(), .rarity(), .texture(), ...) work too.
// Names: .displayName('...') sets the en_us name, .lang('key') uses your own translation key
// (kubejs/assets/<ns>/lang/<locale>.json); with neither, the en_us name is generated from the id.
AE2Events.registry('storage_cells', event => {
  event.create('kubejs:item_storage_cell_1m')  // id (plain names get the "kubejs" namespace)
    .displayName('1M ME Item Storage Cell')
    .itemCell()                               // default: stores items
    .kilobytes(1024)                          // alias .capacity(); default 1
    .bytesPerType(8192)                       // default kilobytes * 8 (AE2's rule)
    .totalTypes(63)                           // 1-63; default 63 for items, 18 for anything else
    .idleDrain(3.0)                           // AE/t in a drive; default 0.5 for 1k ... 2.5 for 256k
    .driveModel('ae2:block/drive/cells/256k_item_cell') // look inside drives; default: closest AE2 tier
    .upgrade('ae2:speed_card', 1)             // extra accepted upgrade card (max count)

  event.create('kubejs:fluid_storage_cell_1m')
    .displayName('1M ME Fluid Storage Cell')
    .fluidCell()                              // stores fluids
    .capacity(1024)
    .texture('kubejs:item/fluid_storage_cell_1m') // default: AE2 housing of the closest tier + LED layer

  event.create('kubejs:tiny_item_cell')
    .lang('ae2cells.kubejs.tiny_cell')        // own translation key
    .keyType('ae2:i')                         // any AE key type id ('ae2:i' items, 'ae2:f' fluids, add-on types)
    .kilobytes(1)
    .totalTypes(5)
    .noDefaultUpgrades()                      // no fuzzy / inverter / equal distribution / void cards
})

// Storage components (the crafting part of a cell)
AE2Events.registry('storage_components', event => {
  event.create('kubejs:cell_component_1m')
    .lang('ae2cells.kubejs.component_1m')    // own translation key; or .displayName('1M ME Storage Component')
    .kilobytes(1024)                          // alias .capacity(); default texture: closest AE2 component
})

// Spatial storage cells
AE2Events.registry('spatial_cells', event => {
  event.create('kubejs:spatial_storage_cell_64')
    .lang('ae2cells.kubejs.spatial_64')      // own translation key; or .displayName('64³ Spatial Storage Cell')
    .size(64)                                 // alias .maxRegion(); largest n x n x n region; default 2
})

// The same builders through the normal item registry:
StartupEvents.registry('item', event => {
  event.create('kubejs:item_storage_cell_4m', 'ae2:storage_cell').kilobytes(4096)
  event.create('kubejs:cell_component_4m', 'ae2:storage_component').kilobytes(4096)
  event.create('kubejs:spatial_storage_cell_256', 'ae2:spatial_cell').size(256)
})

// ============================================================================
// kubejs/server_scripts/ae2.js
// ============================================================================
ServerEvents.recipes(event => {
  // ---- Inscriber: (result, middle). Presses with .top() / .bottom(). Mode: .inscribe() (default, presses are
  // kept) or .press() (all slots used up); .mode('inscribe' | 'press') does the same.
  event.recipes.ae2.inscriber('kubejs:cell_component_1m', 'ae2:cell_component_256k')
    .top('ae2:engineering_processor')
    .bottom('ae2:calculation_processor')
    .press()

  event.recipes.ae2.inscriber('ae2:printed_silicon', '#c:silicon')
    .top('ae2:silicon_press')                 // press kept (inscribe mode)

  event.recipes.ae2.inscriber('4x ae2:sky_dust', 'ae2:sky_stone_block') // middle slot only (grinding)
    .inscribe()

  event.recipes.ae2.inscriber('ae2:logic_processor', 'minecraft:redstone', 'press')
    .top('ae2:printed_logic_processor')
    .bottom('ae2:printed_silicon')

  // ---- Charger: (result, ingredient)
  event.recipes.ae2.charger('minecraft:glowstone_dust', 'minecraft:redstone')

  // ---- In-world transform: (result, ingredients). Default: thrown into water.
  event.recipes.ae2.transform('2x ae2:fluix_crystal', ['ae2:charged_certus_quartz_crystal', 'minecraft:redstone', 'minecraft:quartz'])

  event.recipes.ae2.transform('minecraft:nether_star', ['ae2:singularity', 'minecraft:wither_skeleton_skull'])
    .explosion()                              // items caught in an explosion

  event.recipes.ae2.transform('minecraft:magma_cream', ['minecraft:slime_ball'])
    .fluid('#minecraft:lava')                 // dropped into a fluid of this tag (# optional)

  event.recipes.ae2.transform('minecraft:clay_ball', ['minecraft:sand'])
    .water()                                  // explicit water (same as no circumstance)

  // ---- Entropy manipulator: (outputBlock, inputBlock) or (inputBlock); .mode('heat' | 'cool') (default 'heat')
  event.recipes.ae2.entropy('minecraft:netherrack', 'minecraft:magma_block')
    .mode('cool')

  event.recipes.ae2.entropy('minecraft:sponge', 'minecraft:wet_sponge')
    .mode('heat')
    .drops('minecraft:water_bucket')          // items dropped as well

  event.recipes.ae2.entropy('minecraft:oak_log')
    .mode('heat')
    .outputBlock('minecraft:stripped_oak_log')
    .keepProperties()                         // copy matching state (axis) from the input block

  event.recipes.ae2.entropy('minecraft:water')
    .mode('cool')
    .inputFluid('minecraft:water')            // input is a fluid instead of a block
    .outputBlock('minecraft:blue_ice')

  event.recipes.ae2.entropy('minecraft:wheat')
    .mode('heat')
    .inputProperty('age', 7)                  // single accepted value
    .outputBlock('minecraft:wheat')
    .outputProperty('age', 0)
    .drops('2x minecraft:bread')

  event.recipes.ae2.entropy('minecraft:carrots')
    .mode('cool')
    .inputPropertyRange('age', 0, 6)          // inclusive range
    .outputBlock('minecraft:carrots')
    .outputProperty('age', 7)

  event.recipes.ae2.entropy('minecraft:snow')
    .mode('heat')
    .inputProperty('layers', ['1', '2', '3']) // list of accepted values
    .outputFluid('minecraft:water')            // .heat() / .cool() are short for .mode('heat') / .mode('cool')

  // ---- Matter cannon ammo: (ammo[, weight]); weight defaults to 32 (AE2 uses atomic mass)
  event.recipes.ae2.matter_cannon('#c:nuggets/uranium', 238.03)
  event.recipes.ae2.matter_cannon('minecraft:flint')
    .weight(12)

  // ---- Quartz cutting knife: shapeless crafting, the knife takes damage instead of being used up
  event.recipes.ae2.quartz_cutting('4x minecraft:stick', ['ae2:certus_quartz_cutting_knife', '#minecraft:planks'])

  // ---- Storage cell upgrade: (resultCell, inputCell, inputComponent, resultComponent)
  // Crafting the cell with a bigger component swaps them; the old component is given back.
  event.recipes.ae2.storage_cell_upgrade('kubejs:item_storage_cell_1m', 'ae2:item_storage_cell_256k', 'kubejs:cell_component_1m', 'ae2:cell_component_256k')

  // ---- Storage cell disassembly: (items, cell). Shift + right click an empty cell to split it.
  event.recipes.ae2.storage_cell_disassembly(['ae2:item_cell_housing', 'kubejs:cell_component_1m'], 'kubejs:item_storage_cell_1m')

  // ---- Crafting unit transform: (upgradedBlock, upgradeItem). Right click a crafting unit with the item.
  event.recipes.ae2.crafting_unit_transform('ae2:256k_crafting_storage', 'kubejs:cell_component_1m')

  // Normal crafting for the new cell
  event.shaped('kubejs:item_storage_cell_1m', ['GRG', 'RCR', 'III'], {
    G: 'ae2:quartz_glass',
    R: 'minecraft:redstone',
    C: 'kubejs:cell_component_1m',
    I: 'minecraft:iron_ingot'
  })

  // ---- Recipes for the rest of the scripted cells and components (startup script above)
  // 4M component: pressed from the 1M one in the inscriber
  event.recipes.ae2.inscriber('kubejs:cell_component_4m', 'kubejs:cell_component_1m')
    .top('ae2:engineering_processor')
    .bottom('ae2:calculation_processor')
    .press()

  // Cells from a housing + component (same as AE2's own cells, also gives the housing back on disassembly)
  event.shapeless('kubejs:item_storage_cell_4m', ['ae2:item_cell_housing', 'kubejs:cell_component_4m'])
  event.shapeless('kubejs:fluid_storage_cell_1m', ['ae2:fluid_cell_housing', 'kubejs:cell_component_1m'])
  event.recipes.ae2.storage_cell_disassembly(['ae2:item_cell_housing', 'kubejs:cell_component_4m'], 'kubejs:item_storage_cell_4m')
  event.recipes.ae2.storage_cell_disassembly(['ae2:fluid_cell_housing', 'kubejs:cell_component_1m'], 'kubejs:fluid_storage_cell_1m')

  // Tiny cell: a 1k component pressed onto an empty housing
  event.recipes.ae2.inscriber('kubejs:tiny_item_cell', 'ae2:item_cell_housing')
    .top('ae2:cell_component_1k')
    .press()

  // Spatial cells: the next smaller spatial cell + a 128³ spatial component in the inscriber
  event.recipes.ae2.inscriber('kubejs:spatial_storage_cell_64', 'ae2:spatial_storage_cell_16')
    .top('ae2:spatial_cell_component_128')
    .bottom('ae2:engineering_processor')
    .press()
  event.recipes.ae2.inscriber('kubejs:spatial_storage_cell_256', 'ae2:spatial_storage_cell_128')
    .top('ae2:spatial_cell_component_128')
    .bottom('kubejs:spatial_storage_cell_64')
    .press()
})

// ---- Meteorite center: what the mysterious cube gives, or a container instead of the cube.
// Server script (it runs on every /reload, before new chunks generate). Only meteorites generated AFTER this change
// get the container; the loot change applies to every cube that is mined from now on.
// Starts with AE2's own loot: every press of #ae2:inscriber_presses + the guide (the guide not with silk touch).
// (LootJS could edit ae2:blocks/mysterious_cube too; this event is the dedicated, simpler way.)
AE2Events.meteorite(event => {
  event
    .removeItem('ae2:calculation_processor_press') // removing one press splits the press tag into AE2's 4 presses
    .removeItem('ae2:guide')
    .addItem('minecraft:diamond', 2)              // always 2 diamonds
    .addItem('3x minecraft:iron_ingot')           // '<count>x <item>' works too
    .addItem('ae2:sky_dust').count(2, 6)          // random count (inclusive)
    .addItem('minecraft:emerald').chance(0.5)     // 50 % chance
    .replaceItem('ae2:silicon_press', 'ae2:singularity') // keeps the replaced entry's count / chance / weight
    // Weighted pool: .weight(w) moves the entry added last into it; .rolls() picks that many entries by weight
    .addItem('minecraft:nether_star').weight(1)
    .addItem('#c:gems').expand().weight(5)        // a tag: .expand() = one random item of it (without: all of them)
    .addItem('minecraft:golden_apple').count(1, 2).weight(10)
    .rolls(1, 2)                                  // default 1
    // .clear()                                   // removes every entry (also AE2's presses and guide)
    // .silkTouch(false)                          // cube: silk touch no longer gives the cube itself

    // Chest instead of the mysterious cube, filled with the loot above (kjsinfinityextras:chests/ae2_meteorite)
    .useChest()                                   // = .container('minecraft:chest'); .useCube() goes back
    .displayName('Meteorite Cache')               // container name; or .lang('kubejs.ae2.meteorite_cache')
  // .container('minecraft:barrel')               // any block with an inventory (shulker boxes, other mods' crates)
  // .chestLootTable('minecraft:chests/simple_dungeon') // fill the container from another loot table instead

    // Shape of new meteorites (only meteorites generated after the change)
    .meteor_crater(true)                          // false = no crater (and no crater lake) around the meteorite
    .meteor_mysterious(true)                      // false = no mysterious cube (and no container) in the center
    .meteor_budding(true)                         // false = no budding certus quartz of any kind, no quartz buds
    .meteor_quartzblock(true)                     // false = no certus quartz blocks inside
    .meteor_dimension('minecraft:the_end')        // more dimensions: a dimension id, '#biome_tag' or a biome id
})
