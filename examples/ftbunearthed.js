// KubeJS Infinity Extras - FTB Unearthed
// Requires: ftbunearthed 21.1.x
//
// FTB Unearthed already ships the KubeJS schema for its recipes (event.recipes.ftbunearthed.unearther(...)),
// so KubeJS Infinity Extras adds no schema. It adds the FTBUnearthedExtras binding: player unearther (manual brushing)
// levels and Worker Tokens.

// ============================================================================
// kubejs/server_scripts/ftbunearthed.js
// ============================================================================

// Player unearther level (1..5), the value of /ftbunearthed setlevel / getlevel
PlayerEvents.advancement('minecraft:story/mine_diamond', event => {
  if (FTBUnearthedExtras.getLevel(event.player) < 3) {
    FTBUnearthedExtras.setLevel(event.player, 3)
    event.player.tell(Text.gold('Your brushing skill improved to level 3!'))
  }
})

ItemEvents.rightClicked('minecraft:amethyst_shard', event => {
  FTBUnearthedExtras.addLevel(event.player, 1) // clamped to 1..5
  event.player.tell(`Unearther level: ${FTBUnearthedExtras.getLevel(event.player)}`)
})

// Worker Tokens for the Unearther: profession, optional villager type, optional level (1..5)
PlayerEvents.loggedIn(event => {
  if (!event.player.stages.has('got_worker')) {
    event.player.stages.add('got_worker')
    event.player.give(FTBUnearthedExtras.workerToken('minecraft:mason'))
    event.player.give(FTBUnearthedExtras.workerToken('minecraft:farmer', 'minecraft:savanna'))
    event.player.give(FTBUnearthedExtras.workerToken('minecraft:cleric', null, 3))
  }
})

// Reading / levelling tokens
ItemEvents.rightClicked('ftbunearthed:worker_token', event => {
  let token = event.item
  if (event.player.crouching) {
    let levelledUp = FTBUnearthedExtras.addWorkerXp(token, 100)
    event.player.tell(levelledUp ? 'The worker levelled up!' : `XP progress: ${FTBUnearthedExtras.getWorkerXpProgress(token)}%`)
    event.cancel()
  } else {
    event.player.tell(`${FTBUnearthedExtras.getWorkerProfession(token)} (${FTBUnearthedExtras.getWorkerType(token)}), level ${FTBUnearthedExtras.getWorkerLevel(token)}`)
  }
})
