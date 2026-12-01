// KubeJS Infinity Extras - Farming for Blockheads
// Requires: farmingforblockheads (21.1.9+; sortIndex on market entries needs 21.1.14+)

// ============================================================================
// kubejs/startup_scripts/farmingforblockheads.js
// Categories and presets are data-pack files of the mod (data/<ns>/market_categories,
// data/<ns>/market_presets). They are generated into the KubeJS data pack on every reload.
// Changing them needs a game restart (startup script).
// ============================================================================

// Market categories: the filter buttons on the left side of the Market.
// Built-in ids: farmingforblockheads:seeds (10), :saplings (20), :flowers (30), :other (40).
FarmingForBlockheadsEvents.registry('market_categories', event => {
  event.create('kubejs:gems')            // plain names get the "kubejs" namespace
    .icon('minecraft:diamond')           // item shown on the button
    .tooltip('Gems & Minerals')          // hover text = generated en_us name (aliases: .name(), .displayName())
    .sortIndex(50)                       // button order

  // Own translation key: add "category.kubejs.mob_drops" to kubejs/assets/kubejs/lang/<locale>.json
  // Without .lang() / .tooltip() the en_us name is generated from the id ("Mob Drops")
  event.create('kubejs:mob_drops')
    .icon('minecraft:bone')
    .lang('category.kubejs.mob_drops')
    .sortIndex(60)

  // Reusing an existing id overrides it (here: new icon for the built-in "Other" tab, which keeps its own name)
  event.create('farmingforblockheads:other')
    .icon('minecraft:composter')
    .sortIndex(40)
})

// Market presets: shared default price + on/off switch for a group of entries.
// The addon always provides "kjsinfinityextras:default" (enabled, 1 emerald), used by entries without a preset.
FarmingForBlockheadsEvents.registry('market_presets', event => {
  event.create('kubejs:gems')
    .enabled(true)                         // sold by default (config can still disable it)
    .payment('minecraft:emerald', 8)       // ingredient (item or #tag) + count

  event.create('kubejs:cheap')
    .payment('#c:nuggets/gold')            // count defaults to 1
    .paymentTooltip('Any gold nugget')     // optional text on the price slot

  event.create('kubejs:disabled_group')
    .enabled(false)                         // listed only when enabled in the mod config
})

// ============================================================================
// kubejs/server_scripts/farmingforblockheads.js
// Market entries are real recipes of type farmingforblockheads:market (shown in JEI).
// ============================================================================
ServerEvents.recipes(event => {
  // market(result, category?, preset?, payment?)
  // category defaults to farmingforblockheads:other, preset to kjsinfinityextras:default

  // costs 8 emeralds (the preset's price)
  event.recipes.farmingforblockheads.market('minecraft:diamond', 'kubejs:gems', 'kubejs:gems')

  // own price as 4th argument
  event.recipes.farmingforblockheads.market('2x minecraft:emerald', 'kubejs:gems', 'kubejs:gems', '3x minecraft:gold_ingot')

  // 1 emerald (default preset), price set with a chained call (aliases: .price(), .cost())
  event.recipes.farmingforblockheads.market('minecraft:bone', 'kubejs:mob_drops')
    .payment('2x minecraft:rotten_flesh')

  // price with a tooltip, icon override and order inside the tab
  event.recipes.farmingforblockheads.market('minecraft:sugar_cane', 'farmingforblockheads:seeds', 'minecraft:seeds')
    .payment('4x #c:crops/wheat')
    .paymentTooltip('Any wheat')                  // tooltip on the price
    .icon('minecraft:paper')
    .sortIndex(5) // 21.1.14+

  // only the result: category "other", default preset, preset price
  event.recipes.farmingforblockheads.market('minecraft:cactus')

  // Remove entries like any other recipe
  event.remove({ type: 'farmingforblockheads:market', output: 'minecraft:melon_seeds' })
})
