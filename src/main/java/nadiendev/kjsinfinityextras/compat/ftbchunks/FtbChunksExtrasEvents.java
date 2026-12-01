package nadiendev.kjsinfinityextras.compat.ftbchunks;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

public interface FtbChunksExtrasEvents {
    EventGroup GROUP = EventGroup.of("FTBChunksExtrasEvents");

    EventHandler ENTERED_CLAIM = GROUP.server("enteredClaim", () -> ClaimBorderKubeEvent.class);
    EventHandler LEFT_CLAIM = GROUP.server("leftClaim", () -> ClaimBorderKubeEvent.class);
}
