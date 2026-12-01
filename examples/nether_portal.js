// KubeJS Infinity Extras - Nether portal activator (vanilla, no other mod needed)

// ============================================================================
// kubejs/startup_scripts/nether_portal.js
// Startup script: it runs on the client and on the server, so both agree on what lights the portal.
// Reload with /kubejs reload startup_scripts.
// The frame stays obsidian (or any block NeoForge treats as a portal frame); only the way it is lit changes.
// ============================================================================

PortalEvents.nether(event => {
  event.activator('minecraft:blaze_rod')     // use it on a block inside an empty frame to light it
    .activator('#c:rods/blaze')              // more activators: ids, '#tags', /regex/
    .consume(true)                           // takes one item (default true, never in creative)
    .sound('minecraft:block.portal.trigger', 0.5, 1.0)   // default sound; .noSound() for none
    .disableFire()                           // flint and steel / fire charges / fire no longer light portals
})

// Other options:
// PortalEvents.nether(event => {
//   event.activator('minecraft:flint_and_steel')
//     .damage(1)                              // damageable activators lose durability instead of being consumed
//     .requireSneaking(true)                  // only while sneaking
//     .dimensions('minecraft:overworld', 'minecraft:the_nether', 'mymod:my_dimension') // default: overworld + nether
//     .fire(true)                             // keep the default fire ignition too (default)
// })
//
// PortalEvents.nether(event => event.disableFire())   // alone: Nether portals can no longer be lit at all
