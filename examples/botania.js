// KubeJS Infinity Extras - Botania Revived
// Requires: botania (Botania Revived 2.0.x)
//
// Botania Revived already ships its own KubeJS events, which keep working:
//   BotaniaEvents.registry(event => event.rune('kubejs:rune_x'))        (startup, plain rune items)
//   BotaniaEvents.server(event => event.runicAltar(output, inputs)...)  (server, its own recipe API)
// KubeJS Infinity Extras only adds registries: rune item builders and brews.

// ============================================================================
// kubejs/startup_scripts/botania.js
// ============================================================================

// Runes: RuneItem (the runic altar gives them back after crafting) tagged #botania:runes
BotaniaExtrasEvents.registry('runes', event => {
  event.create('rune_light')                    // id kubejs:rune_light
    .displayName('Rune of Light')
    .texture('kubejs:item/rune_light')          // default: botania:item/rune_mana

  event.create('kubejs:rune_shadow')
})

// Same thing through the normal item registry:
StartupEvents.registry('item', event => {
  event.create('kubejs:rune_storm', 'botania:rune')
})

// Brews (registry botania:brews): usable in vials, flasks, incense sticks and the tainted blood pendant
BotaniaExtrasEvents.registry('brews', event => {
  event.create('kubejs:brew_of_vigor')
    .displayName('Vigor')
    .cost(500)                                  // mana per brew (alias .mana())
    .color(0xE0B050)                            // optional, default: mixed from the effects
    .effect('minecraft:haste', 1800, 1)         // effect, duration (ticks), amplifier (0 = I)
    .effect('minecraft:speed', 1800)

  event.create('kubejs:brew_of_shadows')
    .cost(800)
    .effect('minecraft:invisibility', 3600)
    .noBloodPendant()                           // can't go in the tainted blood pendant
    .noIncense()                                // can't go in incense sticks
})

// Same thing through the normal registry event:
StartupEvents.registry('botania:brews', event => {
  event.create('kubejs:brew_of_leaping').cost(300).effect('minecraft:jump_boost', 1800, 1)
})


// Recipes (mana infusion, runic altar, petal apothecary, elven trade, pure daisy, brewery, terra plate, orechid,
// marimorphosis...) are written with Botania Revived's own KubeJS API (BotaniaEvents.server);
// the runes and brews registered above can be used in them like any other item / brew.

// ============================================================================
// kubejs/server_scripts/botania.js
// ============================================================================
// Recipes for the runes and brews above, with Botania Revived's own API:
//   event.runicAltar(output, inputs).mana(n)   event.brew(brewId, inputs)
BotaniaEvents.server(event => {
  event.runicAltar('kubejs:rune_light', ['botania:rune_mana', 'minecraft:glowstone_dust', 'minecraft:glowstone_dust', 'botania:manasteel_ingot']).mana(8000)
  event.runicAltar('kubejs:rune_shadow', ['botania:rune_mana', 'minecraft:ink_sac', 'minecraft:ink_sac', 'botania:manasteel_ingot']).mana(8000)
  event.runicAltar('kubejs:rune_storm', ['botania:rune_air', 'botania:rune_water', 'minecraft:lightning_rod', 'botania:mana_pearl']).mana(12000)

  event.brew('kubejs:brew_of_vigor', ['minecraft:nether_wart', 'minecraft:sugar', 'minecraft:gold_nugget', 'minecraft:redstone'])
  event.brew('kubejs:brew_of_shadows', ['minecraft:nether_wart', 'minecraft:fermented_spider_eye', 'minecraft:ink_sac'])
  event.brew('kubejs:brew_of_leaping', ['minecraft:nether_wart', 'minecraft:rabbit_foot', 'minecraft:feather'])
})
