package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.RegistryObjectStorage;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

final class KubeRegistration {
    private KubeRegistration() {
    }

    static ResourceLocation id(String name) {
        return name.indexOf(':') >= 0 ? ResourceLocation.parse(name) : ResourceLocation.fromNamespaceAndPath("kubejs", name);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static <T> void add(ResourceKey<Registry<T>> key, BuilderBase<? extends T> builder) {
        builder.registryKey = (ResourceKey) key;
        RegistryObjectStorage<T> storage = RegistryObjectStorage.of(key);

        if (storage.objects.containsKey(builder.id)) {
            throw new IllegalArgumentException("Duplicate " + key.location() + " entry '" + builder.id + "'");
        }

        storage.objects.put(builder.id, builder);
        RegistryObjectStorage.ALL_BUILDERS.add(builder);
    }
}
