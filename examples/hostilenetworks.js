// KubeJS Infinity Extras - Hostile Neural Networks
// Requires: hostilenetworks 1.21.1-6.6.x (+ placebo)
// HNN has no custom recipe types (its crafting recipes are vanilla shaped / shapeless).
//
// Translations: nothing here ever shows a raw key (the .lang() keys used below are in
// run/kubejs/assets/kjsinfinityextras_hostilenetworks/lang/en_us.json of the test instance).
// Every name you set with .name() / .displayName() / .trivia()
// becomes a generated en_us entry. To translate it (or to use your own key from the start) put the key in
// kubejs/assets/<namespace>/lang/<locale>.json and use .lang('your.key') (.triviaLang('your.key') for trivia).
// Your lang files always win over the generated en_us entries.
//   Model names:  <ns>.hostilenetworks.model.<path>    (e.g. kubejs.hostilenetworks.model.warden)
//   Trivia:       <ns>.hostilenetworks.trivia.<path>
//   Tier names:   hostilenetworks.tier.<name>          (fixed by HNN)
//   Predictions:  item.<ns>.<path>                     (like any KubeJS item)

// ============================================================================
// kubejs/startup_scripts/hostilenetworks.js
// ============================================================================

// Generalized predictions: plain items like hostilenetworks:overworld_prediction / nether_prediction /
// end_prediction. They are what a data model's .baseDrop() produces on every simulation. Without .texture() they
// use HNN's grey prediction texture tinted with .color().
HostileNetworksEvents.registry('predictions', event => {
  event.create('kubejs:sculk_prediction')       // plain names get the "kubejs" namespace
    .color(0x0F4C5C)                           // tint of HNN's prediction texture
    .displayName('Generalized Sculk Prediction') // en_us name; default: the id in title case ("Sculk Prediction")

  event.create('kubejs:ocean_prediction')
    .color(0x2E8BC0)
    .lang('item.kubejs.ocean_prediction.custom') // your own key (kubejs/assets/kubejs/lang/en_us.json, es_es.json, ...)
    .rarity('uncommon')                        // any normal KubeJS item builder method works

  // event.create('kubejs:void_prediction').texture('kubejs:item/void_prediction') // own texture: no tint unless .color() is used
})

// The same item type also works in the normal item registry:
StartupEvents.registry('item', event => {
  event.create('kubejs:ancient_prediction', 'hostilenetworks:prediction')
    .color(0xC9A15A)
    .displayName('Generalized Ancient Prediction')
})

// Entity data models. Written into the KubeJS data pack (data/<ns>/data_models/<path>.json), so they reload
// with /reload, sync to clients and show up in JEI (simulation chamber / loot fabricator) like HNN's own.
HostileNetworksEvents.registry('data_models', event => {
  event.create('kubejs:warden')                // id (plain names get the "kubejs" namespace)
    .entity('minecraft:warden')                // required: entity type that trains the model
    .variants('minecraft:elder_guardian')      // more entity types for the same model (alias: .variant(id) per call)
    .name('Deep Dark Horror')                  // display name (en_us entry generated); default: the entity name
    .color('#0F4C5C')                          // name colour: 0xRRGGBB, '#RRGGBB', 'RRGGBB' or 'dark_aqua'; default white
    .simCost(1024)                             // FE/t in the simulation chamber; default 256
    .input('hostilenetworks:prediction_matrix')// item or '#tag' used per simulation (this is the default)
    .baseDrop('kubejs:sculk_prediction')       // always produced; default hostilenetworks:overworld_prediction
    .trivia('It can smell you. It can hear you. It is coming.') // Deep Learner trivia (en_us entry generated)
    .fabDrop('minecraft:echo_shard', 4)        // loot fabricator outputs
    .fabDrop('8x minecraft:sculk')             // 'Nx item' shorthand
    .optionalFabDrop('deeperdarker:soul_crystal', 2) // skipped if the mod is missing
    .requiredData('basic', 10)                 // per tier overrides of the data needed (keep tier order)
    .requiredData('advanced', 60)
    .dataGained('basic', 2)                    // per tier overrides of data per kill
    .displayScale(0.6)                         // render scale in GUIs (0-5)
    .displayOffset(0, -0.2, 0)                 // render offset (each -5..5)

  event.create('kubejs:guardian')
    .entity('minecraft:guardian')
    .lang('kubejs.model.guardian')             // own translation key for the name (alias: .nameKey)
    .triviaLang('kubejs.trivia.guardian')      // own translation key for the trivia (alias: .triviaKey)
    .color('aqua')
    .baseDrop('kubejs:ocean_prediction', 2)    // a count works too
    .fabDrops('minecraft:prismarine_shard', 'minecraft:prismarine_crystals', 'minecraft:cod')

  event.create('kubejs:baby_zombie')
    .entity('minecraft:zombie')
    .color('dark_green')
    .fabDrops('minecraft:rotten_flesh', 'minecraft:carrot', 'minecraft:potato')
    .triviaLang('hostilenetworks.trivia.zombie') // reuse an existing translation key
    .displayNbt('{IsBaby:1b}')                 // NBT of the rendered entity (SNBT)
    // Two models for one entity need attunements on BOTH (HNN's zombie model has none, so it is replaced below).
    .attunementFlag('is_baby', true)         // entity predicate flags.is_baby; .attunementField(key, value) for other fields
    .attunable(true)                           // default true once an attunement is set

  // Replace one of HNN's models by using its id
  event.create('hostilenetworks:zombie')
    .entity('minecraft:zombie')
    .variants('minecraft:husk', 'minecraft:drowned', 'minecraft:zombie_villager')
    .color('#3B6B2E')
    .simCost(64)
    .fabDrop('16x minecraft:rotten_flesh')
    .attunementFlag('is_baby', false)

  // Disable one of HNN's models (plain names use the "hostilenetworks" namespace here)
  event.remove('hostilenetworks:bat')
})

// Block data models (trained by mining). Follow HNN's "block data models" config option unless .ignoreConfig().
HostileNetworksEvents.registry('block_data_models', event => {
  event.create('kubejs:ancient_debris')
    .block('minecraft:ancient_debris')         // required; .block(id, displayItem) to render another item
    .variant('minecraft:netherite_block', 'minecraft:netherite_ingot') // more blocks (optional display item)
    .variants('minecraft:crying_obsidian')
    .name('Ancient Debris')
    .color('#5C3A2E')
    .simCost(2560)
    .baseDrop('kubejs:ancient_prediction')
    .fabDrop('minecraft:netherite_scrap', 2)
    .requiresNoSilkTouch()                     // only mining without Silk Touch counts
    .upgradeCondition('minecraft:random_chance') // any loot item condition type
    .upgradeConditionField('chance', 0.5)      // ... and its fields
    .displayScale(3)                           // block models default to 3
    .ignoreConfig()                            // load even if block data models are disabled

  event.create('kubejs:mossy_stone')
    .block('minecraft:mossy_cobblestone')
    .attunementBlocks('minecraft:mossy_cobblestone') // block predicate; .attunementField('nbt', snbt) for the rest
    .trivia('Moss grows on the stones nobody looks at.')

  event.remove('hostilenetworks:blocks/coal_ore')
})

// Model tiers (data/hostilenetworks/model_tiers/<name>.json). HNN orders tiers by required data: the tier with 0 is
// the first one (faulty), the highest is the max tier (self_aware). Built-in: faulty 0, basic 6, advanced 54,
// superior 354, self_aware 1254. Tier names always live in the hostilenetworks namespace.
HostileNetworksEvents.registry('model_tiers', event => {
  event.create('transcendent')
    .requiredData(5000)                        // data needed to reach the tier (its place in the order); default 0
    .dataGained(0)                             // data per kill at this tier; default 1
    .color('aqua')                             // tier colour; default 'white'
    .accuracy(2.0)                             // predictions per simulation (0-64); default 0.5
    .canSim(true)                              // default true
    .displayName('Transcendent')               // en_us name; default: the name in title case

  event.create('ascended')
    .requiredData(2500)
    .dataGained(1)
    .color(0xFF55FF)
    .accuracy(1.5)
    .lang('kubejs.tier.ascended')              // en_us text copied from your key (HNN reads hostilenetworks.tier.ascended)

  // self_aware (the built-in max tier) gains 0 data per kill, so tiers above it are only reachable if it gains data:
  event.create('self_aware')
    .requiredData(1254)
    .dataGained(2)
    .color('gold')
    .accuracy(1)

  // Replace a built-in tier
  event.create('basic')
    .requiredData(8)
    .dataGained(4)
    .color('green')
    .accuracy(0.1)

  // event.remove('superior')                  // disables a tier
})

// ============================================================================
// kubejs/server_scripts/hostilenetworks.js
// ============================================================================
ServerEvents.recipes(event => {
  // HNN crafting recipes are vanilla ones, e.g. a cheaper prediction matrix:
  event.shapeless('4x hostilenetworks:prediction_matrix', ['minecraft:glass', 'minecraft:redstone', 'minecraft:lapis_lazuli'])

  // Generalized predictions are plain items, usable in any recipe
  event.shaped('minecraft:sculk_catalyst', ['PPP', 'PBP', 'PPP'], {
    P: 'kubejs:sculk_prediction',
    B: 'minecraft:bone_block'
  })

  // HNN's per-model items ("Zombie Prediction", data models) are one item each with the model stored in a data
  // component, so they are made with HostileNetworksItems (plain model names use the hostilenetworks namespace):
  event.shapeless(HostileNetworksItems.dataModel('kubejs:warden', 6), ['hostilenetworks:blank_data_model', 'minecraft:echo_shard'])
  event.shapeless(HostileNetworksItems.prediction('zombie', 4), ['hostilenetworks:overworld_prediction', 'minecraft:rotten_flesh']) // 4 Zombie Predictions
})
