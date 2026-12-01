// KubeJS Infinity Extras - Curios slots
// Requires: curios (9.x for 1.21.1)
//
// New slot types, changes to existing slots, which entities get them, turning any item into a curio (attributes,
// effects, extra slots, equip/unequip/tick callbacks), slot tags (CuriosEvents.tags) and extra slots per player
// (CuriosEvents.extras). Curio renderers are not covered.

// ============================================================================
// kubejs/startup_scripts/curios.js
// Everything here becomes data pack json in the KubeJS virtual pack (data/kubejs/curios/slots,
// data/kubejs/curios/entities, data/curios/tags/item). Changing it needs a game restart (startup script).
// ============================================================================

CuriosEvents.registry('slots', event => {
  // A new slot type. Curios identifies slots by their path: this is the slot "wings",
  // its item tag is #curios:wings and its name key is curios.identifier.wings.
  event.create('kubejs:wings')
    .size(1)                          // number of slots (Curios default: 1)
    .order(150)                       // position in the Curios screen (Curios' slots use 10-160)
    .icon('kubejs:slot/wings')        // kubejs/assets/kubejs/textures/slot/wings.png (16x16)
                                      // this is also the default icon; without the png, Curios' generic
                                      // empty slot icon is used instead of a missing texture
    .dropRule('KEEP')                 // DEFAULT, ALWAYS_DROP (DROP), ALWAYS_KEEP (KEEP), DESTROY
    .addCosmetic(true)                // cosmetic slot next to it
    .renderToggle(true)               // "hide rendering" button
    .useNativeGui(true)               // shown in Curios' own screen
    .items('minecraft:elytra', '#c:wings')  // added to #curios:wings, so they can be worn there
    .name('Wings')                    // en_us name (generated from the id when omitted)
  // New slots are given to the player automatically; use .entities(...) to choose others.

  // Translation key provided by you in kubejs/assets/kubejs/lang/<locale>.json:
  //   "slot.kubejs.quiver": "Quiver", "slot.kubejs.quiver.modifiers": "When in quiver:"
  event.create('kubejs:quiver')
    .order(155)
    .lang('slot.kubejs.quiver')
    .entities('minecraft:player', 'minecraft:skeleton')
    .validator('kubejs:only_arrows')  // custom validator registered below (replaces the default 'curios:tag')

  // Custom validator for one slot only, added to the item tag check
  event.create('kubejs:talisman')
    .size(2)
    .predicate(result => result.stack().enchanted)   // tagged items, or any enchanted item

  // Reusable validator, for .validator('kubejs:only_arrows') on any slot.
  // result is Curios' SlotResult: result.stack(), result.slotContext()
  event.predicate('kubejs:only_arrows', result => result.stack().hasTag('minecraft:arrows'))

  // Existing slots (from Curios or any mod): only what you set changes
  event.modify('ring')
    .size(4)                          // exactly 4 ring slots ...
    .player()                         // ... and make sure the player has the ring slot at all

  event.modify('curios:necklace')     // the namespace is ignored, slots are identified by path
    .addSize(1)                       // one more than the mod defined (removeSize(n) for fewer)
    .player()

  event.modify('back')
    .dropRule('ALWAYS_KEEP')
})

CuriosEvents.registry('entities', event => {
  // Give existing slots to entities (Curios only shows slots that are assigned to the entity)
  event.player('head', 'charm', 'belt')
  event.add('minecraft:zombie', 'ring', 'necklace')

  // Named assignment; .replace() would remove every slot the entities got from other data packs
  event.create('kubejs:armor_stands')
    .entities('minecraft:armor_stand')
    .slots('head', 'necklace')
})

// Turn items into curios. Works with items of any mod and with items registered in StartupEvents.registry('item').
// .slots(...) adds the item to #curios:<slot>, so it can be worn there; everything else is optional.
CuriosEvents.registry('items', event => {
  event.create('minecraft:gold_nugget')
    .slots('ring')
    .attribute('minecraft:generic.luck', 1)                              // add_value by default
    .attribute('minecraft:generic.movement_speed', 0.1, 'add_multiplied_base')
    .piglinNeutral()
    .equipSound('minecraft:item.armor.equip_gold')

  event.create('minecraft:phantom_membrane')
    .slots('back', 'belt')
    .effect('minecraft:slow_falling')                                    // kept while worn, removed when taken off
    .effect('minecraft:jump_boost', 1)                                   // amplifier 1 = Jump Boost II
    .equipFromUse()                                                      // right-click to wear it

  event.create('minecraft:rabbit_foot')
    .slots('charm')
    .fortune(1)
    .looting(1)
    .slotModifier('ring', 2)                                             // two more ring slots while worn
    .dropRule('ALWAYS_KEEP')

  event.create('minecraft:carved_pumpkin')
    .slots('head')
    .enderMask()
    .powderSnowWalker()
    .equipMessage('Spooky!')                 // action bar message to the player who puts it on
    .unequipMessage('Back to normal')
    .heal(1, 100)                            // 1 health every 100 ticks (5 s) while worn
    .lockBelowHealth(6)                      // can't be taken off at 6 health or less
  // Custom code: .onTick(ctx => ...), .onEquip(ctx => ...), .onUnequip(ctx => ...) run on the server only;
  // ctx.entity, ctx.player, ctx.stack, ctx.slot, ctx.index, ctx.level, ctx.server. .canEquip / .canUnequip(ctx => bool)
})

// ============================================================================
// kubejs/server_scripts/curios_slots.js
// Extra (or fewer) slots for players. Runs for every player when they log in and for the online players after
// /reload. The amounts are fixed (logging in again does not add more) and removing a line
// removes that change on the next login / reload. The slot type must be given to the player
// (CuriosEvents.registry('entities') or the slot's own entities).
// ============================================================================

CuriosEvents.extras('add_slots', event => {
  event.add_slot('belt', 2)                 // 2 more belt slots
  event.add_slot('ring', 1)                 // 1 more ring slot
})

CuriosEvents.extras('remove_slots', event => {
  event.remove_slot('necklace', 1)          // one necklace slot less
})

// ============================================================================
// kubejs/server_scripts/curios_tags.js
// What can be worn where: the slot item tags #curios:<slot> (reloadable with /reload).
// ============================================================================

CuriosEvents.tags('item', event => {
  event.add_item_tag('curios:wings', 'minecraft:phantom_membrane')
  event.add_item_tag('curios:ring', 'minecraft:gold_nugget')
  // event.remove_item_tag('curios:ring', 'minecraft:gold_nugget')
})

// CuriosEvents.tags('block', event => event.add_block_tag('some:tag', 'minecraft:stone')) for block tags
