// KubeJS Infinity Extras - Extended Crafting
// Requires: extendedcrafting 7.0.x (+ cucumber)

// ============================================================================
// kubejs/startup_scripts/extendedcrafting.js
// ============================================================================

// Singularities. Extended Crafting has no singularity registry (it reads them from
// config/extendedcrafting/singularities/*.json), so these are added to its list on every
// recipe reload, synced to clients, given a compressor recipe and shown in JEI.
ExtendedCraftingEvents.registry('singularities', event => {
  event.create('uranium')                // id kubejs:uranium (plain names get the "kubejs" namespace)
    .name('Uranium')                     // en_us name (lang key singularity.kubejs.uranium); default: title-cased id
    .colors(0x4AA43A, 0x2B6122)          // overlay, underlay (numbers or 'RRGGBB' strings)
    .ingredient('#c:ingots/uranium')     // tag or item id that is compressed
    .materialCount(2000)                 // default: Extended Crafting config (singularity_materials_required)
    .inUltimateSingularity(true)         // default true
    .catalyst('extendedcrafting:ultimate_catalyst') // default: config value
    .powerCost(5000000)                  // alias .energy(); default: config value
    .powerRate(5000)                     // FE/t; default: config value

  event.create('kubejs:cobblestone')
    .lang('singularity.kubejs.cobble')   // own translation key (kubejs/assets/kubejs/lang/<locale>.json)
    .color('808080')                     // one colour; the underlay is a darker shade
    .items('minecraft:cobblestone', 'minecraft:cobbled_deepslate')
    .count(10000)

  event.create('kubejs:special')
    .colors('FF00FF', '7F007F')
    .ingredient('minecraft:nether_star') // no name: en_us "Special" is generated from the id
    .inUltimateSingularity(false)
    .noRecipe()                          // no automatic compressor recipe (write one below)
})

// Compressor catalysts ("cores" that go in the compressor's catalyst slot)
ExtendedCraftingEvents.registry('catalysts', event => {
  event.create('kubejs:uranium_catalyst')  // regular KubeJS item builder
    .lang('item.kubejs.uranium_core')      // own translation key; without .lang()/.displayName() the name comes from the id
    .texture('kubejs:item/uranium_catalyst') // default: extendedcrafting:item/basic_catalyst
    .rarity('rare')
})

// Crafting components
ExtendedCraftingEvents.registry('components', event => {
  event.create('kubejs:uranium_component')
    .displayName('Uranium Component')     // default texture: extendedcrafting:item/basic_component
})

// Same items through the normal item registry:
StartupEvents.registry('item', event => {
  event.create('kubejs:void_catalyst', 'extendedcrafting:catalyst')
  event.create('kubejs:void_component', 'extendedcrafting:component')
})

// ============================================================================
// kubejs/server_scripts/extendedcrafting.js
// ============================================================================
ServerEvents.recipes(event => {
  // ---- Recipes for the items registered in the startup section
  event.recipes.extendedcrafting.shaped_table('kubejs:uranium_component', [
    ' U ',
    'UBU',
    ' U '
  ], {
    U: '#c:ingots/uranium',
    B: 'extendedcrafting:basic_component'
  }).tier(1)

  event.recipes.extendedcrafting.shaped_table('kubejs:void_component', [
    'OEO',
    'EAE',
    'OEO'
  ], {
    O: 'minecraft:obsidian',
    E: 'minecraft:ender_pearl',
    A: 'extendedcrafting:advanced_component'
  }).tier(2)

  event.recipes.extendedcrafting.combination('kubejs:void_catalyst', 'extendedcrafting:advanced_catalyst', [
    'kubejs:void_component', 'kubejs:void_component', 'kubejs:void_component', 'kubejs:void_component'
  ])
    .powerCost(1000000)
    .powerRate(10000)
  // Tables: .tier(n) 0 = any table big enough (default), 1 basic 3x3, 2 advanced 5x5, 3 elite 7x7, 4 ultimate 9x9

  // ---- Tier 0: any table that fits the pattern (no .tier())
  event.recipes.extendedcrafting.shaped_table('minecraft:golden_apple', [
    'GGG',
    'GAG',
    'GGG'
  ], {
    G: '#c:ingots/gold',
    A: 'minecraft:apple'
  })

  event.recipes.extendedcrafting.shapeless_table('minecraft:cake', [
    'minecraft:milk_bucket', 'minecraft:sugar', 'minecraft:egg', 'minecraft:wheat'
  ])

  // ---- Tier 1: basic table (3x3)
  event.recipes.extendedcrafting.shaped_table('extendedcrafting:basic_component', [
    'III',
    'IRI',
    'III'
  ], {
    I: '#c:ingots/iron',
    R: '#c:dusts/redstone'
  }).tier(1)

  event.recipes.extendedcrafting.shapeless_table('2x minecraft:netherite_ingot', [
    'minecraft:netherite_scrap', 'minecraft:netherite_scrap', 'minecraft:netherite_scrap',
    'minecraft:netherite_scrap', '#c:ingots/gold', '#c:ingots/gold'
  ]).tier(1)

  // ---- Tier 2: advanced table (5x5)
  event.recipes.extendedcrafting.shaped_table('minecraft:diamond_block', [
    'DDDDD',
    'D   D',
    'D N D',
    'D   D',
    'DDDDD'
  ], {
    D: 'minecraft:diamond',
    N: 'minecraft:nether_star'
  }).tier(2)

  event.recipes.extendedcrafting.shapeless_table('minecraft:totem_of_undying', [
    'minecraft:emerald_block', 'minecraft:emerald_block', 'minecraft:gold_block', 'minecraft:gold_block',
    'minecraft:golden_apple', 'minecraft:golden_apple', 'minecraft:ghast_tear', 'minecraft:ghast_tear',
    'minecraft:nether_star', 'minecraft:armadillo_scute'
  ]).tier(2)

  // ---- Tier 3: elite table (7x7)
  event.recipes.extendedcrafting.shaped_table('minecraft:beacon', [
    'OOOOOOO',
    'OGGGGGO',
    'OG   GO',
    'OG N GO',
    'OG   GO',
    'OGGGGGO',
    'OOOOOOO'
  ], {
    O: 'minecraft:obsidian',
    G: 'minecraft:glass',
    N: 'minecraft:nether_star'
  }).tier(3)

  event.recipes.extendedcrafting.shapeless_table('minecraft:dragon_breath', [
    'minecraft:end_crystal', 'minecraft:end_crystal', 'minecraft:end_crystal', 'minecraft:end_crystal',
    'minecraft:chorus_fruit', 'minecraft:chorus_fruit', 'minecraft:chorus_fruit', 'minecraft:chorus_fruit',
    'minecraft:shulker_shell', 'minecraft:shulker_shell', 'minecraft:popped_chorus_fruit', 'minecraft:popped_chorus_fruit',
    'minecraft:glass_bottle', 'minecraft:ender_eye', 'minecraft:ender_eye', 'minecraft:ender_eye',
    'minecraft:ender_eye', 'minecraft:end_rod', 'minecraft:end_rod', 'minecraft:end_rod',
    'minecraft:end_rod', 'minecraft:purpur_block', 'minecraft:purpur_block', 'minecraft:purpur_block',
    'minecraft:purpur_block', 'minecraft:dragon_head'
  ]).tier(3)

  // ---- Tier 4: ultimate table (9x9)
  event.recipes.extendedcrafting.shaped_table('minecraft:dragon_egg', [
    'NNNNNNNNN',
    'NEEEEEEEN',
    'NE     EN',
    'NE  H  EN',
    'NE HSH EN',
    'NE  H  EN',
    'NE     EN',
    'NEEEEEEEN',
    'NNNNNNNNN'
  ], {
    N: 'minecraft:netherite_block',
    E: 'minecraft:end_stone_bricks',
    H: 'minecraft:dragon_head',
    S: 'minecraft:nether_star'
  }).tier(4)

  event.recipes.extendedcrafting.shapeless_table('16x minecraft:nether_star', [
    'minecraft:wither_skeleton_skull', 'minecraft:wither_skeleton_skull', 'minecraft:wither_skeleton_skull',
    'minecraft:wither_skeleton_skull', 'minecraft:wither_skeleton_skull', 'minecraft:wither_skeleton_skull',
    'minecraft:soul_sand', 'minecraft:soul_sand', 'minecraft:soul_sand', 'minecraft:soul_sand',
    'minecraft:soul_sand', 'minecraft:soul_sand', 'minecraft:soul_sand', 'minecraft:soul_sand',
    'minecraft:netherite_block', 'minecraft:netherite_block', 'minecraft:netherite_block', 'minecraft:netherite_block',
    'minecraft:nether_star', 'minecraft:dragon_breath', 'minecraft:dragon_breath', 'minecraft:dragon_breath',
    'minecraft:dragon_breath', 'minecraft:beacon', 'minecraft:end_crystal', 'minecraft:end_crystal',
    'minecraft:end_crystal', 'minecraft:end_crystal', 'minecraft:totem_of_undying', 'minecraft:totem_of_undying',
    'minecraft:enchanted_golden_apple', 'minecraft:enchanted_golden_apple', 'minecraft:heavy_core'
  ]).tier(4)

  // Combination crafting (crafting core + pedestals): result, core input, pedestal inputs
  event.recipes.extendedcrafting.combination('minecraft:elytra', 'minecraft:phantom_membrane', [
    'minecraft:feather', 'minecraft:feather', 'minecraft:feather', 'minecraft:feather'
  ]).powerCost(500000).powerRate(1000)

  // Compressor: result, 'Nx input' (count required by the compressor), catalyst; .powerCost(value), .powerRate(value)
  event.recipes.extendedcrafting.compressor('minecraft:nether_star', '64x minecraft:wither_skeleton_skull',
    'extendedcrafting:ultimate_catalyst')
    .powerCost(10000000)
    .powerRate(10000)
  event.recipes.extendedcrafting.compressor('kubejs:uranium_catalyst', '1000x #c:ingots/uranium')   // default catalyst: ultimate catalyst
    .catalyst('extendedcrafting:basic_catalyst')
    .powerCost(2000000)

  // Custom compressor recipe for a singularity registered with .noRecipe()
  event.recipes.extendedcrafting.compressor(Item.of('extendedcrafting:singularity', '[extendedcrafting:singularity_id="kubejs:special"]'),
    '16x minecraft:nether_star', 'kubejs:uranium_catalyst')
    .powerCost(20000000)

  // Ender crafter: .craftingTime() / .time() (default: Extended Crafting config value)
  event.recipes.extendedcrafting.shaped_ender_crafter('minecraft:ender_eye', [' P ', 'PBP', ' P '], {
    P: 'minecraft:ender_pearl',
    B: 'minecraft:blaze_powder'
  }).craftingTime(40)
  event.recipes.extendedcrafting.shapeless_ender_crafter('4x minecraft:end_stone', ['minecraft:stone', 'minecraft:ender_pearl']).time(20)

  // Flux crafter: .powerRequired(value) (default 100000) and .powerRate(value)
  event.recipes.extendedcrafting.shaped_flux_crafter('minecraft:beacon', ['GGG', 'GNG', 'OOO'], {
    G: 'minecraft:glass',
    N: 'minecraft:nether_star',
    O: 'minecraft:obsidian'
  })
    .powerRequired(1000000)
    .powerRate(5000)
  event.recipes.extendedcrafting.shapeless_flux_crafter('minecraft:redstone_block', ['minecraft:redstone', 'minecraft:redstone', 'minecraft:redstone', 'minecraft:glowstone_dust']).powerRequired(200000)
})

// ============================================================================
// In-game KubeJS recipe maker (no script needed)
// ============================================================================
// Extended Crafting's creative tab now has a third Recipe Maker next to the "Datapack" and
// "CraftTweaker" ones: tooltip "Type: KubeJS". It is the same extendedcrafting:recipe_maker item
// with the component {type: "KubeJS"}, so it also works from /give:
//   /give @s extendedcrafting:recipe_maker[extendedcrafting:recipe_maker={type:"KubeJS",shapeless:false}]
//
// Recipe creation GUI: right-click the air with it (or a block that does nothing with it) to open it.
//  - Categories: the "< >" arrows at the top left switch between "Extended Crafting", "Vanilla" and one
//    category per supported mod that is installed (AE2, NuclearCraft, Mekanism: More Machine, Mekanism
//    Elements, Hephaestus, Twilight Forest, XyCraft Machines, Ad Astra, Excessive Utilities, Irregular
//    Implements, Create Crafts & Additions, Farming for Blockheads, Enchanted, Agritech: Two / Evolved,
//    Botany Pots, Just Dire Things, Just Dyna Things, FTB Stuff, Masterful Botany, Apotheosis). Mods that
//    are not installed are not listed.
//  - The buttons below pick the machine of the category (8 per page, "< >" under them for more).
//    Hover a button to see the call it writes.
//    Extended Crafting: Basic 3x3, Advanced 5x5, Elite 7x7, Ultimate 9x9 tables, Ender Crafter, Flux
//    Crafter (3x3), Combination (Core slot + up to 49 pedestal items) or Compressor (Input + optional
//    Catalyst), with Shaped/Shapeless and, for tables, "Exact tier" (.tier(n)) or "Any table".
//    Vanilla: shaped / shapeless crafting, furnace, blast furnace, smoker, campfire, stonecutter and
//    smithing table (event.shaped, event.shapeless, event.smelting(...).xp(v).cookingTime(t), ...).
//    Mod machines: the item-based machines of each mod, e.g. AE2 inscriber (Top / Middle / Bottom,
//    "Mode: press / inscribe"), charger, transform and entropy manipulator.
//  - Only the grid cells the machine uses are shown; named slots have a label above them. Put real items
//    from your inventory in them and the result (stack size and components kept) in Output; machines
//    with several results show up to 4 output slots. Everything is given back when the GUI closes or a
//    slot stops being used.
//  - Fields on the right (empty = schema default, not written) become chained methods, e.g.
//    .time(v).energy(v), .cookingTime(v), .powerRequired(v). Fluids and chemicals are typed as
//    "id amount" (several separated by commas where the machine takes a list) and are written the way
//    the mod's example does: Fluid.of('minecraft:water', 1000) or '500x mekanism:oxygen'.
//    Toggles (shaped/shapeless, mode, explosion, ...) are the buttons above Save.
//  - Save writes the recipe (shaped patterns trimmed to the used rows/columns) to
//    kubejs/server_scripts/generated_<namespace of the output>.js (for fluid / chemical-only results,
//    the namespace of that fluid or chemical); the GUI and the chat show the result or what is missing.
//
// Or read an existing machine:
// 1. Fill the grid of a Basic/Advanced/Elite/Ultimate (or Auto) Table, an Ender Crafter or a Flux
//    Crafter, or put the center item on a Crafting Core and the ingredients on its pedestals.
// 2. Hold the KubeJS Recipe Maker in the main hand and the recipe OUTPUT in the off hand
//    (stack size and components are kept, e.g. '4x minecraft:stone').
// 3. Sneak + right-click the air to switch Shaped / Shapeless (same as Extended Crafting's maker).
// 4. Right-click the table / crafter / core. The recipe is written (server side, so it also works on
//    a dedicated server; operators or the singleplayer owner only) to
//      kubejs/server_scripts/generated_<output namespace>.js
//    inside its ServerEvents.recipes(event => { ... }) block (the file and the block are created when
//    missing), and the chat shows the file (click to copy its path). Run /reload to load it.
//
// Same rules as Extended Crafting's Datapack/CraftTweaker exporters: the grid size gives the tier, the
// "useTags" / "useDataComponents" options of config/extendedcrafting-common.toml decide whether an
// ingredient becomes '#tag' or 'item[component=value]' (partial match), and flux recipes get the
// configured power rate. Every recipe gets an id in the kubejs namespace (kubejs:<mod>/<type>/<item>, _2, _3... when
// taken) and an identical recipe is never written twice. Example output:
//
// ServerEvents.recipes(event => {
//   event.recipes.extendedcrafting.shaped_table('minecraft:beacon', [
//     'AAAAA',
//     'ABBBA',
//     'ABCBA',
//     'ABBBA',
//     'AAAAA'
//   ], {
//     A: 'minecraft:obsidian',
//     B: 'minecraft:glass',
//     C: 'minecraft:nether_star'
//   }).tier(2).id('kubejs:extendedcrafting/shaped_table/beacon')
//   event.recipes.extendedcrafting.combination('minecraft:elytra', 'minecraft:phantom_membrane', [
//     'minecraft:feather',
//     'minecraft:feather'
//   ]).id('kubejs:extendedcrafting/combination/elytra')
// })
