// KubeJS Infinity Extras - Create Crafts & Additions (createaddition 1.7.x, Create 6)
// kubejs/server_scripts/createaddition.js
//
// Recipe types of Create Crafts & Additions (all shown in JEI by C&A's own categories):
//   createaddition:rolling        Rolling Mill (ingot -> rod, plate -> wire)
//   createaddition:charging       Tesla Coil charging
//   createaddition:liquid_burning Liquid Blaze Burner fuels
// C&A has no separate wire-cutting / spool machine recipe type: wires come from the Rolling Mill,
// spools are normal crafting recipes (use event.shaped / event.shapeless for them).
// Create's own types (pressing, mixing, ...) are covered by kubejs-create, not by this addon.

ServerEvents.recipes(event => {
  // ---------------------------------------------------------------------------
  // rolling(result, ingredient)
  // ---------------------------------------------------------------------------
  event.recipes.createaddition.rolling('2x createaddition:copper_wire', '#c:plates/copper')
  event.recipes.createaddition.rolling('createaddition:iron_rod', 'minecraft:iron_ingot')
  event.recipes.createaddition.rolling(['3x minecraft:string'], ['minecraft:white_wool']) // arrays are accepted too

  // ---------------------------------------------------------------------------
  // charging(result, ingredient, energy?, maxChargeRate?)
  // energy: total FE needed (default 4000) - maxChargeRate: FE/t accepted (default 200)
  // ---------------------------------------------------------------------------
  event.recipes.createaddition.charging('minecraft:glowstone_dust', 'minecraft:redstone')        // 4000 FE, 200 FE/t
  event.recipes.createaddition.charging('minecraft:amethyst_shard', 'minecraft:quartz', 20000)  // 20000 FE
  event.recipes.createaddition.charging('minecraft:nether_star', 'minecraft:wither_skeleton_skull')
    .energy(1000000)
    .maxChargeRate(5000) // aliases: .chargeRate(), .max_charge_rate()

  // ---------------------------------------------------------------------------
  // liquid_burning(fluid, burnTime?, superheated?)
  // burnTime: ticks the burner stays lit per fluid amount given (default 12000)
  // superheated: true makes the burner superheated instead of just heated
  // ---------------------------------------------------------------------------
  event.recipes.createaddition.liquid_burning(Fluid.of('minecraft:lava', 1000), 6000)
  event.recipes.createaddition.liquid_burning('1000x #c:crude_oil') // tag fluids
    .burnTime(9600) // aliases: .time(), .burn_time()
  event.recipes.createaddition.liquid_burning(Fluid.of('createaddition:bioethanol', 1000))
    .time(24000)
    .superheated(true)

  // Remove existing ones like any other recipe
  event.remove({ type: 'createaddition:rolling', output: 'createaddition:straw' })
})
