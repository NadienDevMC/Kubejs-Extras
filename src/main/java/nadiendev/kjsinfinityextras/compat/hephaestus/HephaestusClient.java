package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.titammods.client.model.FluidTextureModel;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.lang.reflect.Method;
import java.util.Map;

final class HephaestusClient {
    private HephaestusClient() {
    }

    static void register(IEventBus bus) {
        bus.addListener(HephaestusClient::wrapModels);
    }

    private static void wrapModels(ModelEvent.ModifyBakingResult event) {
        Method wrap;

        try {
            wrap = FluidTextureModel.class.getDeclaredMethod("wrap", Map.class, Block.class);
            wrap.setAccessible(true);
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.warn("Hephaestus changed its fluid model wrapper; scripted drains/controllers won't show their fluid", ex);
            return;
        }

        for (SmelteryBlockBuilder builder : SmelteryBlockBuilder.WITH_BLOCK_ENTITY) {
            if (builder instanceof SmelteryTankBlockBuilder) {
                continue;
            }

            Block block = builder.getOrNull();

            if (block != null) {
                try {
                    wrap.invoke(null, event.getModels(), block);
                } catch (Exception ex) {
                    KubeJSInfinityExtras.LOGGER.warn("Could not wrap the models of scripted smeltery block '{}'", builder.id, ex);
                }
            }
        }
    }
}
