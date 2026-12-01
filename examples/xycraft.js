// KubeJS Infinity Extras - XyCraft (xycraft_core / xycraft_world / xycraft_machines / xycraft_override)
//
// Only XyCraft Machines registers recipe types in 0.7.53, so every schema lives under
// event.recipes.xycraft_machines.<type>. XyCraft World / Override / Core only ship vanilla crafting,
// stonecutting and smelting recipes (use the normal event.shaped / event.stonecutting / ... for those).
// There are no startup scripts for XyCraft.
//
// Value formats used below:
//   item              : 'minecraft:cobblestone', '#c:cobblestones', '2x minecraft:sand'
//   fluid             : Fluid.of('minecraft:water', 100)
//   block rule        : 'minecraft:stone'                 -> exact block
//                       '#minecraft:logs'                 -> block tag
//                       'minecraft:furnace[lit=true]'     -> block with these properties (others ignored)
//   other rules are chained methods: .adjacentFluid(fluid), .catalystFluid(fluid) (fluid id or '#tag'),
//                       .adjacentProperty(name, value), .catalystProperty(name, value) (any block with that property),
//                       .targetState(s), .adjacentState(s), .catalystState(s) (EXACT block state, every property)
//   ticks             : .ticks(n) (aliases .time(n), .duration(n)); extractor default 30

// =====================================================================================================
// kubejs/server_scripts/xycraft.js
// =====================================================================================================
ServerEvents.recipes(event => {

    // -------------------------------------------------------------------------------------------- extractor
    // extractor(output, targetRule): block the Extractor is attached to -> output
    //   .adjacent(rule)          a block next to the target must match (repeatable; each rule needs its own block)
    //   .adjacentFluid(fluid)    same, for a fluid: 'minecraft:water', '#c:water', Fluid.of(...)
    //   .catalyst(rule)          the Extractor's catalyst block must match this rule
    //   .catalystFluid(fluid)    same, for a fluid
    //   .adjacentProperty(n, v)  a block next to the target with that property value (repeatable)
    //   .catalystProperty(n, v)  the catalyst block must have that property value
    //   .targetState(s) / .adjacentState(s) / .catalystState(s)  exact block state ('minecraft:furnace[facing=north,lit=true]')
    //   .waterloggedFluid(id)    fluid type the Extractor must be waterlogged with ('minecraft:water')
    //   .validDirection(dir)     side it may be attached on (repeatable): down, up, north, south, west, east
    //   .validDirections([...])  replaces the whole list (default: all sides)
    //   .hidden() / .hidden(b)   hide from JEI/EMI
    event.recipes.xycraft_machines.extractor('minecraft:amethyst_shard', 'minecraft:budding_amethyst')
        .adjacentFluid('minecraft:water')
        .ticks(1200)

    event.recipes.xycraft_machines.extractor('minecraft:chorus_fruit', 'minecraft:end_stone')
        .catalyst('#xycraft:chorus_stem')
        .validDirection('up')
        .ticks(200)

    event.recipes.xycraft_machines.extractor('minecraft:cobblestone', 'minecraft:stone')
        .adjacentFluid('#c:lava')
        .adjacentFluid('#c:water')
        .adjacent('minecraft:furnace[lit=true]')
        .validDirections(['north', 'south', 'east', 'west'])

    event.recipes.xycraft_machines.extractor(Fluid.of('minecraft:water', 50), '#minecraft:leaves')
        .catalystFluid('minecraft:water')
        .waterloggedFluid('minecraft:water')
        .hidden()
        .time(30)

    event.recipes.xycraft_machines.extractor('minecraft:glowstone_dust', 'minecraft:redstone_lamp')
        .targetState('minecraft:redstone_lamp[lit=true]')   // exact state
        .adjacentProperty('powered', 'true')                // any powered block next to it

    // -------------------------------------------------------------------------------------------- isolator
    // isolator(xynergy, targetRule): Xynergy produced by isolating the block; .xynergy(n) / .energy(n) change it
    event.recipes.xycraft_machines.isolator(5000, 'minecraft:magma_block')
    event.recipes.xycraft_machines.isolator(20000, '#c:storage_blocks/redstone')

})
