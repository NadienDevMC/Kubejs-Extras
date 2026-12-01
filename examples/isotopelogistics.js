// KubeJS Infinity Extras - Mekanism: Isotope Logistics (nuclearentangloporter)
//
// The mod has no recipe types and no data pack registries or data maps: the Radiological Encapsulator, Isotopic
// Phase Controller and Chemical Reconstitution Chamber work with ANY radioactive Mekanism chemical (radioactivity is a
// chemical attribute; add new radioactive chemicals with KubeJS Mekanism). Its own recipes are vanilla crafting
// (event.shaped / event.shapeless) and one mekanism:metallurgic_infusing (add it with event.custom({...}) or any Mekanism KubeJS addon).
//
// What KubeJS Infinity Extras adds is the IsotopeLogistics binding (all script types), to build filled radioisotope capsules
// (their contents are data components, so they can not be written as a plain item id):
//   IsotopeLogistics.capsule(chemical)               active capsule filled with the chemical (always full: capsuleCapacity() mB)
//   IsotopeLogistics.capsule(chemical, phaseLocked)  phaseLocked = true -> phase-locked (stabilized) capsule
//   IsotopeLogistics.capsuleCapacity()               capsule capacity in mB (other amounts are set to it)
//   IsotopeLogistics.contents(stack)                 ChemicalStack inside a capsule
//   IsotopeLogistics.radiation(stack)                radiation of a capsule
//   IsotopeLogistics.isActive(stack) / isPhaseLocked(stack)
// Chemical formats: 'mekanism:polonium' (1000 mB), '500x mekanism:polonium'

// =====================================================================================================
// server_scripts/isotopelogistics.js
// =====================================================================================================
ServerEvents.recipes(event => {
    // A filled, phase-locked polonium capsule as a crafting result (capsules work as results; as ingredients only the item is matched)
    event.shaped(IsotopeLogistics.capsule('1000x mekanism:polonium', true), [
        'LPL',
        'PCP',
        'LPL'
    ], {
        L: '#c:ingots/lead',
        P: 'mekanism:pellet_polonium',
        C: 'nuclearentangloporter:empty_containment_capsule'
    })
})

// Reading capsules at runtime
ItemEvents.rightClicked('nuclearentangloporter:active_radioisotope_capsule', event => {
    const stack = event.item
    const chemical = IsotopeLogistics.contents(stack)
    event.player.tell(`${chemical.amount} mB of ${chemical.chemical}, ` +
        `${IsotopeLogistics.radiation(stack)} Sv/h, phase locked: ${IsotopeLogistics.isPhaseLocked(stack)}`)
})
