// KubeJS Infinity Extras - Create (heat sources)
// Requires: create (Create 6.0.x)
//
// KubeJS Create (kubejs-create) already covers Create's recipe types (event.recipes.create.*), the sequenced assembly
// and sandpaper item builders, and these startup events, which keep working:
//   CreateEvents.boilerHeatHandler(event => event.add('minecraft:x', block => 2))   (boiler heater from a callback)
//   CreateEvents.pipeFluidEffect(...) / CreateEvents.spoutHandler(...)
// KubeJS Infinity Extras adds CreateHeatEvents.registry('basin' | 'boiler', ...): heat sources for basins and steam engine
// boilers as plain values, passive heaters, heat by block state, and overriding / removing Create's own heaters.
//
// Block selectors (every method):
//   'minecraft:magma_block'                    a block
//   '#minecraft:campfires'                     a block tag (evaluated live, so server tag changes apply)
//   'minecraft:furnace[lit=true]'              only states with these properties (also '#tag[prop=value,...]')
//   ['minecraft:a', 'minecraft:b']             several at once
// Later entries win over earlier ones, and script entries win over Create's defaults. Bad entries are logged to
// logs/kubejs/startup.log and skipped; nothing throws.

// ============================================================================
// kubejs/startup_scripts/create_heat.js
// ============================================================================

// ----------------------------------------------------------------------------
// Basin heat: the heat level a block gives to a basin placed on top of it
// Levels: 'none', 'smouldering' (passive), 'fading' / 'kindled' (heated), 'seething' (superheated)
// Create's defaults: blaze burner (its own heat level), lit blocks in #create:passive_boiler_heaters -> smouldering
// ----------------------------------------------------------------------------
CreateHeatEvents.registry('basin', event => {
  // Add: new heat sources
  event.add('minecraft:magma_block', 'kindled')                  // magma now counts as "heated"
  event.add('#minecraft:campfires[lit=true]', 'smouldering')
  event.add('minecraft:respawn_anchor[charges=4]', 'seething')   // only a fully charged anchor superheats

  // Passive: smouldering while lit (no lit=false), like Create's passive heaters
  event.passive(['minecraft:soul_torch', 'minecraft:furnace'])

  // By state: return a level, or nothing to keep the previous rule / Create's result
  event.byState('minecraft:blast_furnace', s => s.lit ? 'kindled' : 'none')

  // Modify an existing source: a blaze burner fed normally (kindled) now counts as superheated
  event.add('create:blaze_burner[blaze=kindled]', 'seething')

  // Remove: lava no longer heats basins
  event.remove('minecraft:lava')
})

// ----------------------------------------------------------------------------
// Steam engine boiler heaters
// Heat: -1 none, 0 passive (boiler level "passive"), 1, 2, ... active heat levels
// Create's defaults: blaze burner (smouldering 0, fading/kindled 1, seething 2),
//                    lit blocks in #create:passive_boiler_heaters -> 0
// ----------------------------------------------------------------------------
CreateHeatEvents.registry('boiler', event => {
  // Add: static heat
  event.add('minecraft:magma_block', 1)                          // magma is now an active heater
  event.add('minecraft:respawn_anchor[charges=4]', 3)

  // Passive: heat 0 while lit
  event.passive('minecraft:soul_campfire')

  // By state: return a number, or nothing to fall back
  event.byState('minecraft:furnace', s => s.lit ? 1 : 0)
  event.byState('minecraft:blast_furnace', s => s.lit ? 2 : -1)

  // Modify an existing heater: a seething blaze burner now gives 4 instead of 2
  event.add('create:blaze_burner[blaze=seething]', 4)

  // Remove: fire and lava no longer heat boilers
  event.remove(['#minecraft:fire', 'minecraft:lava'])
})

// ============================================================================
// kubejs/server_scripts/create_heat.js  (data driven alternative, reloadable with /reload)
// ============================================================================

// Create's own tag #create:passive_boiler_heaters makes a lit block a passive heater for BOTH systems
// (basin smouldering + boiler heat 0). Use it when that is all you need.
ServerEvents.tags('block', event => {
  event.add('create:passive_boiler_heaters', 'minecraft:soul_torch')
  event.remove('create:passive_boiler_heaters', 'minecraft:magma_block')
})

// JEI: Create's mixing / compacting categories show the heat a recipe needs (heated / superheated), not the list of
// heat sources, so nothing changes there; the new sources simply satisfy those requirements in game.
