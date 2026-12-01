// KubeJS Infinity Extras - FTB Chunks
// Requires: ftbchunks 2101.1.x, ftbxmodcompat 21.1.x (FTB's official KubeJS support)
//
// Already provided by FTB XMod Compat (not duplicated here):
//   FTBChunksEvents.before('claim' | 'unclaim' | 'load' | 'unload', e => ...) (cancel / e.setCustomResult(key))
//   FTBChunksEvents.after('claim' | 'unclaim' | 'load' | 'unload', e => ...)
// KubeJS Infinity Extras adds the FTBChunksExtrasEvents group and the FTBChunksExtras binding below.
// Positions are block positions ([x, y, z] or a BlockPos); the chunk containing them is used.

// ============================================================================
// kubejs/server_scripts/ftbchunks.js
// ============================================================================

// ---- entering / leaving claimed land ----

FTBChunksExtrasEvents.enteredClaim(event => {
  if (!event.memberOrAlly) {
    event.player.setStatusMessage(Text.yellow(`Entering ${event.teamName}'s land`))
  }
})

FTBChunksExtrasEvents.leftClaim(event => {
  event.player.setStatusMessage(Text.gray(`Leaving ${event.teamName}'s land`))
})

// ---- claim queries and actions ----

BlockEvents.rightClicked('minecraft:lodestone', event => {
  let player = event.player
  let pos = event.block.pos

  if (FTBChunksExtras.isClaimed(event.level, pos)) {
    player.tell(`Owned by ${FTBChunksExtras.getOwnerName(event.level, pos)} (force loaded: ${FTBChunksExtras.isForceLoaded(event.level, pos)})`)
  } else {
    // claim as the player: limits and rules apply, FTBChunksEvents.before('claim') fires
    let result = FTBChunksExtras.claim(player, pos) // 'success' or a problem id like 'ftbchunks.claim_result.not_enough_power'
    player.tell(result == 'success' ? 'Chunk claimed!' : Text.translate(result))
  }
  // FTBChunksExtras.unclaim(player, pos), forceLoad(player, pos), unforceLoad(player, pos)
  // FTBChunksExtras.adminUnclaim(level, pos) removes any team's claim
  // FTBChunksExtras.getClaim(level, pos) -> the ClaimedChunk (or null), getOwnerId(level, pos)
  // FTBChunksExtras.isMemberOrAlly(level, pos, player)
  // FTBChunksExtras.allowsPvp / allowsExplosions / allowsMobGriefing(level, pos)
})

// ---- claim / force-load limits (personal bonus, like /ftbchunks admin extra_claim_chunks) ----

FTBQuestsEvents.completed('#land_expansion', event => {
  event.onlineMembers.forEach(player => {
    FTBChunksExtras.addExtraClaimChunks(player, 10)
    FTBChunksExtras.addExtraForceLoadChunks(player, 2)
    player.tell(`You can now claim ${FTBChunksExtras.getMaxClaimChunks(player)} chunks (${FTBChunksExtras.getClaimedCount(player)} used)`)
  })
})
// FTBChunksExtras.getExtraClaimChunks(player), setExtraClaimChunks(player, n)
// FTBChunksExtras.getExtraForceLoadChunks(player), setExtraForceLoadChunks(player, n)
// FTBChunksExtras.getMaxForceLoadChunks(player), getForceLoadedCount(player)

// ---- protection ----

ItemEvents.rightClicked('minecraft:blaze_rod', event => {
  let player = event.player
  // 'edit_block', 'interact_block', 'right_click_item', 'edit_fluid', 'interact_entity', 'attack_nonliving_entity'
  if (FTBChunksExtras.isProtected(player, player.blockPosition(), 'edit_block')) {
    player.tell(Text.red('You can not use this here'))
    event.cancel()
  }
})

// Admin bypass (the same flag as /ftbchunks admin bypass_protection)
// FTBChunksExtras.setBypassProtection(player, true); FTBChunksExtras.getBypassProtection(player)
