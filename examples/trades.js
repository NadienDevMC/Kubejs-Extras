// KubeJS Infinity Extras - Villager and wandering trader trades (vanilla, no other mod needed)

// ============================================================================
// kubejs/server_scripts/trades.js
// NeoForge rebuilds the trade tables on every server data load (world start and /reload) and these events run
// while that happens, so /reload applies changes without duplicating trades. Villagers keep the offers they already
// rolled; new levels and new villagers / wandering traders use the new tables.
// ============================================================================

// Every trade in one place: each trade says who sells it.
// .profession(...) picks the villagers (vanilla or modded; without it, every profession).
// .wanderingTrader(true) = only wandering traders sell it (the level and .profession() are ignored).
TradeEvents.villager('villager', event => {
  event.add(2, '2x minecraft:emerald', 'minecraft:golden_carrot')   // level, price, output
    .secondInput('minecraft:carrot')     // second item the player gives
    .maxUses(12)                         // uses before restocking (default 12)
    .xp(5)                               // villager xp per use (default 1)
    .priceMultiplier(0.05)               // demand / reputation price effect (default 0.05)
    .profession('minecraft:farmer')

  event.add(3, '8x minecraft:emerald', 'minecraft:name_tag')
    .profession('minecraft:librarian', 'minecraft:cartographer')

  event.add(5, '64x minecraft:emerald', 'minecraft:nether_star')   // every profession
    .maxUses(1)
    .xp(30)

  event.add(1, '5x minecraft:emerald', 'minecraft:diamond')
    .maxUses(3)
    .wanderingTrader(true)
    .rare()                              // wandering trader rare pool (one rare trade per trader)

  event.add(1, 'minecraft:emerald', '4x minecraft:glow_berries')
    .wanderingTrader(true)
})

// One profession, with removals. Levels: 1 novice, 2 apprentice, 3 journeyman, 4 expert, 5 master.
// Works with any registered profession, including modded ones and the ones made with
// StartupEvents.registry('villager_profession', ...).
TradeEvents.villager('minecraft:farmer', event => {
  event.add(2, '2x minecraft:emerald', 'minecraft:golden_carrot')   // level, price, output
    .secondInput('minecraft:carrot')     // second item the player gives
    .maxUses(12)                         // uses before restocking (default 12)
    .xp(5)                               // villager xp per use (default 1)
    .priceMultiplier(0.05)               // demand / reputation price effect (default 0.05)

  event.add(1, 'minecraft:wheat_seeds', '3x minecraft:bone_meal')

  event.removeByOutput('minecraft:bread')    // id, '#tag' or /regex/, every level
  event.removeByOutput(3, '#c:crops')        // only level 3
  event.removeByInput('minecraft:pumpkin')   // trades that ask for pumpkins
})

TradeEvents.villager('minecraft:librarian', event => {
  event.removeAll(1)                          // clear one level (removeAll() clears every level)
  event.add(1, '10x minecraft:emerald', 'minecraft:book')
})

// Wandering trader removals: each trader offers 5 random generic trades and 1 random rare trade
TradeEvents.wanderer(event => {
  event.removeByOutput('minecraft:blue_ice')
  // event.removeAllGeneric() / event.removeAllRare() / event.removeAll()
})
