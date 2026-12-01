// KubeJS Infinity Extras - FTB Stuff & Things
// Requires: ftbstuff 21.1.x
//
// FTB Stuff & Things already ships KubeJS schemas for jar, temperature_source, hammer, crook, fusing_machine,
// supercooler, sluice and wooden_basin (event.recipes.ftbstuff.<type>(...)). KubeJS Infinity Extras only adds the one it
// leaves out: the Dripper.

// ============================================================================
// kubejs/server_scripts/ftbstuff.js
// ============================================================================

ServerEvents.recipes(event => {
  // ftbstuff:dripper(output, input, fluid[, chance])
  //   output: block state placed when it works ('minecraft:mud', 'minecraft:campfire[lit=true]')
  //   input:  block below the Dripper (block id, block state or '#tag')
  //   fluid:  fluid inside the Dripper, consumed per attempt
  event.recipes.ftbstuff.dripper('minecraft:mud', 'minecraft:dirt', Fluid.of('minecraft:water', 50))
    .chance(0.25)               // 0..1, default 1
    .consumeFluidOnFail(true)   // also use up the fluid when the chance roll fails (default false)
    .id('kubejs:dripper/dirt_to_mud')

  event.recipes.ftbstuff.dripper('minecraft:clay', '#minecraft:sand', Fluid.of('minecraft:water', 100), 0.1)
    .id('kubejs:dripper/sand_to_clay')

  event.recipes.ftbstuff.dripper('minecraft:crying_obsidian', 'minecraft:obsidian', Fluid.of('minecraft:lava', 250))
    .chance(0.05)
    .id('kubejs:dripper/crying_obsidian')

  // remove the mod's own dripper recipes
  // event.remove({ type: 'ftbstuff:dripper' })
})
