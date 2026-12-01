// KubeJS Infinity Extras - Irregular Implements (irregular_implements)
//
// Value formats used below:
//   item input  : 'minecraft:vine', '#c:slime_balls', 'minecraft:potion[potion_contents={potion:"minecraft:water"}]'
//   item output : 'irregular_implements:imbue_fire', '2x minecraft:diamond'
//
// Imbuing is the only data-driven recipe type of the mod. Its other serializers (apply_luminous_powder,
// apply_spectre_anchor, custom_crafting_table, divining_rod, set_diaphanous_block, invert_diaphanous_block,
// lubricate_boot, wash_boot, set_emerald_compass_player, set_golden_compass_position, set_portkey_disguise) are
// special crafting recipes with no data fields, and the mod has no data pack registries or data maps of its own.
// Its crafting recipes are vanilla ones (event.shaped / event.shapeless).

// =====================================================================================================
// server_scripts/irregularimplements.js
// =====================================================================================================
ServerEvents.recipes(event => {

    // Imbuing Station: imbuing(output, center_ingredient, outer_ingredients)
    // The center item goes in the middle slot (the mod uses a water bottle); 1 to 3 outer items, matched in any order.
    event.recipes.irregular_implements.imbuing('irregular_implements:imbue_experience',
        'minecraft:potion[potion_contents={potion:"minecraft:water"}]',
        ['minecraft:experience_bottle', '#c:gems/lapis', '#c:dusts/glowstone'])

    // Any ingredient works as the center, and fewer outer items are fine
    event.recipes.irregular_implements.imbuing('2x minecraft:glow_berries', 'minecraft:sweet_berries', ['#c:dusts/glowstone'])
    event.recipes.irregular_implements.imbuing('minecraft:enchanted_golden_apple', 'minecraft:golden_apple',
        ['#c:storage_blocks/gold', 'minecraft:nether_star'])
})
