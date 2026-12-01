// KubeJS Infinity Extras - FTB Echoes
// Requires: ftbechoes 21.1.x (+ ftblibrary, ftbteams)
//
// FTB Echoes has no KubeJS support of its own and no recipe types. KubeJS Infinity Extras adds:
//   FTBEchoesExtrasEvents.echoes(e => ...)  echo definitions (data/<ns>/echo_definitions) from scripts, /reload works
//   FTBEchoesExtras                         progress, rewards, shop stock, echo screen, currency, game stages
// Stage indexes start at 0.

// ============================================================================
// kubejs/server_scripts/ftbechoes.js
// ============================================================================

FTBEchoesExtrasEvents.echoes(event => {
  event.create('kubejs:the_wanderer')           // also the data file id: replaces an echo with the same id
    .title(Text.gold('The Wanderer'))
    .villager('minecraft:savanna', 'minecraft:cartographer', 3) // projected villager; .noModel() hides it
    .allComplete(Text.lightPurple('The Wanderer has nothing more to teach you.'))
    .stage(stage => stage
      .title('First Steps')
      .requiredStage('wanderer_1')                // game stage needed to complete it (KubeJS stages work)
      .text('Every journey begins with a single step.\nFind some iron.')
      .image('ftblibrary:icons/player', 32, 32, 'center')
      .audio('music_disc.mellohi', 'Listen')
      .notReady('Come back once you have found iron.')
      .ready('Well done, traveller!')
      .completed('You found the iron.')
      .shop('maps', shop => shop
        .item('3x minecraft:map')
        .cost(2)
        .description('Blank maps for your travels')
        .maxClaims(5)
        .perPlayerMaxClaims())
      .shop('bonus_xp', shop => shop
        .command('/xp add @s 100', 2)              // command entries need an icon instead of an item
        .icon('ftblibrary:icons/settings')
        .description('100 XP')
        .cost(4))
      .reward(reward => reward
        .item('minecraft:compass')
        .experience(10)
        .currency(2)
        .description('A compass to guide you')))
    .stage(stage => stage
      .title('Into the Unknown')
      .requiredStage('wanderer_2')
      .text('Now cross the Nether.')
      .notReady('The Nether awaits.')
      .ready('You survived!')
      .reward(reward => reward
        .command('/give @s minecraft:ender_pearl 4', 2)
        .commandDescription('4 Ender Pearls')
        .manualClaim()))                           // claimed from the echo screen instead of automatically

  // event.remove('ftbechoes:test_echo1')
})

// Grant the game stages the echo stages need
PlayerEvents.inventoryChanged('minecraft:iron_ingot', event => event.player.stages.add('wanderer_1'))

// ---- binding ----

ItemEvents.rightClicked('minecraft:spyglass', event => {
  let player = event.player
  let echo = 'kubejs:the_wanderer'

  if (player.crouching) {
    FTBEchoesExtras.open(player, echo, 'shop')     // or open(player, echo) / 'lore'
    return
  }

  let done = FTBEchoesExtras.getCurrentStage(player, echo)
  player.tell(`${done}/${FTBEchoesExtras.getStageCount(echo)} stages done, currency: ${FTBEchoesExtras.getCurrency(player)}`)

  // completes the current stage like the screen button (needs the required game stage, gives auto rewards)
  if (FTBEchoesExtras.tryCompleteStage(player, echo)) player.tell('Stage completed!')
})

// Other helpers:
// FTBEchoesExtras.getEchoIds(), exists(id), getRequiredGameStage(id, stage)
// FTBEchoesExtras.isStageCompleted(player, id, stage), isCompleted(player, id)
// FTBEchoesExtras.setStage(player, id, completedStages), reset(player, id)   (no rewards given)
// FTBEchoesExtras.isRewardClaimed(player, id, stage), claimReward(player, id, stage)
// FTBEchoesExtras.resetReward(player, id, stage), resetAllRewards(player, id), resetShopStock(player, id)
// FTBEchoesExtras.giveCurrency(player, n), takeCurrency(player, n), getCurrencyProvider()
// FTBEchoesExtras.hasGameStage(player, s), addGameStage(player, s), removeGameStage(player, s), getStageProvider()
