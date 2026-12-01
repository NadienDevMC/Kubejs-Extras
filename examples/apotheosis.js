// KubeJS Infinity Extras - Apotheosis
// Requires: apotheosis 8.9.x (+ placebo, apothic_attributes)
//
// Apotheosis content lives in data-driven registries. ApotheosisEvents.registry(...) writes the entries into
// KubeJS' generated data pack (above mod data), so they load like normal data pack files, sync to clients and
// can also replace or remove built-in entries. Ids without a namespace get "kubejs".
//
// Common to gems, affix loot entries, invaders, elites, rarities and affixes:
//   .weight(n) .quality(q)                 same weight in every world tier
//   .tierWeight(tier, weight, quality?)    per-tier weights (haven, frontier, ascent, summit, pinnacle; unlisted tiers = 0)
// Constraints (gems, affix loot entries, invaders, elites):
//   .tiers(...) .dimensions(...) .biomes(... or '#tag') .stages(...)
// Every builder: .json({...}) merges raw JSON fields for anything without a dedicated method.
// Every category: event.remove(id) removes an existing entry.

// ============================================================================
// kubejs/startup_scripts/apotheosis.js
// ============================================================================

// Gems (data/<ns>/gems). Bonus classes: a loot category ('bow', 'apotheosis:shield', ...), a built-in group
// (armor, core_armor, lower_armor, light_weapon, ranged_weapon, tools, weapon_or_tool, weapons, anything)
// or a group declared with .gemClass(key, ...categories). Loot categories: helmet, chestplate, leggings, boots,
// shield, melee_weapon, trident, bow, breaker, shears.
// Purity values: a list from cracked up [cracked, chipped, flawed, normal, flawless, perfect] (null skips a purity),
// or a single number for every purity.
ApotheosisEvents.registry('gems', event => {
  event.create('kubejs:ruby')
    .displayName('Ruby Gem')                      // lang item.apotheosis.gem.kubejs:ruby
    .texture('kubejs:item/gems/ruby')             // default: Apotheosis' generic gem texture
    .weight(40).quality(1.5)
    .dimensions('minecraft:the_nether')           // constraints
    .minPurity('chipped')                         // default cracked
    .unique()                                     // one per item
    .gemClass('heavy', 'melee_weapon', 'breaker') // custom gem class (tooltip key gem_class.heavy)
    .attribute('heavy', 'minecraft:generic.attack_damage', 'add_value', [null, 1, 2, 3, 4, 6])
    .attribute('core_armor', 'minecraft:generic.max_health', 'add_value', [null, 2, 4, 6, 8, 12])
    .durability('shears', [0.1, 0.15, 0.2, 0.25, 0.3, 0.4])
    .damageReduction('helmet', 'fire', [null, null, null, 0.1, 0.15, 0.25]) // physical, magic, fire, fall, explosion, projectile, lightning
    .enchantment('boots', 'minecraft:feather_falling', 'existing', [null, null, null, 1, null, 2])  // single | existing | global
    .enchantment('shield', 'minecraft:unbreaking', [1, 1, 2, 2, 3, 3])                    // mode single
    .mobEffect('bow', 'minecraft:slowness', 'arrow_target', e => e
      .value('flawed', 60, 0, 40)                 // purity, duration, amplifier, cooldown
      .value('perfect', 100, 1)
      .stacking(3))                               // stack on reapply, up to amplifier 3
    .multiAttribute('trident', 'bonus.apotheosis:multi_attr.desc.and', m => m
      .modifier('minecraft:generic.attack_speed', 'add_multiplied_total', [0.05, 0.1, 0.15, 0.2, 0.25, 0.3])
      .modifier('minecraft:generic.movement_speed', 'add_multiplied_total', [-0.05, -0.05, -0.05, -0.05, -0.05, -0.05]))

  event.create('kubejs:prism')
    .tierWeight('ascent', 20, 1).tierWeight('summit', 40, 2).tierWeight('pinnacle', 60, 2)
    .biomes('#c:is_snowy')
    .allStats('armor', 'add_multiplied_base', [0.01, 0.02, 0.03, 0.04, 0.05, 0.08],
      'minecraft:generic.armor', 'minecraft:generic.armor_toughness', 'minecraft:generic.max_health')
    .bonus('anti_gravity_arrow', 'bow')            // any other bonus type: type, gem class
      .bonusField('min_purity', 'flawless')       // raw field of the last bonus
    .bonus('leech_block', null)                   // fixed-class types take null
      .bonusValue('normal', 'heal_factor', 0.2)   // values.<purity>.<field> of the last bonus
      .bonusValue('normal', 'cooldown', 100)
    .field('unique', false)                       // any raw top-level field

  event.remove('apotheosis:core/ballast')
})

// Affix loot entries (data/<ns>/affix_loot_entries): items that can drop as random affix items
ApotheosisEvents.registry('affix_loot_entries', event => {
  event.create('kubejs:netherite_sword')
    .item('minecraft:netherite_sword')
    .tierWeight('summit', 10, 1).tierWeight('pinnacle', 20, 2)
    .rarities('apotheosis:epic', 'apotheosis:mythic')   // default: chosen by world tier
    .dimensions('minecraft:the_nether')

  event.create('kubejs:mace').item('minecraft:mace').weight(5)
  event.remove('apotheosis:golden_sword')
})

// Invaders (data/<ns>/apothic_invaders): Apotheosis bosses
ApotheosisEvents.registry('invaders', event => {
  event.create('kubejs:frost_king')
    .entity('minecraft:stray')
    .size(0.75, 2.2)                              // spawn space needed (default 0.6 x 1.95)
    .name('The Frost King')                       // or .randomName() / .nameComponent(Text.translate('...').aqua())
    .tierWeight('frontier', 30, 0.1).tierWeight('ascent', 50, 0.1).tierWeight('summit', 50, 0.1)
    .dimensions('minecraft:overworld').biomes('#c:is_snowy')
    .bonusLoot('apotheosis:entity/boss_drops')    // extra loot tables
    .gearSets('frontier', '#frontier_ranged')     // gear set ids or '#tags', per tier
    .gearSets('ascent', '#ascent_ranged', 'kubejs:frost_gear')
    .allTierGearSets('kubejs:frost_gear')         // the same sets in every tier
    .nbt('{Glowing:1b}')                          // entity NBT as SNBT
    .mount('minecraft:skeleton_horse')            // or .mount(entity, nbt)
    .supportingEntity('minecraft:stray', 1, 0, 1) // extra mobs (offset x, y, z), or (entity, nbt, x, y, z)
    .finalizeSpawn(false)                         // run vanilla spawn finalization
    .excludedSpawnTypes('spawn_egg')              // or .spawnTypes('natural', ...)
    .stats('apotheosis:rare', s => s              // one entry per rarity it can roll
      .enchantChance(0.3)                         // chance each non-affix item is enchanted
      .enchantmentLevels(25, 15)                  // primary (affix item) / secondary levels
      .effect('minecraft:resistance', 0)          // effect, amplifier
      .effect('minecraft:speed', 1, 0.5)          // effect, amplifier, chance
      .attribute('minecraft:generic.max_health', 'add_value', 40, 70)   // random min..max
      .attribute('minecraft:generic.knockback_resistance', 'add_value', 0.5))
    .stats('apotheosis:epic', s => s
      .enchantmentLevels(35, 20)
      .attribute('minecraft:generic.max_health', 'add_value', 70, 100)
      .attribute('apothic_attributes:projectile_damage', 'add_multiplied_base', 0.3, 0.6))

  event.remove('apotheosis:overworld/bogged')
})

// Elites (data/<ns>/apothic_elites): a chance for normal spawns to become a named, stronger mob
ApotheosisEvents.registry('elites', event => {
  event.create('kubejs:pig_lord')
    .entities('minecraft:pig')                    // ids or one '#tag'
    .successChance(0.02)                          // default 0.05
    .name('Pig Lord').weight(100)
    .supportingEntity('minecraft:pig')
    .affixItem(0.5, 'apotheosis:rare', 'apotheosis:epic')   // chance of an affix item, optional rarities
    .stats(s => s
      .attribute('minecraft:generic.max_health', 'add_value', 60)
      .attribute('minecraft:generic.scale', 'add_value', 0.5)
      .effect('minecraft:fire_resistance', 0))
})

// Gear sets (data/<ns>/gear_sets, Placebo): equipment for invaders / elites, picked by id or by tag
ApotheosisEvents.registry('gear_sets', event => {
  event.create('kubejs:frost_gear')
    .weight(20).quality(1)
    .tags('frost', 'ascent_ranged')               // bosses use them as '#frost'
    .mainhand('minecraft:bow', 10)                // item, weight, optional drop chance
    .mainhand('minecraft:crossbow', 5, 0.1)
    .offhand('minecraft:snowball', 1)
    .helmet('minecraft:chainmail_helmet', 10)
    .chestplate('minecraft:iron_chestplate', 10)
    .leggings('minecraft:chainmail_leggings', 10)
    .boots('minecraft:leather_boots', 10)
})

// Rarities (data/<ns>/rarities). Also add a reforging recipe and a salvaging recipe for its material.
ApotheosisEvents.registry('rarities', event => {
  event.create('kubejs:legendary')
    .displayName('Legendary')                     // lang rarity.kubejs:legendary
    .color('#FF4500')                             // or 0xFF4500
    .material('minecraft:nether_star')            // reforging / salvaging material
    .sortIndex(800)                               // built-in: common 300 ... mythic 700
    .invaderSound('minecraft:entity.wither.spawn')
    .tierWeight('summit', 20, 2).tierWeight('pinnacle', 60, 3)
    .affix('stat').affix('stat').affix('stat')    // stat | basic_effect | ability
    .affix('basic_effect').affix('ability')
    .chancedAffix(0.5, 'ability')
    .sockets(2, 4)
    .durability(0.4, 0.7)
    .componentRule('minecraft:rarity', 'epic')    // apotheosis:component rule
})

// Affixes (data/<ns>/affixes). Names: .displayName (prefix) and .suffix.
ApotheosisEvents.registry('affixes', event => {
  event.create('kubejs:armor/attribute/stalwart')
    .attribute('minecraft:generic.armor_toughness', 'add_value')   // add_value | add_multiplied_base | add_multiplied_total
    .categories('chestplate', 'leggings')                         // empty = all categories
    .value('apotheosis:rare', 1, 2)                               // min, max
    .value('apotheosis:epic', 2, 4, 0.5)                          // min, max, step
    .value('apotheosis:mythic', 5)                                // constant
    .affixType('stat')                                            // default stat for attributes, basic_effect otherwise
    .weight(25).quality(0.1)
    .exclusiveWith('apotheosis:armor/attribute/adamantine')
    .displayName('Stalwart').suffix('of the Bulwark')

  event.create('kubejs:sword/mob_effect/chilling')
    .mobEffect('minecraft:slowness', 'attack_target')
    .categories('melee_weapon')
    .effectValue('apotheosis:uncommon', 40, 80, 0, 200)          // duration min, max, amplifier, cooldown
    .effectValue('apotheosis:epic', 60, 100, 1)
    .stacking(3)
    .displayName('Chilling').suffix('of Frost')

  event.create('kubejs:armor/dmg_reduction/insulated')
    .damageReduction('lightning')
    .categories('helmet', 'chestplate')
    .value('apotheosis:rare', 0.1, 0.2).value('apotheosis:mythic', 0.25, 0.4)
    .displayName('Insulated').suffix('of Grounding')

  event.create('kubejs:breaker/enchantment/delving')
    .enchantment('minecraft:efficiency', 'existing')              // single (default) | existing | global
    .categories('breaker')
    .value('apotheosis:epic', 1, 2).value('apotheosis:mythic', 2, 3)
    .affixType('ability')

  event.create('kubejs:breaker/telepathic')
    .type('apotheosis:telepathic')                                // any other affix type + raw fields
    .affixType('basic_effect')
    .field('rarities', ['apotheosis:epic', 'apotheosis:mythic'])

  event.remove('apotheosis:armor/attribute/adamantine')
})

// ============================================================================
// kubejs/server_scripts/apotheosis.js
// ============================================================================
ServerEvents.recipes(event => {
  // Salvaging table: input, outputs added with .output(item, min, max) or .output(item, count)
  event.recipes.apotheosis.salvaging('minecraft:chainmail_helmet')
    .output('minecraft:chain', 1, 3)
    .output('minecraft:iron_nugget', 0, 2)
  // Outputs can also be given first: 'item' (1), '3x item' (1-3), '0-2x item' (0-2)
  event.recipes.apotheosis.salvaging(['1-4x apotheosis:arcane_sands', '0-1x minecraft:nether_star'], ApotheosisIngredients.affixItem('kubejs:legendary'))
  event.recipes.apotheosis.salvaging('2x apotheosis:gem_dust', ApotheosisIngredients.gem('flawless'))

  // Reforging table: rarity, material cost (1-99), sigil cost (0-99), level cost
  //   .tables(...) blocks allowed (default simple_reforging_table + reforging_table; a single '#tag' also works)
  event.recipes.apotheosis.reforging('kubejs:legendary', 3, 5, 40)
    .tables('apotheosis:reforging_table')
  event.recipes.apotheosis.reforging('apotheosis:rare')
    .materialCost(2).sigilCost(1).levelCost(15)

  // Gem cutting table: purity upgrade. purity, left alternatives, right alternatives (sized ingredients)
  event.recipes.apotheosis.purity_upgrade('chipped', ['3x apotheosis:gem_dust'], ['9x minecraft:amethyst_shard', '3x minecraft:diamond'])

  // Gem cutting table: basic cutting. output, base, top / left / right alternatives
  event.recipes.apotheosis.basic_gem_cutting('minecraft:diamond', 'minecraft:coal_block', ['4x apotheosis:gem_dust'], ['minecraft:blaze_powder'], ['minecraft:ghast_tear'])

  // Smithing upgrade with an addition count: result, template, base, addition
  event.recipes.apotheosis.sized_upgrade_recipe('minecraft:diamond_pickaxe', 'apotheosis:diamond_upgrade_smithing_template', 'minecraft:golden_pickaxe', '3x #c:gems/diamond')

  // Smithing: item that adds a socket, up to max sockets (0-16, default 3)
  event.recipes.apotheosis.add_sockets('minecraft:echo_shard', 4)
  event.recipes.apotheosis.add_sockets('apotheosis:sigil_of_socketing').maxSockets(2)

  // Potion charm crafting: shaped pattern with a potion; result is a charm of that potion
  event.recipes.apotheosis.potion_charm_crafting(['GPG', 'GPG', 'GPG'], { G: 'minecraft:gold_ingot', P: 'minecraft:potion' })

  // Special recipes without fields (re-add them after removing the built-in ones)
  event.recipes.apotheosis.socketing()
  event.recipes.apotheosis.withdrawal()
  event.recipes.apotheosis.supremacy()
  event.recipes.apotheosis.unnaming()
  event.recipes.apotheosis.malice()

  // ApotheosisIngredients: affixItem(rarity), gem(purity), gem(purity, ...gemIds), spawnEgg()
  event.recipes.apotheosis.salvaging('apotheosis:gem_dust', ApotheosisIngredients.gem('perfect', 'apotheosis:core/splendor'))
  event.recipes.apotheosis.salvaging('minecraft:egg', ApotheosisIngredients.spawnEgg())

  event.remove('apotheosis:salvaging/other/chain_armor')
})
