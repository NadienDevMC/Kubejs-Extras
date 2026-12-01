package nadiendev.kjsinfinityextras;

import nadiendev.kjsinfinityextras.compat.extendedcrafting.KubeRecipeMakerMenu;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.ReactorRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Mod(KubeJSInfinityExtras.MOD_ID)
public final class KubeJSInfinityExtras {
    public static final String MOD_ID = "kjsinfinityextras";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final List<Runnable> COMMON_SETUP = new ArrayList<>();
    private static boolean commonSetupDone;

    public KubeJSInfinityExtras(IEventBus modBus) {
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(KubeJSInfinityExtras::runCommonSetup));

        if (ModList.get().isLoaded("extendedcrafting")) {
            KubeRecipeMakerMenu.register(modBus);
        }

        if (ModList.get().isLoaded("mekanismgenerators")) {
            ReactorRecipeTypes.register(modBus);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static synchronized void onCommonSetup(Runnable task) {
        if (commonSetupDone) {
            task.run();
        } else {
            COMMON_SETUP.add(task);
        }
    }

    private static synchronized void runCommonSetup() {
        commonSetupDone = true;

        for (Runnable task : COMMON_SETUP) {
            try {
                task.run();
            } catch (Exception ex) {
                LOGGER.error("Common setup task failed", ex);
            }
        }

        COMMON_SETUP.clear();
    }
}
