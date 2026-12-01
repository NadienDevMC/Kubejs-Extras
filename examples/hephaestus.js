// KubeJS Infinity Extras - Hephaestus Forge
// Requires: hephaestus 1.0.x (+ athena)
//
// Startup registries (HephaestusEvents.registry('<category>', event => ...)):
//  - fluids       molten fluids built like the mod's own (fluid + flowing + block + bucket, tinted molten texture)
//  - fuels        melter / smeltery fuels with a heat (data: a melting recipe that names the fluid as fuel)
//  - casts        casting table cast items (+ optional cast creation recipe)
//  - walls        smeltery wall / floor / glass blocks (tags c:smeltery_wall / c:smeltery_floor)
//  - tanks        smeltery tanks (real Hephaestus tanks: 4000 mB, keep their fluid, render it)
//  - drains       smeltery drains and chutes (real Hephaestus drain / chute block entities)
//  - controllers  smeltery controllers (real Hephaestus controller: structure, melting, alloying, GUI)
// Plain names get the "kubejs" namespace. Nothing shows missing textures: everything defaults to Hephaestus' own
// textures and models. Every name has an en_us entry generated from .displayName() or the id; .lang('key') uses your
// own translation key (kubejs/assets/<ns>/lang/<locale>.json) instead.

// ============================================================================
// kubejs/startup_scripts/hephaestus.js
// ============================================================================

// Molten fluids: same fluid type class and properties as Hephaestus' molten metals (lava-like movement, density
// 2000, viscosity 10000, light 10, can't swim / drown). Name them molten_<material> so Hephaestus Tools turns the
// fluid into the tool material hephaestus_tools:<material> when casting parts.
HephaestusEvents.registry('fluids', event => {
  event.create('kubejs:molten_mithril')    // fluid kubejs:molten_mithril, bucket kubejs:molten_mithril_bucket
    .color(0x7FD3E6)                       // tint of the molten texture and bucket (number or 'RRGGBB'); default E06A1A
    .temperature(1700)                     // kelvin; default 1000
    .lightLevel(12)                        // 0-15; default 10
    .density(2500)                         // default 2000
    .viscosity(9000)                       // default 10000 (higher = slower)
    .fuel(1400)                            // also a melter / smeltery fuel with 1400 heat (see 'fuels')
    .displayName('Molten Mithril')         // en_us name; default: title-cased id ("Molten Mithril")

  event.create('kubejs:molten_starmetal')
    .lang('fluid.kubejs.molten_starmetal') // own translation key; the bucket is named "<that translation> Bucket"
    .color('3A2A7A')

  event.create('kubejs:molten_ember')
    .texture('hephaestus:fluid/molten/blaze/still', 'hephaestus:fluid/molten/blaze/flowing') // untinted textures
    .noBucket()                            // any KubeJS fluid option works too (.noBlock(), .type(t => ...)...)
})

// Fuels: Hephaestus has no fuel list; a fluid is a fuel when a melting recipe names it as fuel, and its heat is the
// highest temperature of those recipes. This generates that recipe (by default the fluid's bucket melts into
// 1000 mB of it), so the fluid fuels the melter (tank below) and the smeltery (fuel tank) with that heat.
// Existing fuels can only get hotter this way (lava stays the hottest of its recipes).
HephaestusEvents.registry('fuels', event => {
  event.create('minecraft:water')          // id = the fluid
    .temperature(400)                      // alias .heat(); default 1000
    .melts('minecraft:ice')                // item / #tag melted by the generated recipe; default: the fluid's bucket
    .result('minecraft:water', 250)        // fluid it gives; default 1000 mB of the fuel itself
    .time(60)                              // ticks; default 100

  event.create('kubejs:molten_starmetal')
    .heat(1800)                            // bucket of molten starmetal -> 1000 mB, starmetal fuel gives 1800 heat
})

// Casts: plain items used as the cast of casting recipes (like hephaestus:ingot_cast)
HephaestusEvents.registry('casts', event => {
  event.create('kubejs:wire_cast')         // default texture: hephaestus:item/blank_cast
    .madeFrom('#c:wires')                  // generates the cast creation recipe (pattern item is consumed)
    .madeWith('hephaestus:molten_gold', 90) // default 90 mB of hephaestus:molten_copper
    .coolingTime(80)                       // default 60
    .displayName('Wire Cast')

  event.create('kubejs:blade_cast')
    .lang('item.kubejs.blade_cast')        // own translation key
    .texture('hephaestus:item/plate_cast') // any texture; every KubeJS item option works
})

// Smeltery walls / floors / glass. Hephaestus checks the structure with block tags (c:smeltery_wall accepts floor
// blocks too). Default texture: seared bricks; all KubeJS block options work.
HephaestusEvents.registry('walls', event => {
  event.create('kubejs:scorched_bricks')   // wall (tag c:smeltery_wall) - .wall() is the default
    .texture('hephaestus:block/smeltery/seared/fancy_bricks')
    .displayName('Scorched Bricks')

  event.create('kubejs:scorched_floor')
    .floor()                               // floor (tag c:smeltery_floor, also valid as wall)
    .texture('hephaestus:block/smeltery/seared/paver')
    .hardness(4)

  event.create('kubejs:scorched_glass')
    .glass()                               // see-through; default texture hephaestus:block/smeltery/seared_glass
    .lang('block.kubejs.scorched_glass')
})

// Smeltery tanks: real Hephaestus tanks (4000 mB, keep their fluid when broken, glow, render the fluid).
// They count as tank and wall (tags c:smeltery_tanks + c:smeltery_wall).
HephaestusEvents.registry('tanks', event => {
  event.create('kubejs:scorched_ingot_tank')
    .style('ingot_gauge')                  // 'ingot' (default), 'fuel', 'ingot_gauge', 'fuel_gauge' (Hephaestus models)
    .displayName('Scorched Ingot Gauge')

  event.create('kubejs:scorched_fuel_tank')
    .fuel()                                // shorthand for .style('fuel')
    .texture('side', 'hephaestus:block/smeltery/tank/casting_tank') // retexture: keys 'side', 'top'
})

// Smeltery drains / chutes: real Hephaestus drain (fluid I/O, faucets) and chute (item input) blocks.
// The formed drain shows the smeltery's fluid like the mod's own.
HephaestusEvents.registry('drains', event => {
  event.create('kubejs:scorched_drain')    // drain (default; .drain())
    .bricks('hephaestus:block/smeltery/seared/fancy_bricks') // = .texture('bricks', ...); also 'drain', 'back'

  event.create('kubejs:scorched_chute')
    .chute()                               // chute; texture keys 'top', 'side', 'bricks', 'back'
    .displayName('Scorched Chute')
})

// Smeltery controllers: real Hephaestus controller (structure check, melting, alloying, GUI, renderer)
HephaestusEvents.registry('controllers', event => {
  event.create('kubejs:scorched_controller')
    .bricks('hephaestus:block/smeltery/seared/fancy_bricks') // texture keys 'front', 'bricks', 'back'
    .hardness(4)                           // any KubeJS block option
    .displayName('Scorched Smeltery Controller')
})

// The same builders as types of the normal registries:
StartupEvents.registry('fluid', event => {
  event.create('kubejs:molten_aether', 'hephaestus:molten').color(0xE8E0A0)
})
StartupEvents.registry('item', event => {
  event.create('kubejs:ring_cast', 'hephaestus:cast').madeFrom('minecraft:gold_nugget')
  // plain items used by the recipes below (and by examples/hephaestustools.js)
  event.create('kubejs:mithril_ingot').texture('minecraft:item/iron_ingot').color(0, 0x7FD3E6).tag('c:ingots/mithril')
})
StartupEvents.registry('block', event => {
  event.create('kubejs:mithril_block').texture('minecraft:block/iron_block').tagBoth('c:storage_blocks/mithril')
  event.create('kubejs:dark_bricks', 'hephaestus:smeltery_wall').texture('hephaestus:block/smeltery/seared/tile')
  event.create('kubejs:dark_tank', 'hephaestus:smeltery_tank').style('fuel_gauge')
  event.create('kubejs:dark_drain', 'hephaestus:smeltery_drain')
  event.create('kubejs:dark_controller', 'hephaestus:smeltery_controller')
})

// ============================================================================
// kubejs/server_scripts/hephaestus.js
// Fluids are fluid stacks: Fluid.of('id', amount). Ingots are 90 mB, nuggets 10, blocks 810.
// ============================================================================
ServerEvents.recipes(event => {
  // Melting (melter + smeltery): result fluid, ingredient
  //   .fuel(fluid)        fuel consumed (default Fluid.of('minecraft:lava', 50))
  //   .temperature(n)     heat needed, also the heat this fuel provides (default 800)
  //   .time(ticks)        melting time (default 100)
  //   .damageable(true)   tools/armour melt into less fluid the more damaged they are
  event.recipes.hephaestus.melting(Fluid.of('hephaestus:molten_iron', 90), '#c:ingots/iron')
  event.recipes.hephaestus.melting(Fluid.of('hephaestus:molten_gold', 810), '#c:storage_blocks/gold', 1060, 200)
  event.recipes.hephaestus.melting(Fluid.of('hephaestus:molten_copper', 270), 'minecraft:copper_door')
    .fuel(Fluid.of('hephaestus:molten_blaze', 25))   // molten blaze becomes a fuel with 1200 heat
    .temperature(1200)
    .time(150)
  event.recipes.hephaestus.melting(Fluid.of('hephaestus:molten_iron', 360), 'minecraft:iron_chestplate')
    .damageable(true)

  // Alloying (smeltery): output fluid, input fluids, temperature (default 800)
  event.recipes.hephaestus.alloying(Fluid.of('hephaestus:molten_bronze', 360),
    [Fluid.of('hephaestus:molten_copper', 270), Fluid.of('hephaestus:molten_tin', 90)], 700)
  event.recipes.hephaestus.alloying(Fluid.of('hephaestus:molten_electrum', 180),
    [Fluid.of('hephaestus:molten_gold', 90), Fluid.of('hephaestus:molten_silver', 90)])
    .temperature(1000)

  // Casting table: result item, fluid, cast (optional), cooling time (default 60)
  //   .cast(ingredient)        item that must be on the table (not consumed by default)
  //   .castConsumed(true)      the cast is used up (how casts themselves are made)
  //   .coolingTime(ticks)
  event.recipes.hephaestus.casting_table('minecraft:iron_ingot', Fluid.of('hephaestus:molten_iron', 90), 'hephaestus:ingot_cast', 100)
  event.recipes.hephaestus.casting_table('2x minecraft:gold_nugget', Fluid.of('hephaestus:molten_gold', 20), 'hephaestus:nugget_cast')
    .coolingTime(33)
  event.recipes.hephaestus.casting_table('hephaestus:gear_cast', Fluid.of('hephaestus:molten_copper', 90))
    .cast('#c:gears')
    .castConsumed(true)
  event.recipes.hephaestus.casting_table('minecraft:magma_cream', Fluid.of('hephaestus:molten_blaze', 45))  // no cast

  // Casting basin: result item, fluid, time (default 200); .cast(...) is optional here too
  event.recipes.hephaestus.casting_basin('minecraft:iron_block', Fluid.of('hephaestus:molten_iron', 810), 200)
  event.recipes.hephaestus.casting_basin('minecraft:gilded_blackstone', Fluid.of('hephaestus:molten_gold', 90))
    .cast('minecraft:blackstone')
    .time(120)

  // Entity melting (mobs inside a working smeltery): result fluid, entity, damage per hit (default 2)
  event.recipes.hephaestus.entity_melting(Fluid.of('hephaestus:molten_blaze', 90), 'minecraft:blaze')
  event.recipes.hephaestus.entity_melting(Fluid.of('hephaestus:molten_iron', 36), 'minecraft:iron_golem', 4)
  event.recipes.hephaestus.entity_melting(Fluid.of('minecraft:lava', 45), 'minecraft:magma_cube')
    .damage(3)

  // Removing built-in recipes works as usual
  event.remove('hephaestus:smeltery/alloying/brass')

  // ---- Recipes for the content registered in the startup section
  event.recipes.hephaestus.melting(Fluid.of('kubejs:molten_mithril', 90), '#c:ingots/mithril', 1200)
    .fuel(Fluid.of('hephaestus:molten_blaze', 50))
  event.recipes.hephaestus.casting_table('kubejs:mithril_ingot', Fluid.of('kubejs:molten_mithril', 90), 'hephaestus:ingot_cast')
  event.recipes.hephaestus.casting_basin('kubejs:mithril_block', Fluid.of('kubejs:molten_mithril', 810))
  event.recipes.hephaestus.casting_table('minecraft:chain', Fluid.of('hephaestus:molten_iron', 100), 'kubejs:wire_cast')
  event.recipes.hephaestus.alloying(Fluid.of('kubejs:molten_starmetal', 90),
    [Fluid.of('kubejs:molten_mithril', 90), Fluid.of('hephaestus:molten_ender', 250)], 1500)

  // Casts: a blank cast + the shape
  event.shapeless('kubejs:blade_cast', ['hephaestus:blank_cast', 'minecraft:iron_sword'])
  event.shapeless('kubejs:ring_cast', ['hephaestus:blank_cast', 'minecraft:gold_nugget'])

  // Mithril block <-> ingots
  event.shaped('kubejs:mithril_block', ['MMM', 'MMM', 'MMM'], { M: 'kubejs:mithril_ingot' })
  event.shapeless('9x kubejs:mithril_ingot', ['kubejs:mithril_block'])

  // Scorched smeltery (HephaestusEvents.registry blocks): nether bricks instead of seared bricks
  event.shaped('4x kubejs:scorched_bricks', ['NN', 'NN'], { N: 'minecraft:nether_bricks' })
  event.shaped('4x kubejs:scorched_floor', ['NN', 'NN'], { N: 'kubejs:scorched_bricks' })
  event.shaped('4x kubejs:scorched_glass', [' N ', 'NGN', ' N '], { N: 'kubejs:scorched_bricks', G: 'minecraft:glass' })
  event.shaped('kubejs:scorched_ingot_tank', ['NNN', 'NGN', 'NNN'], { N: 'kubejs:scorched_bricks', G: 'minecraft:glass' })
  event.shaped('kubejs:scorched_fuel_tank', ['NGN', 'GGG', 'NGN'], { N: 'kubejs:scorched_bricks', G: 'minecraft:glass' })
  event.shaped('kubejs:scorched_drain', ['N N', 'N N', 'N N'], { N: 'kubejs:scorched_bricks' })
  event.shaped('kubejs:scorched_chute', ['NNN', '   ', 'NNN'], { N: 'kubejs:scorched_bricks' })
  event.shaped('kubejs:scorched_controller', ['NNN', 'NMN', 'NNN'], { N: 'kubejs:scorched_bricks', M: 'minecraft:magma_block' })

  // Dark smeltery (StartupEvents.registry('block') types): blackstone and seared bricks
  event.shaped('4x kubejs:dark_bricks', ['BS', 'SB'], { B: 'minecraft:polished_blackstone_bricks', S: 'hephaestus:seared_bricks' })
  event.shaped('kubejs:dark_tank', ['DDD', 'DGD', 'DDD'], { D: 'kubejs:dark_bricks', G: 'minecraft:tinted_glass' })
  event.shaped('kubejs:dark_drain', ['D D', 'D D', 'D D'], { D: 'kubejs:dark_bricks' })
  event.shaped('kubejs:dark_controller', ['DDD', 'DMD', 'DDD'], { D: 'kubejs:dark_bricks', M: 'minecraft:magma_block' })
})
