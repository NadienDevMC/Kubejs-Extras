// KubeJS Infinity Extras - Mekanism addons (Mekanism: More Machine, Mekanism Elements, Mekanism Extras)
//
// Value formats used below:
//   item input      : 'minecraft:dirt', '3x minecraft:dirt', '#c:ingots/iron', '2x #c:gems'
//   item output     : 'minecraft:diamond', '4x minecraft:diamond', Item.of('minecraft:diamond', 4)
//   fluid input     : '50x minecraft:water', Fluid.of('minecraft:water', 50)  (mB)
//   chemical input  : '250x mekanism:hydrogen', '10x #some:chemical_tag'
//   chemical output : '500x mekanism:oxygen'
//   A chemical without "<n>x" defaults to 1000 mB.
//
// Mekanism's own recipe types (mekanism:enriching, mekanism:oxidizing, mekanism:reaction, ...) that these addons'
// machines also use are not covered here: write them with event.custom({ type: 'mekanism:enriching', ... }).

// =====================================================================================================
// server_scripts/mekanism_addons.js
// =====================================================================================================
ServerEvents.recipes(event => {

    // ---------------------------------------------------------------- Mekanism: More Machine (mekmm)

    // Planting Station: planting(main_output, item_input, chemical_input)
    // Options: .secondaryOutput(item) + .secondaryChance(0..1] (set both, the mod requires the chance when there is a
    // secondary output), .perTickUsage(bool) (default true: the chemical amount is used every tick, so keep it small).
    event.recipes.mekmm.planting('6x minecraft:melon_slice', 'minecraft:melon_seeds', '1x mekmm:nutrient_solution')
    event.recipes.mekmm.planting('9x minecraft:potato', 'minecraft:potato', '1x mekmm:nutrient_solution')
        .secondaryOutput('minecraft:poisonous_potato')
        .secondaryChance(0.25)
    // Same thing with the 5-argument constructor and a one-shot chemical cost:
    event.recipes.mekmm.planting('4x minecraft:wheat', 'minecraft:wheat_seeds', '100x mekmm:nutrient_solution',
        '2x minecraft:wheat_seeds', 0.5)
        .perTickUsage(false)

    // Recycler: recycler(output, input[, chance]); chance in (0, 1], default 1
    event.recipes.mekmm.recycler('mekmm:scrap', '#minecraft:logs', 0.2)
    event.recipes.mekmm.recycler('minecraft:iron_nugget', 'minecraft:chain').chance(0.5)

    // CNC Stamper: stamper(output, input, mold)  (the mold is not consumed by the machine)
    event.recipes.mekmm.stamper('4x minecraft:iron_bars', 'minecraft:iron_ingot', 'minecraft:iron_trapdoor')

    // CNC Lathe and CNC Rolling Mill: lathe(output, input) / rolling_mill(output, input)
    event.recipes.mekmm.lathe('4x minecraft:stick', '#minecraft:planks')
    event.recipes.mekmm.rolling_mill('3x minecraft:iron_bars', '2x minecraft:iron_ingot')

    // Presser: pressing(output, primary_input, secondary_input, tertiary_input)
    event.recipes.mekmm.pressing('minecraft:diamond', '9x minecraft:coal_block', 'minecraft:obsidian', '4x #c:dusts/redstone')

    // --------------------------------------------------------- Mekanism Elements (mekanismelements)

    // Adsorption Separator: adsorption(chemical_output, item_input, fluid_input)
    event.recipes.mekanismelements.adsorption('400x mekanismelements:beryllium',
        'mekanismelements:high_performance_adsorbent_beryllium', '50x mekanismelements:seawater')

    // Chemical Demolition Machine: chemical_demolition(main_output, secondary_output, item_input, chemical_input)
    // (both outputs are required by the mod)
    event.recipes.mekanismelements.chemical_demolition('8x minecraft:iron_ingot', '2x minecraft:redstone',
        'minecraft:piston', '5x mekanismelements:seawater')

    // Infinity Ore Reprocessing: infinity_ore_reprocessing(output, item_input, chemical_input)
    event.recipes.mekanismelements.infinity_ore_reprocessing('16x mekanism:dust_osmium',
        '#c:ingots/osmium', '9500x mekanismelements:seawater')

    // Radiation Irradiator: radiation_irradiating(chemical_output, item_input, chemical_input)
    event.recipes.mekanismelements.radiation_irradiating('250x mekanism:polonium',
        'mekanismelements:pellet_neutron_source', '4x mekanism:plutonium')

    // Removing / replacing works like any other type:
    // event.remove({ type: 'mekmm:planting', output: 'minecraft:bamboo' })
    // event.remove({ type: 'mekanismelements:adsorption' })

    // ------------------------------------------------------------ Mekanism Extras (mekanism_extras)
    // Mekanism Extras has no recipe types of its own: its machines run Mekanism recipes, e.g.
    // event.custom({ type: 'mekanism:enriching', input: { count: 1, item: 'minecraft:coal_block' }, output: { count: 2, id: 'minecraft:diamond' } })
})

// =====================================================================================================
// startup_scripts/mekanism_addons.js  (Mekanism: More Machine data maps; merged with the mod's defaults)
// =====================================================================================================

// Replicator costs (Item / Fluid / Chemical Replicator). Ids may be tags with '#'.
MekmmEvents.registry('replicator', event => {
    // item(idOrTag, uuAmount)                                  uu: 1-10000 mB of UU matter per item
    event.item('minecraft:diamond', 50)
    event.item('#c:gems', 20)
    event.removeItem('minecraft:dragon_egg')

    // fluid(idOrTag, inputAmount, uuAmount, outputAmount)      input 1-5000, uu 1-10000, output 1-10000 (mB)
    event.fluid('minecraft:lava', 1000, 2, 500)
    event.removeFluid('#c:water')

    // chemical(idOrTag, inputAmount, uuAmount, outputAmount)   all 1-10000 (mB)
    event.chemical('mekanism:hydrogen', 1000, 1, 500)
    event.removeChemical('mekanism:antimatter')
})

// Fluids burnt by the solar heat generator: add(idOrTag, consumption mB, generationModifier > 0)
MekmmEvents.registry('solar_heat_fluid', event => {
    event.add('minecraft:lava', 50, 2.0)
    event.remove('minecraft:water')
})

// Mekanism Elements / Mekanism Extras gases are Mekanism chemicals: new ones are registered with KubeJS Mekanism,
// e.g. StartupEvents.registry('mekanism:chemical', event => event.create('kubejs:my_gas').tint(0x55AAFF).gaseous())
