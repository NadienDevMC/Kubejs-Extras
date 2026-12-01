package nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe;

import com.mojang.serialization.MapCodec;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ReactorRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, KubeJSInfinityExtras.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, KubeJSInfinityExtras.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FissionFuelRecipe>> FISSION_TYPE =
        TYPES.register("fission_fuel", () -> RecipeType.simple(KubeJSInfinityExtras.id("fission_fuel")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<FusionFuelRecipe>> FUSION_TYPE =
        TYPES.register("fusion_fuel", () -> RecipeType.simple(KubeJSInfinityExtras.id("fusion_fuel")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FissionFuelRecipe>> FISSION_SERIALIZER =
        SERIALIZERS.register("fission_fuel", () -> serializer(FissionFuelRecipe.CODEC, FissionFuelRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FusionFuelRecipe>> FUSION_SERIALIZER =
        SERIALIZERS.register("fusion_fuel", () -> serializer(FusionFuelRecipe.CODEC, FusionFuelRecipe.STREAM_CODEC));

    private ReactorRecipeTypes() {
    }

    private static <R extends Recipe<?>> RecipeSerializer<R> serializer(MapCodec<R> codec, StreamCodec<RegistryFriendlyByteBuf, R> streamCodec) {
        return new RecipeSerializer<>() {
            @Override
            public MapCodec<R> codec() {
                return codec;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, R> streamCodec() {
                return streamCodec;
            }
        };
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        SERIALIZERS.register(modBus);

        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> ReactorFuels.rebuild(event.getServer().getRecipeManager()));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> ReactorFuels.rebuild(event.getServer().getRecipeManager()));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                ReactorFuels.rebuild(event.getPlayerList().getServer().getRecipeManager());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> ReactorFuels.clear());

        if (FMLEnvironment.dist.isClient()) {
            ReactorFuelsClient.register();
        }
    }
}
