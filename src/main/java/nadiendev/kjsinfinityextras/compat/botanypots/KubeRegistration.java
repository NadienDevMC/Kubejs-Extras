package nadiendev.kjsinfinityextras.compat.botanypots;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.RegistryObjectStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class KubeRegistration {
    private KubeRegistration() {
    }

    public static ResourceLocation id(String name, String defaultNamespace) {
        return name.indexOf(':') >= 0 ? ResourceLocation.parse(name) : ResourceLocation.fromNamespaceAndPath(defaultNamespace, name);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <T> void add(ResourceKey<Registry<T>> key, BuilderBase<? extends T> builder) {
        builder.registryKey = (ResourceKey) key;
        RegistryObjectStorage<T> storage = RegistryObjectStorage.of(key);

        if (storage.objects.containsKey(builder.id)) {
            throw new IllegalArgumentException("Duplicate " + key.location() + " entry '" + builder.id + "'");
        }

        storage.objects.put(builder.id, builder);
        RegistryObjectStorage.ALL_BUILDERS.add(builder);
    }

    public static void addBlockItem(BlockBuilder builder) {
        if (builder.itemBuilder != null) {
            add(Registries.ITEM, builder.itemBuilder);
        }
    }
}
