package nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe;

import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.common.NeoForge;

final class ReactorFuelsClient {
    private ReactorFuelsClient() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(RecipesUpdatedEvent.class, event -> ReactorFuels.rebuild(event.getRecipeManager()));
    }
}
