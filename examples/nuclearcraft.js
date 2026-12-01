// KubeJS Infinity Extras - NuclearCraft: Neoteric (nuclearcraft)
//
// NuclearCraft already ships its own KubeJS plugin. Its events keep working:
//   NuclearCraftEvents.registerFissionFuel / registerHeatSink / registerParticleSource   (startup)
// KubeJS Infinity Extras adds on top of it:
//   startup  NuclearcraftEvents.registry('<category>', event => ...)
//            categories: plates, rods, gears, radioactive, heat_sinks (heats), coolers, fuels, fluids,
//                        coolants (refrigerants)
//   startup  builder types for StartupEvents.registry: item 'nuclearcraft:plate' / 'nuclearcraft:rod' /
//            'nuclearcraft:gear' / 'nuclearcraft:radioactive', block 'nuclearcraft:cooler', fluid 'nuclearcraft:fluid'
//   server   event.recipes.nuclearcraft.<type>(...) for every NuclearCraft recipe type, with chained options.
//            All recipes made here are real NuclearCraft recipes and show in NuclearCraft's JEI categories
//            (accelerator_coolant has no JEI category in NuclearCraft itself).
//
// Radiation (Nuclear Radiation library): every builder below accepts
//   .radioactive(true)                 -> default isotope nr:pu_239, 3.57e21 atoms (about one Pu-239 isotope item)
//   .radiation('nr:co_60', 1e18)       -> exact isotope + atom count (call several times for several isotopes)
//   isotopes: nr:u_233 u_234 u_235 u_238 pu_238..pu_242 am_241..am_243 cm_243..cm_247 bk_247 bk_248 cf_249..cf_252
//             th_230 th_232 np_236 np_237 co_60 cs_137 sr_90 i_131 ir_192 po_210 ra.. (see nuclear_radiation/isotopes)

// ============================================================================
// kubejs/startup_scripts/nuclearcraft.js  (needs a game restart to change)
// ============================================================================

// NuclearCraft's own startup events still work the same way (startup scripts only):
NuclearCraftEvents.registerHeatSink(event => {
  event.register('iridium', 190, ['#nuclearcraft:moderators', 'osmium_heat_sink'])
})

// Plates (registers kubejs:osmium_plate, used by the pressurizer recipe in the server script below): tags c:plates and c:plates/<material>; a pressurizer recipe #c:ingots/<material> -> plate is generated
// (only loaded while that ingot tag has entries). Default texture: NuclearCraft's iron plate.
NuclearcraftEvents.registry('plates', event => {
  event.create('osmium_plate')                    // material 'osmium' taken from the id
  event.create('kubejs:hot_steel_plate')
    .material('hot_steel')
    .ingot('#c:ingots/steel')                     // other pressurizer input
    .recipeTime(300).recipeEnergy(80)
    .color(0, 0xC04020)                           // KubeJS tint
    .displayName('Hot Steel Plate')
  event.create('plutonium_plate').radioactive(true)
  event.create('silly_plate').noRecipe().texture('kubejs:item/silly_plate')
})

// Rods and gears (NuclearCraft has none of its own): tags c:rods(/x) and c:gears(/x), no recipes.
NuclearcraftEvents.registry('rods', event => {
  event.create('thorium_rod').radiation('nr:th_232', 5e22).texture('kubejs:item/thorium_rod')
})
NuclearcraftEvents.registry('gears', event => {
  event.create('tough_alloy_gear').material('tough_alloy').texture('kubejs:item/tough_alloy_gear')
})

// Radioactive items (radioactive by default) and radiation for content that already exists.
NuclearcraftEvents.registry('radioactive', event => {
  event.create('glowing_shard')                          // default isotope
  event.create('cobalt_source').radiation('nr:co_60', 1e18)
  event.bindItem('minecraft:glowstone_dust', 'nr:sr_90', 1e17)   // id or #tag
  event.bindBlock('#c:storage_blocks/osmium', 'nr:u_238', 1e24)
  event.bindFluid('minecraft:lava', 'nr:cs_137', 1e15)
})

// Fission heat sinks: block nuclearcraft:<name>_heat_sink, a real NuclearCraft heat sink (reactor validation,
// fission designer, JEI placement rules). Rules use NuclearCraft syntax: >N at least, =N exactly, <N less than,
// -N between, ^N in corner, a|b either; ids without namespace are nuclearcraft ids.
NuclearcraftEvents.registry('heat_sinks', event => {
  event.create('osmium')
    .heat(170)
    .rules('fission_reactor_solid_fuel_cell', '#nuclearcraft:moderators>2')
    .texture('kubejs:block/osmium_heat_sink')     // default: NuclearCraft's iron heat sink texture
    .displayName('Osmium Heat Sink')
  event.create('radium').heat(200).rules('osmium_heat_sink').radioactive(true)
  event.modify('water', def => def.heat(70))      // change a built-in heat sink
  event.remove('obsidian')                        // disable a built-in heat sink
})

// Particle accelerator coolers: real NuclearCraft CoolerBlock, used by the linear and ring accelerators.
NuclearcraftEvents.registry('coolers', event => {
  event.create('osmium_cooler')
    .cooling(150)                                 // cooling per tick
    .rules('water_cooler', '#nuclearcraft:rf_amplifiers>2')
    .texture('kubejs:block/osmium_cooler')        // default: NuclearCraft's iron cooler texture
})

// Fission fuels: NuclearCraft creates fuel_<group>_<name> (+ _ox _ni _za _tr), depleted items and molten fluids.
// KubeJS Infinity Extras generates the nuclearcraft:fission_reactor recipes so the fuel burns in the reactor.
NuclearcraftEvents.registry('fuels', event => {
  event.create('osmium', 'leo-190')
    .forgeEnergy(300)      // RF/t
    .heat(70)              // H/t
    .criticality(90)
    .depletion(200)        // seconds
    .efficiency(110)
    .isotopes(190, 192)
    .radioactive(true)
  event.modify('uranium', 'leu-235', def => def.heat(55))
  event.remove('mixed', 'mix-241')
})

// Fluids with NuclearCraft textures: .liquid() (default) .molten() .gas() .steam(), .color(rgb), .temperature(K)
NuclearcraftEvents.registry('fluids', event => {
  event.create('molten_osmium').molten().color(0x8899AA)
  event.create('radon').gas().color(0x88FF88).radioactive(true)
  event.create('heavy_brine').color(0x3366AA).temperature(290).noBucket()
})

// Coolants / refrigerants: registers kubejs:<name> (cold) and kubejs:hot_<name> (hot) and the recipes:
//   .fissionHeat(heatRequired)       nuclearcraft:fission_boiling   (fission reactor coolant)
//   .fusionCooling(coolingRate)      nuclearcraft:fusion_coolant
//   .acceleratorHeat(heatPerMb[, K]) nuclearcraft:accelerator_coolant
//   .heatExchanger(heat)             nuclearcraft:heat_exchanger (hot -> cold)
//   .amount(mB) per operation (default 10). No option at all = fission boiling with heat 100.
NuclearcraftEvents.registry('coolants', event => {
  event.create('cryo_gel')
    .displayName('Cryo Gel')
    .color(0x66CCFF).hotColor(0xFF7733)
    .fissionHeat(150).fusionCooling(2000).acceleratorHeat(600, 20).heatExchanger(120)
  event.create('lithium_coolant')
    .coldFluid('#c:molten_lithium')       // use an existing cold fluid (id or #tag) instead of registering one
    .displayName('Lithium Coolant')       // the hot fluid (kubejs:hot_lithium_coolant) is still registered
    .hotColor(0xFF5522)
    .fissionHeat(300).amount(20)
  // .hotFluid('nuclearcraft:hot_helium') uses an existing hot fluid instead (an id, not a tag; checked at startup)
})
NuclearcraftEvents.registry('refrigerants', event => {
  event.create('freon').color(0xEEEEFF).fusionCooling(1500).cold(f => f.gas())
})

// Builder types usable from KubeJS' own registry event too:
StartupEvents.registry('item', event => {
  event.create('lead_plate_x', 'nuclearcraft:plate').material('lead')
  event.create('uranium_chunk', 'nuclearcraft:radioactive').radiation('nr:u_238', 2e24)
})
StartupEvents.registry('block', event => {
  event.create('tin_cooler_x', 'nuclearcraft:cooler').cooling(120).rules('lapis_cooler>2')
})
StartupEvents.registry('fluid', event => {
  event.create('molten_lead_x', 'nuclearcraft:fluid').molten().color(0x404060)
})

// ============================================================================
// kubejs/server_scripts/nuclearcraft.js  (reload with /reload)
// ============================================================================
// Everything below this line is a server script; everything above it is a startup script.

ServerEvents.recipes(event => {

  // ---------------------------------------------------------------- processors
  // All of them share one form:
  //   event.recipes.nuclearcraft.<type>(outputs, inputs[, time[, energy]])
  //   outputs / inputs: one value or an array mixing items and fluids
  //     items:  'minecraft:iron_ingot', '2x #c:dusts/copper', Item.of('minecraft:diamond', 2)
  //     fluids: Fluid.of('minecraft:water', 250), Fluid.sizedIngredientOf('#c:steam', 100) (fluid tag)
  // Chains: .time(ticks) .energy(rf_per_tick) .fluid(fluidInputs) .itemInputs() .fluidOutputs() .itemOutputs()
  //         .extraOutput(item) .extraFluidOutput(fluid) .extraInput(item) .extraFluid(fluid)   (append one more)
  // NuclearCraft's 6 argument form also works:
  //   event.recipes.nuclearcraft.<type>(itemInputs, fluidInputs, itemOutputs, fluidOutputs, time, energy)
  // Defaults: time 200, energy 50.

  event.recipes.nuclearcraft.alloy_smelter('4x minecraft:copper_ingot', ['3x #c:ingots/tin', 'minecraft:iron_ingot']).time(300).energy(60)
  event.recipes.nuclearcraft.analyzer('minecraft:filled_map', 'minecraft:map').time(1100).energy(500)
  event.recipes.nuclearcraft.assembler('nuclearcraft:basic_processor', ['#c:dusts/redstone', '2x #c:ingots/copper', 'minecraft:quartz']).energy(75)
  event.recipes.nuclearcraft.centrifuge([Fluid.of('minecraft:water', 800), Fluid.of('nuclearcraft:oxygen', 200)], Fluid.of('nuclearcraft:heavy_water', 1000)).energy(90)
  event.recipes.nuclearcraft.chemical_reactor([Fluid.of('nuclearcraft:nitric_oxide', 750)], [Fluid.of('nuclearcraft:ammonia', 350), Fluid.of('nuclearcraft:oxygen', 650)]).time(100).energy(30)
  event.recipes.nuclearcraft.crystallizer('2x minecraft:redstone', Fluid.of('minecraft:lava', 500))
  event.recipes.nuclearcraft.decay_hastener('nuclearcraft:neptunium_237', 'nuclearcraft:americium_241')
  event.recipes.nuclearcraft.electrolyzer([Fluid.of('nuclearcraft:hydrogen', 500), Fluid.of('nuclearcraft:oxygen', 250)], Fluid.of('minecraft:water', 500)).time(100).energy(90)
  event.recipes.nuclearcraft.extractor(['nuclearcraft:cocoa_solids', Fluid.of('nuclearcraft:cocoa_butter', 90)], 'minecraft:cocoa_beans')
  event.recipes.nuclearcraft.fluid_enricher(Fluid.of('nuclearcraft:molten_baratol', 1000), ['#c:dusts/barium_nitrate', Fluid.of('nuclearcraft:molten_tnt', 200)]).energy(80)
  event.recipes.nuclearcraft.fluid_infuser('minecraft:wet_sponge', ['minecraft:sponge', Fluid.of('minecraft:water', 1000)]).energy(60)
  event.recipes.nuclearcraft.fuel_reprocessor(['3x nuclearcraft:uranium_238', 'nuclearcraft:plutonium_239'], 'nuclearcraft:depleted_fuel_uranium_leu_235').time(300)
  event.recipes.nuclearcraft.gas_scrubber(Fluid.of('nuclearcraft:irradiated_borax_solution', 250), Fluid.of('nuclearcraft:borax_solution', 250)).energy(250)
  event.recipes.nuclearcraft.ingot_former('minecraft:gold_ingot', Fluid.of('nuclearcraft:molten_gold', 90))
  event.recipes.nuclearcraft.irradiator('#c:dusts/polonium', '#c:dusts/bismuth').time(400)
  event.recipes.nuclearcraft.isotope_separator(['nuclearcraft:uranium_235', '8x nuclearcraft:uranium_238'], '9x #c:ingots/uranium').time(400)
  event.recipes.nuclearcraft.leacher(Fluid.of('nuclearcraft:aluminum_slurry', 1000), ['#c:ores/aluminum', Fluid.of('nuclearcraft:aqua_regia_acid', 250)])
  event.recipes.nuclearcraft.manufactory('4x minecraft:stick', '#minecraft:planks').time(100).energy(20)
  event.recipes.nuclearcraft.melter(Fluid.of('nuclearcraft:molten_iron', 90), '#c:ingots/iron')
  event.recipes.nuclearcraft.msr_controller('nuclearcraft:depleted_fuel_uranium_leu_235_tr', 'nuclearcraft:fuel_uranium_leu_235_tr').energy(0)
  event.recipes.nuclearcraft.pressurizer('kubejs:osmium_plate', '#c:ingots/osmium')
  event.recipes.nuclearcraft.pump(Fluid.of('minecraft:water', 500), 'minecraft:bucket').time(20).energy(275)
  event.recipes.nuclearcraft.rock_crusher(['#c:dusts/yttrium', '#c:dusts/hafnium'], '32x minecraft:amethyst_block').energy(105)
  event.recipes.nuclearcraft.steam_turbine(Fluid.of('nuclearcraft:exhaust_steam', 100), Fluid.of('nuclearcraft:high_pressure_steam', 100)).time(40).energy(55)
  event.recipes.nuclearcraft.subatomic_liquifier(Fluid.of('nuclearcraft:subliquid_matter', 4050), '#c:storage_blocks/iron').time(800)
  event.recipes.nuclearcraft.supercooler(Fluid.of('nuclearcraft:condensate_water', 1000), Fluid.of('nuclearcraft:exhaust_steam', 1000))

  // Options set later in the chain; .extraOutput appends instead of replacing.
  event.recipes.nuclearcraft.melter([], 'minecraft:obsidian').fluidOutputs(Fluid.of('minecraft:lava', 250)).extraOutput('minecraft:cobblestone').time(400)

  // ---------------------------------------------------------------- fission
  // fission_reactor(output, input) .time(ticks, default 4800) .power(rf_per_tick, default 240) .heat(h, default 50)
  event.recipes.nuclearcraft.fission_reactor('nuclearcraft:depleted_fuel_uranium_leu_235', 'nuclearcraft:fuel_uranium_leu_235').time(4800).power(240).heat(50)
  // fission_boiling(outputFluid, inputFluid) .heat(heat_required, default 100)  - coolant for the fission reactor
  event.recipes.nuclearcraft.fission_boiling(Fluid.of('nuclearcraft:hot_helium', 10), Fluid.of('nuclearcraft:helium', 10)).heat(400)

  // ---------------------------------------------------------------- fusion
  // fusion_reactor(outputs, inputA, inputB) .energy(default 100000) .temperature(optimal K, default 1e9) .time(default 200)
  event.recipes.nuclearcraft.fusion_reactor([Fluid.of('nuclearcraft:helium', 1000)], Fluid.of('nuclearcraft:deuterium', 1000), Fluid.of('nuclearcraft:tritium', 1000))
    .energy(352000).temperature(6.4e8).time(200)
  // fusion_coolant(outputFluid, inputFluid) .cooling(rate, default 1000)
  event.recipes.nuclearcraft.fusion_coolant(Fluid.of('nuclearcraft:nitrogen', 10), Fluid.of('nuclearcraft:liquid_nitrogen', 10)).cooling(1800)

  // ---------------------------------------------------------------- heat exchanger / turbine
  // heat_exchanger(outputFluid, inputFluid) .heat(default 100)
  event.recipes.nuclearcraft.heat_exchanger(Fluid.of('minecraft:water', 10), Fluid.of('nuclearcraft:exhaust_steam', 10)).heat(100)
  // turbine(outputFluid, inputFluid) .power(power_modifier, default 1.0)
  event.recipes.nuclearcraft.turbine(Fluid.of('nuclearcraft:low_pressure_steam', 10), Fluid.of('nuclearcraft:high_pressure_steam', 10)).power(1.2)

  // ---------------------------------------------------------------- nuclear blast (bomb conversions)
  // nuclear_blast(output, input) .chance(0..1, default 1)
  event.recipes.nuclearcraft.nuclear_blast('minecraft:diamond_block', '#c:storage_blocks/coal').chance(0.25)

  // ---------------------------------------------------------------- particle physics
  // Particle methods (target / decay / collision chamber):
  //   .species(id, amount)      add an input particle (decay/target: one input, repeating adds another accepted
  //                             species to it; collision: one more input per call)
  //   .minEnergy(keV) .maxEnergy(keV) .minFocus(f)   -> apply to the last .species()
  //   .particle(id, amount)     add an output particle (focus 1.0 by default)
  //   .focus(f) .particleEnergy(keV)                 -> apply to the last .particle()
  //   .crossSection(default 1.0) .releasedEnergy(keV, default 0; alias .releasedEnergyKev) .priority(default 0)
  // A recipe without any .species() is reported as an error in the KubeJS server log.

  // decay_chamber()
  event.recipes.nuclearcraft.decay_chamber()
    .species('nuclearcraft:pion_plus', 1).minFocus(1.0)
    .particle('nuclearcraft:antimuon', 1).focus(1.0)
    .particle('nuclearcraft:muon_neutrino', 1).focus(1.0)
    .crossSection(0.99)
    .releasedEnergy(34000)

  // target_chamber() or target_chamber(outputs, inputs) with items / fluids like the processors
  event.recipes.nuclearcraft.target_chamber('minecraft:gold_ingot', '#c:ingots/lead')
    .species('nuclearcraft:proton', 1000000).minEnergy(1000).maxEnergy(20000).minFocus(1.0)
    .particle('nuclearcraft:neutron', 1).focus(1.0)
    .crossSection(0.3)
    .releasedEnergy(500)
  event.recipes.nuclearcraft.target_chamber()
    .itemInputs('#c:ingots/aluminum')
    .itemOutputs('nuclearcraft:silicon_gem')
    .species('nuclearcraft:alpha', 2500000).minEnergy(12000).maxEnergy(17500).minFocus(1.0)
    .particle('nuclearcraft:positron', 1)
    .particle('nuclearcraft:neutron', 1)
    .crossSection(0.4)
    .releasedEnergy(568)
    .priority(1)

  // collision_chamber(): one .species() per colliding particle
  event.recipes.nuclearcraft.collision_chamber()
    .species('nuclearcraft:proton', 1).minEnergy(1000).maxEnergy(10000).minFocus(1.0)
    .species('nuclearcraft:neutron', 1).minEnergy(1000).maxEnergy(10000).minFocus(1.0)
    .particle('nuclearcraft:deuteron', 1).focus(1.0)
    .particle('nuclearcraft:photon', 1)
    .crossSection(0.5)
    .releasedEnergy(2200)
    .orderedInputs(false)

  // accelerator_coolant(outputFluid, inputFluid) .heat(heat per mB, default 1000) .minTemperature(K)
  event.recipes.nuclearcraft.accelerator_coolant(Fluid.of('nuclearcraft:nitrogen', 1), Fluid.of('nuclearcraft:liquid_nitrogen', 1))
    .heat(800)
    .minTemperature(77)

  // kugelblitz_chamber(output, input) .timeModifier(default 1.0) .powerModifier(default 1.0)
  event.recipes.nuclearcraft.kugelblitz_chamber('minecraft:ender_eye', 'minecraft:ender_pearl')
    .timeModifier(2.0)
    .powerModifier(1.5)

  // ---------------------------------------------------------------- vanilla furnaces
  // NuclearCraft's "smelting" and "blasting" folders are plain vanilla recipes:
  event.smelting('nuclearcraft:lead_ingot', '#c:dusts/lead')
  event.blasting('nuclearcraft:lead_ingot', '#c:dusts/lead')

  // ---------------------------------------------------------------- recipes for the scripted content (startup script above)
  // osmium_plate, hot_steel_plate and lead_plate_x get their pressurizer recipe automatically (from their ingot tag).
  // NuclearCraft has no plutonium ingots and silly_plate uses .noRecipe(), so those two are added here:
  event.recipes.nuclearcraft.pressurizer('kubejs:plutonium_plate', '4x nuclearcraft:plutonium_239').time(300)
  event.recipes.nuclearcraft.pressurizer('kubejs:silly_plate', 'minecraft:slime_ball')
  // Rods and gears
  event.recipes.nuclearcraft.manufactory('2x kubejs:thorium_rod', '#c:ingots/thorium')
  event.recipes.nuclearcraft.assembler('kubejs:tough_alloy_gear', ['4x #c:ingots/tough_alloy', '#c:nuggets/iron']).energy(75)
  // Radioactive items
  event.recipes.nuclearcraft.irradiator('kubejs:glowing_shard', 'minecraft:amethyst_shard').time(400)
  event.recipes.nuclearcraft.irradiator('kubejs:cobalt_source', '#c:ingots/cobalt').time(400)
  event.recipes.nuclearcraft.pressurizer('kubejs:uranium_chunk', '2x #c:ingots/uranium')
  // Heat sinks (nuclearcraft namespace) and accelerator coolers: an empty frame filled in the assembler
  event.recipes.nuclearcraft.assembler('nuclearcraft:osmium_heat_sink', ['nuclearcraft:empty_heat_sink', '4x #c:dusts/osmium'])
  event.recipes.nuclearcraft.assembler('nuclearcraft:radium_heat_sink', ['nuclearcraft:empty_heat_sink', '4x #c:dusts/radium'])
  event.recipes.nuclearcraft.assembler('kubejs:osmium_cooler', ['nuclearcraft:empty_cooler', '4x #c:dusts/osmium'])
  event.recipes.nuclearcraft.assembler('kubejs:tin_cooler_x', ['nuclearcraft:empty_cooler', '4x #c:dusts/tin'])
  // Osmium LEO-190 fuel (nuclearcraft:fuel_osmium_leo_190 + _ox _ni _za _tr). The fission reactor recipes
  // (fuel -> depleted fuel) are generated by KubeJS Infinity Extras; the variants are made like NuclearCraft's own.
  event.recipes.nuclearcraft.assembler('3x nuclearcraft:fuel_osmium_leo_190', ['8x #c:ingots/osmium', 'nuclearcraft:plutonium_239'])
  event.recipes.nuclearcraft.fluid_infuser('nuclearcraft:fuel_osmium_leo_190_ox', ['nuclearcraft:fuel_osmium_leo_190', Fluid.of('nuclearcraft:oxygen', 100)]).energy(60)
  event.recipes.nuclearcraft.fluid_infuser('nuclearcraft:fuel_osmium_leo_190_ni', ['nuclearcraft:fuel_osmium_leo_190', Fluid.of('nuclearcraft:nitrogen', 100)]).energy(60)
  event.recipes.nuclearcraft.fluid_infuser('nuclearcraft:fuel_osmium_leo_190_za', ['nuclearcraft:fuel_osmium_leo_190', Fluid.of('nuclearcraft:molten_zircaloy', 100)]).energy(60)
  event.recipes.nuclearcraft.assembler('9x nuclearcraft:fuel_osmium_leo_190_tr', ['9x nuclearcraft:fuel_osmium_leo_190', '#c:dusts/graphite', '#c:ingots/pyrolitic_carbon', '#c:ingots/silicon_carbide']).energy(75)
  event.recipes.nuclearcraft.msr_controller('nuclearcraft:depleted_fuel_osmium_leo_190_tr', 'nuclearcraft:fuel_osmium_leo_190_tr').energy(0)

  // Removing NuclearCraft recipes works as usual:
  event.remove({type: 'nuclearcraft:rock_crusher'})
})
