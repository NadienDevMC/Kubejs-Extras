// KubeJS Infinity Extras - Ad Astra (ad_astra)
//
// Value formats used below:
//   item input   : 'minecraft:iron_ingot', '#c:ingots/iron'
//   item output  : 'ad_astra:steel_ingot', '2x ad_astra:steel_plate', Item.of('ad_astra:steel_plate', 2)
//   sized input  : '64x #c:plates/iron' (space station materials)
//   fluid input  : '100x #minecraft:water', '25x ad_astra:oxygen', Fluid.of('ad_astra:oil', 5)   (mB)
//   fluid output : '4x ad_astra:oxygen', Fluid.of('ad_astra:fuel', 5)                          (mB)
//
// Ad Astra itself ships no KubeJS support. "Ad Astra: Planets" has its own plugin (AdAstraPlanetsEvents.rocketLaunch /
// rocketBoard / planetArrival and event.recipes.adastraplanets.*), which is independent from everything below.

// =====================================================================================================
// startup_scripts/adastra.js
// =====================================================================================================
// Planets are data driven (data/<ns>/planets/<id>.json). The dimension must already exist (vanilla, another mod or a
// data pack): this only makes Ad Astra treat it as a planet (rocket destination, gravity, oxygen, temperature...).
// Re-using an existing id (e.g. 'ad_astra:mars') overrides that planet.
AdAstraEvents.registry('planets', event => {
    // Every option, with its default in the comment
    event.create('kubejs:the_end_planet')
        .dimension('minecraft:the_end')            // default: the planet id
        .name('The End')                           // en_us name (lang key planet.<dimension ns>.<dimension path>); default: title-cased dimension
        .oxygen(false)                             // default true
        .temperature(-40)                          // degrees Celsius, default 20
        .gravity(4.5)                              // m/s^2, default 9.807
        .solarPower(8)                             // solar panel output, default 16
        .solarSystem('ad_astra:solar_system')      // default 'ad_astra:solar_system'
        .orbit('ad_astra:earth_orbit')             // optional orbit dimension (space stations)
        .tier(3)                                   // rocket tier needed, default 1
        .additionalLaunchDimension('minecraft:the_nether') // launching from here counts as this planet

    // Replace the whole extra launch dimension list at once
    event.create('kubejs:overworld_copy')
        .dimension('minecraft:overworld')
        .lang('planet.kubejs.overworld_copy')      // own translation key, copied to planet.minecraft.overworld for every locale
        .additionalLaunchDimensions(['minecraft:the_nether', 'minecraft:the_end'])

    // Override a built-in planet: Mars becomes breathable
    event.create('ad_astra:mars')
        .dimension('ad_astra:mars')
        .oxygen(true)
        .temperature(-65)
        .gravity(3.72076)
        .solarPower(12)
        .orbit('ad_astra:mars_orbit')
        .tier(2)
})

// =====================================================================================================
// server_scripts/adastra.js
// =====================================================================================================
ServerEvents.recipes(event => {

    // Compressor: compressing(result, ingredient[, cookingTime, energy])
    // Options: .cookingTime(ticks) (default 100, alias .time), .energy(FE per tick) (default 20)
    event.recipes.ad_astra.compressing('ad_astra:steel_plate', '#c:ingots/steel')
    event.recipes.ad_astra.compressing('9x ad_astra:desh_plate', '#c:storage_blocks/desh').cookingTime(800).energy(40)
    event.recipes.ad_astra.compressing('ad_astra:iron_plate', 'minecraft:iron_ingot', 60, 10)

    // Etrionic Blast Furnace (alloying mode): alloying(result, ingredients[, cookingTime, energy]) - 1 to 4 ingredients
    // Options: .cookingTime(ticks) (default 100), .energy(FE per tick) (default 20)
    event.recipes.ad_astra.alloying('2x ad_astra:steel_ingot', ['minecraft:iron_ingot', 'minecraft:iron_ingot', '#minecraft:coals'])
    event.recipes.ad_astra.alloying('ad_astra:calorite_ingot', ['#c:ingots/ostrum', '#c:gems/diamond']).cookingTime(200).energy(60)

    // Cryo Freezer: cryo_freezing(fluid_result, ingredient[, cookingTime, energy])
    // Options: .cookingTime(ticks) (default 120), .energy(FE per tick) (default 40)
    event.recipes.ad_astra.cryo_freezing('50x ad_astra:cryo_fuel', 'minecraft:snow_block')
    event.recipes.ad_astra.cryo_freezing(Fluid.of('ad_astra:cryo_fuel', 200), 'minecraft:packed_ice').cookingTime(240).energy(80)

    // Fuel Refinery: refining(fluid_result, fluid_input[, cookingTime, energy])
    // Options: .cookingTime(ticks) (default 1), .energy(FE per tick) (default 30)
    event.recipes.ad_astra.refining('5x ad_astra:fuel', '10x #c:oil')
    event.recipes.ad_astra.refining('10x ad_astra:fuel', '5x minecraft:lava').energy(60)

    // Oxygen Loader: oxygen_loading(fluid_result, fluid_input[, cookingTime, energy])
    // Options: .cookingTime(ticks) (default 1), .energy(FE per tick) (default 30)
    event.recipes.ad_astra.oxygen_loading('10x ad_astra:oxygen', '100x #c:water')
    event.recipes.ad_astra.oxygen_loading('25x ad_astra:oxygen', '25x ad_astra:oxygen', 1, 15)

    // NASA Workbench: nasa_workbench(result, ingredients) - exactly 14 ingredients, in GUI slot order:
    // nose cone, 6 body blocks, fin, 2 tanks, fin, fin, engine, fin
    event.recipes.ad_astra.nasa_workbench('ad_astra:tier_1_rocket', [
        'ad_astra:rocket_nose_cone',
        '#c:storage_blocks/iron', '#c:storage_blocks/iron', '#c:storage_blocks/iron',
        '#c:storage_blocks/iron', '#c:storage_blocks/iron', '#c:storage_blocks/iron',
        'ad_astra:rocket_fin',
        'ad_astra:steel_tank', 'ad_astra:steel_tank',
        'ad_astra:rocket_fin', 'ad_astra:rocket_fin',
        'ad_astra:steel_engine',
        'ad_astra:rocket_fin'
    ])

    // Space station: space_station_recipe(dimension, ingredients[, structure])
    // Options: .structure(id) (default 'ad_astra:space_station', the structure template placed in the orbit)
    event.recipes.ad_astra.space_station_recipe('ad_astra:moon_orbit', [
        '32x #c:plates/iron',
        '16x #c:ingots/steel',
        '8x #c:plates/desh'
    ])
    event.recipes.ad_astra.space_station_recipe('ad_astra:mars_orbit', ['64x #c:plates/steel', '32x #c:ingots/ostrum'])
        .structure('ad_astra:space_station')
})
