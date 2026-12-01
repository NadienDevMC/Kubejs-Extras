// KubeJS Infinity Extras - Mekanism Generators reactors (Fission Reactor and Fusion Reactor fuels)
// kubejs/server_scripts/mekanism_reactors.js
//
// Mekanism hard-codes its reactor fuels (fissile fuel -> nuclear waste, deuterium + tritium / D-T fuel).
// KubeJS Infinity Extras adds two recipe types so scripts can add more, both shown in JEI:
//   event.recipes.mekanismgenerators.fission(waste, fuel)  -> kjsinfinityextras:fission_fuel
//       (shown in Mekanism's own Fission Reactor category, one entry per coolant)
//   event.recipes.mekanismgenerators.fusion(fuel)          -> kjsinfinityextras:fusion_fuel
//       (shown in the "Fusion Reactor Fuel" category, next to Mekanism's D-T fuel)
//
// Value formats:
//   chemical input  : '1x mekanism:plutonium', '5x #some:chemical_tag'
//   chemical output : '2x mekanism:spent_nuclear_waste'
//   A chemical without "<n>x" defaults to 1000 mB.
//
// The chemicals must already exist (Mekanism's own ones or ones added by another mod).
// Recipes are reloadable with /reload.

ServerEvents.recipes(event => {

    // ------------------------------------------------------------------------------- Fission Reactor

    // fission(waste, fuel): the reactor's fuel tank accepts the fuel; burning <fuel amount> mB makes <waste amount> mB
    // of waste, so only the ratio matters ('2x' waste per '1x' fuel = 2 mB of waste per mB burned).
    // Option: .heat(joules) = heat made per mB burned (default: Mekanism's energyPerFissionFuel config, 1 000 000 J,
    // the same as fissile fuel). More heat boils more coolant per mB, and heats the reactor faster.
    event.recipes.mekanismgenerators.fission('2x mekanism:spent_nuclear_waste', '1x mekanism:plutonium')
        .heat(2500000)

    // Same heat as fissile fuel, normal nuclear waste 1:1
    event.recipes.mekanismgenerators.fission('1x mekanism:nuclear_waste', '1x mekanism:uranium_hexafluoride')

    // A recipe for fissile fuel itself replaces Mekanism's behaviour (here: half the heat, polonium as waste).
    // Mekanism's own fissile fuel entries stay in JEI.
    // event.recipes.mekanismgenerators.fission('1x mekanism:polonium', '1x mekanism:fissile_fuel').heat(500000)

    // -------------------------------------------------------------------------------- Fusion Reactor

    // fusion(fuel): the fuel is piped straight into the reactor (like D-T fuel).
    // Option: .energy(multiplier) = plasma heat per mB burned, D-T fuel = 1 (default 1).
    event.recipes.mekanismgenerators.fusion('mekanism:antimatter')
        .energy(8)

    // .secondFuel(chemical): a fuel pair, like deuterium + tritium. The fuel goes into the reactor's deuterium tank,
    // the second fuel into its tritium tank, and the reactor injects 1 mB of each as 2 mB of the fuel.
    // (A paired fuel can not be piped straight into the reactor; give it its own fusion() recipe for that.)
    event.recipes.mekanismgenerators.fusion('mekanism:hydrogen')
        .secondFuel('mekanism:lithium')
        .energy(0.5)

    // Chemical amounts are not used by fusion recipes.
})
