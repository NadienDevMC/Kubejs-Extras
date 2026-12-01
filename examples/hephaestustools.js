// KubeJS Infinity Extras - Hephaestus Tools
// Requires: hephaestus_tools 1.0.x (+ player_animation_library on the client). Hephaestus Forge is optional
// (needed for the part casting / melting recipes of materials).
//
// Startup registries (HephaestusToolsEvents.registry('<category>', event => ...)):
//  - materials    tool materials: item, colour, stats per part slot, traits, animation, molten fluid (data)
//  - tiers        harvest tiers (data)
//  - traits       traits made of effects (data)
//  - tool_traits  traits every tool of one type gets (data)
//  - modifiers    Arsenal Table / Workbench modifiers (upgrades) with per-level stats
// Plain names get the "hephaestus_tools" namespace: the mod resolves bare ids there, and it casts a part of fluid
// <ns>:molten_<x> as material hephaestus_tools:<x>. Creating an existing id ('iron', 'magnetic'...) replaces it.
// Every name has an en_us entry generated from .name() or the id; .lang('key') copies your own translation key
// (kubejs/assets/<ns>/lang/<locale>.json) to the key the mod uses. Parts and tools are tinted with the material
// colour, so new materials need no textures.
// Tools and tool part types are hard-coded in the mod (table layouts), so they cannot be added.

// ============================================================================
// kubejs/startup_scripts/hephaestustools.js
// ============================================================================

// Harvest tiers: blocks the tool can't mine (block tag) + mining level (higher tiers win)
HephaestusToolsEvents.registry('tiers', event => {
  event.create('hephaestus_tools:mithril')
    .miningLevel(4)                                     // wood/gold 0, stone 1, iron 2, diamond 3, netherite 4, adamantite 5, aurichalcum 6
    .incorrectFor('#minecraft:incorrect_for_netherite_tool') // default: the vanilla / mod tag of the mining level
    .name('Mithril')                                    // en_us (key tooltip.hephaestus_tools.tier.mithril); default: title-cased id

  event.create('hephaestus_tools:starmetal')
    .miningLevel(5)                                     // default tag: hephaestus_tools:incorrect_for_adamantite_tool
    .lang('tier.kubejs.starmetal')                      // own translation key
})

// Traits: a list of effects. Amounts take a number or one value per level ([1, 2, 3]).
HephaestusToolsEvents.registry('traits', event => {
  event.create('hephaestus_tools:arcane')
    .maxLevel(3)                                        // default 1 (levels from several parts add up)
    .name('Arcane')                                     // en_us name (key trait.hephaestus_tools.arcane)
    .description('Faster in the deep, stronger against the undead.') // en_us shift description (key ...arcane.desc)
    .statAdd('attack_speed', 0.2)                       // stats: durability, mining_speed, attack_damage, attack_speed
    .statMultiply('durability', [0.1, 0.2, 0.3])        // +10% / +20% / +30% per level
    .breakSpeed(0.005, e => e                           // extra mining speed
      .multiply()                                       // multiplier instead of flat (.add() / .operation('add'))
      .scale('depth', 0)                                // scales: depth (below Y), cold (below temperature), wear, durability_left, target_armor
      .max(0.6))                                        // cap of the scaled amount
    .bonusDamage(2.0, e => e
      .condition('target_in_tag', 'minecraft:undead'))  // conditions: equipped (slot), target_in_tag (entity tag), target_wet

  event.create('hephaestus_tools:siphoning')
    .lang('trait.kubejs.siphoning')                     // own translation keys
    .descriptionLang('trait.kubejs.siphoning.desc')
    .repairOverTime(60)                                 // 1 durability every 60 ticks
    .repairOverTime(200, 2, true)                       // 2 every 200 ticks, also while broken
    .pullItems(10, 4.0, 0.1)                            // magnet: interval, radius, strength (held in hand by default)
    .pullItems(20, 8.0, 0.05, e => e.noCondition())     // ... or anywhere in the inventory

  event.create('hephaestus_tools:headhunter')
    .behead(0.1)                                        // vanilla mob heads (and player heads) with 10% chance
    .behead([0.2, 0.4], 'minecraft:wither_skeleton', 'minecraft:wither_skeleton_skull') // chance per level, then entity / head pairs
    .bonusDamage(1.5)                                   // flat extra damage
    .bonusDamage(0.1, e => e.scale('target_armor').max(3)) // like pierce
    .breakSpeed(3, e => e.scale('cold', 0.75))          // like temperate

  event.create('hephaestus_tools:eternal')
    .indestructible()                                   // never loses durability
    .effect('stat_add', e => e.set('stat', 'mining_speed').amount(2)) // any effect type with its fields
    .effect('hephaestus_tools:break_speed', e => e  // full ids also work for other mods' effect types
      .amount(1.0)
      .condition('hephaestus_tools:target_wet')) // .conditionField(key, value) adds fields to a condition

  // Replace a built-in trait
  event.create('hephaestus_tools:dense')
    .statMultiply('durability', 0.6)
})

// Materials
HephaestusToolsEvents.registry('materials', event => {
  event.create('hephaestus_tools:mithril')             // must be hephaestus_tools:<x> for fluid <ns>:molten_<x> to cast its parts
    .ingredient('#c:ingots/mithril')                    // item or #tag that makes parts at the Arsenal Table
    .color(0x7FD3E6)                                    // tint of parts and tools (number or 'RRGGBB')
    .name('Mithril')                                    // en_us name (key material.hephaestus_tools.mithril)
    .head(h => h                                        // head stats (every slot accepts every stat)
      .durability(900)
      .miningSpeed(9.0)
      .attackDamage(3.5)
      .attackSpeed(1.1)
      .tier('mithril')                                  // scripted or built-in tier id, or position 0-7
      .enchantability(18)
      .trait('arcane'))                                 // single trait (level 1)
    .handle(h => h                                      // handle: multipliers
      .durabilityMult(0.15)
      .speedMult(0.05)
      .damageMult(0.05)
      .attackSpeedMult(0.1)
      .trait('arcane', 2)                               // trait list with levels
      .headShare(0.2))                                  // share of the head stats (handle default 0.15)
    .binding(b => b
      .durability(120)
      .noTraits())                                      // without traits it would inherit the head's
    .animation('sweep', 0xFFFFFF, 30, 40)               // 'sweep' or 'pulse', colour, duration, pause (ticks)
    .animationShape(4.0, 0.8)                           // sweep width (0.5-64) and strength (0-1)
    .fluid('kubejs:molten_mithril')                     // generates the 12 part casting + part melting recipes (Hephaestus Forge)
    .temperature(1200)                                  // part melting temperature; default 900
    .fuel('hephaestus:molten_blaze')                    // fuel shown by those recipes; default lava (<= 1000) / molten blaze

  event.create('hephaestus_tools:starmetal')
    .ingredient('minecraft:nether_star')
    .color('3A2A7A')
    .lang('material.kubejs.starmetal')                  // own translation key
    .stats(2000, 12.0, 5.0, 'starmetal')                // shorthand: head durability, mining speed, attack damage, tier
    .animation('pulse', 0xFF66FF)
    .fluid('kubejs:molten_starmetal')
    .noPartCasting()                                    // only the melting recipes

  // Replace a built-in material
  event.create('hephaestus_tools:iron')
    .ingredient('minecraft:iron_ingot')
    .color(14211288)
    .head(h => h.durability(300).miningSpeed(6.5).attackDamage(2).tier('iron').enchantability(14).trait('magnetic'))
    .handle(h => h.durabilityMult(0.1))
    .binding(b => b.durability(80))
})

// Traits every tool of one type has (id = the tool item)
HephaestusToolsEvents.registry('tool_traits', event => {
  event.create('hephaestus_tools:sword')
    .trait('hephaestus_tools:headhunter')              // level 1
    .trait('hephaestus_tools:arcane', 2)

  event.create('hephaestus_tools:cleaver')
    .replace()                                          // replaces the mod's list (removes beheading)
    .trait('hephaestus_tools:headhunter', 1)
})

// Modifiers (upgrades) applied at the Arsenal Table / Workbench. Cost doubles each level.
HephaestusToolsEvents.registry('modifiers', event => {
  event.create('hephaestus_tools:mithril_coating')
    .roles('mining', 'combat')                          // mining, combat, harvest; default all
    .maxLevel(3)                                        // default 5 (10+ adds the mod's extra costs above level 5)
    .cost('kubejs:mithril_ingot', 2)                    // item, base cost; default 4 diamonds
    .icon('hephaestus_tools:textures/gui/arsenal_table/recipe_icons/upgrades/reach.png')
    .durability(150)                                    // per level
    .durabilityMultiplier(0.05)
    .miningSpeed(1.5)
    .miningSpeedMultiplier(0.05)
    .attackDamage(0.5)
    .attackDamageMultiplier(0.05)
    .attackSpeed(0.1)
    .attackSpeedMultiplier(0.02)
    .enchantability(2)
    .harvestTier('mithril')                             // raises the harvest tier
    .name('Mithril Coating')                            // en_us name
    .description('Mithril-plated: tougher, faster and sharper.') // en_us description; default: generated from the stats

  event.create('hephaestus_tools:lucky')
    .roles('mining', 'harvest')
    .fortune(1)
    .looting(1)
    .lang('modifier.kubejs.lucky')                      // own translation keys
    .descriptionLang('modifier.kubejs.lucky.desc')

  event.create('hephaestus_tools:everlasting')
    .maxLevel(1)
    .cost('minecraft:nether_star', 1)
    .indestructible()                                   // description generated: "Indestructible."
})

// ============================================================================
// kubejs/server_scripts/hephaestustools.js
// ============================================================================
// Tool parts are items with the component hephaestus_tools:part_material. Recipes that make a part of a material:
ServerEvents.recipes(event => {
  event.stonecutting('hephaestus_tools:tool_handle[hephaestus_tools:part_material="hephaestus_tools:mithril"]', 'kubejs:mithril_ingot')
})
