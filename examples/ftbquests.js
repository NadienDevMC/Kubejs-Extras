// KubeJS Infinity Extras - FTB Quests
// Requires: ftbquests 2101.1.x, ftbxmodcompat 21.1.x (FTB's official KubeJS support)
//
// Already provided by FTB XMod Compat (not duplicated here):
//   FTBQuests binding (getObject, getData, getFile ...), player.data.ftbquests.complete(id) / reset(id) /
//   addProgress(id, n) / isCompleted(id) / isStarted(id) / getRelativeProgress(id) / locked,
//   FTBQuestsEvents.customTask / customReward / completed / started (by id or '#tag') / customFilterItem.
// KubeJS Infinity Extras adds the FTBQuestsExtrasEvents group and the FTBQuestsExtras binding below.
//
// Quest object ids are the hex ids of the quest editor (right click > Copy ID) as strings, or '#tag'.

// ============================================================================
// kubejs/server_scripts/ftbquests.js
// ============================================================================

// ---- events ----

// A reward is about to be claimed (button, claim all, auto-claim). Target: reward id or '#tag'.
FTBQuestsExtrasEvents.rewardClaim('#nether_reward', event => {
  if (!event.player.stages.has('nether_unlocked')) {
    event.player.tell(Text.red('Enter the Nether before claiming this reward!'))
    event.cancel() // stays unclaimed
  }
})

FTBQuestsExtrasEvents.rewardClaim(event => {
  console.info(`${event.player.username} claims ${event.rewardType} reward ${event.rewardId} of quest ${event.quest.title.string}`)
})

// An item reward (or a Loot Crate Opener) is about to hand out an item
FTBQuestsExtrasEvents.grantItem(event => {
  if (event.automated && event.item.id == 'minecraft:nether_star') {
    event.cancel() // no nether stars through Loot Crate Openers
  }
})

// A loot crate is about to be opened. Target: loot crate id.
FTBQuestsExtrasEvents.openLootCrate('boss_crate', event => {
  if (event.player && !event.player.stages.has('boss_killed')) {
    event.setFailureMessage(Text.red('This crate is sealed until you defeat the boss'))
    event.cancel()
  }
})

// ---- binding ----

ItemEvents.rightClicked('minecraft:book', event => {
  let player = event.player
  FTBQuestsExtras.openBook(player, '1A2B3C4D5E6F7A8B') // a chapter / quest id; openBook(player) = last page
})

PlayerEvents.chat(event => {
  let player = event.player
  let msg = event.message

  if (msg == '!claimall') {
    let n = FTBQuestsExtras.claimAllRewards(player) // whole file; or claimAllRewards(player, questOrChapterId)
    player.tell(`Claimed ${n} rewards`)
    event.cancel()
  }

  if (msg == '!quests') {
    FTBQuestsExtras.getChapterIds().forEach(chapter => {
      player.tell(`${FTBQuestsExtras.getTitle(chapter)}: ${FTBQuestsExtras.getQuestIds(chapter).length} quests`)
    })
    event.cancel()
  }
})

PlayerEvents.loggedIn(event => {
  let player = event.player

  // rewards
  // FTBQuestsExtras.claimReward(player, '0F1E2D3C4B5A6978')          // only if ready (quest done, not claimed)
  // FTBQuestsExtras.claimReward(player, '0F1E2D3C4B5A6978', false)   // without the toast
  // FTBQuestsExtras.giveReward(player, '0F1E2D3C4B5A6978')           // give it now, ignore quest state
  // FTBQuestsExtras.isRewardClaimed(player, id), isRewardReadyToClaim(player, id), resetReward(player, id)
  // FTBQuestsExtras.hasUnclaimedRewards(player, questChapterOrFileId)
  // FTBQuestsExtras.areDependenciesComplete(player, questId)

  // loot crates
  if (!player.stages.has('starter_crate')) {
    player.stages.add('starter_crate')
    let crate = FTBQuestsExtras.lootCrate('starter') // empty stack if the crate id does not exist
    if (!crate.empty) player.give(crate)
  }
  console.info(FTBQuestsExtras.getLootCrateIds())

  // lookups
  console.info(FTBQuestsExtras.findByTag('main_story'))   // every chapter/quest/task/reward with that tag
  // FTBQuestsExtras.getTaskIds(questId), getRewardIds(questId), getObjectType(id), exists(id)
})

// Team-wide progress without an online player: team short name, team UUID or a member's UUID
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  // /reset_red_team (ops only)
  event.register(Commands.literal('reset_red_team')
    .requires(source => source.hasPermission(2))
    .executes(ctx => {
      FTBQuestsExtras.resetForTeam('RedTeam', '1A2B3C4D5E6F7A8B')
      FTBQuestsExtras.completeForTeam('RedTeam', '#tutorial')
      console.info(FTBQuestsExtras.isCompletedForTeam('RedTeam', '#tutorial'))
      console.info(FTBQuestsExtras.getRelativeProgressForTeam('RedTeam', '1A2B3C4D5E6F7A8B') + '%')
      return 1
    }))
})
