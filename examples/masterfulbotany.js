// KubeJS Infinity Extras - Masterful Botany
// Requires: masterfulbotany 1.0.x (and Botania Revived)
// Masterful Botany's runic altar / petal / mana infusion / elven trade recipes use Botania's own types:
// write them with Botania Revived's own KubeJS API (BotaniaEvents.server, see botania.js).

// ============================================================================
// kubejs/server_scripts/masterfulbotany.js
// ============================================================================
ServerEvents.recipes(event => {
  // Mana infuser (Alfheim agglomeration plate): output, ingredients, mana (default 500000)
  event.recipes.masterfulbotany.infuser('minecraft:netherite_ingot', [
    'botania:terrasteel_ingot', 'minecraft:netherite_scrap', 'minecraft:netherite_scrap', 'botania:pixie_dust'
  ], 750000)
    .fromColor(0x3D2B1F)   // colour at the start of the infusion (default 0x0000FF)
    .toColor(0xFF9900)     // colour at the end (default 0x00FF00)

  event.recipes.masterfulbotany.infuser('2x minecraft:echo_shard', ['minecraft:amethyst_shard', 'masterfulbotany:alfsteel_nugget'])
    .mana(200000)

  // Rune ritual: outputs, center item, inputs (thrown around the center), runes?, mana?
  // Runes: .rune(rune, x, z), .consumedRune(rune, x, z) or .runeRing(rune, x, z); x/z are block offsets from the center.
  event.recipes.masterfulbotany.rune_ritual('minecraft:totem_of_undying', 'botania:rune_mana', [
    'minecraft:emerald_block', 'botania:life_essence', 'minecraft:gold_block'
  ])
    .rune('botania:rune_spring', 2, 0)
    .rune('botania:rune_summer', -2, 0)
    .rune('botania:rune_autumn', 0, 2)
    .consumedRune('botania:rune_winter', 0, -2)     // consumed
    .mana(100000)
    .ticks(300)                                     // ritual duration (default 200), alias .time()

  // Several outputs and a ring of four runes
  event.recipes.masterfulbotany.rune_ritual(['minecraft:elytra', 'minecraft:phantom_membrane'], 'masterfulbotany:fimbultyr_tablet', ['minecraft:feather'])
    .runeRing('botania:rune_air', 3, 0)             // (3,0) (-3,0) (0,3) (0,-3)
    .rune('masterfulbotany:asgard_rune', 2, 2)
    .consumedRune('botania:rune_wrath', -2, -2)
    .mana(250000)

  // Special input / output hooks registered by Masterful Botany (e.g. masterfulbotany:wandering_trader,
  // masterfulbotany:mjoellnir). Outputs may be an empty list when a special output is used.
  event.recipes.masterfulbotany.rune_ritual([], 'masterfulbotany:fimbultyr_tablet', ['minecraft:emerald'])
    .runeRing('botania:rune_greed', 2, 2)
    .specialInput('masterfulbotany:wandering_trader')
    .specialOutput('masterfulbotany:mjoellnir')
    .mana(500000)
})
