package nadiendev.kjsinfinityextras.compat.hephaestus;

import dev.latvian.mods.kubejs.registry.AdditionalObjectRegistry;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.RegistryObjectStorage;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class HephaestusRegistration {
    private HephaestusRegistration() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <T> boolean add(ResourceKey<Registry<T>> key, BuilderBase<? extends T> builder) {
        builder.registryKey = (ResourceKey) key;
        RegistryObjectStorage<T> storage = RegistryObjectStorage.of(key);

        if (storage.objects.containsKey(builder.id)) {
            HephaestusJson.error("Duplicate " + key.location() + " entry '" + builder.id + "', ignored");
            return false;
        }

        storage.objects.put(builder.id, builder);
        RegistryObjectStorage.ALL_BUILDERS.add(builder);
        return true;
    }

    public static void addChildren(BuilderBase<?> builder) {
        builder.createAdditionalObjects(new AdditionalObjectRegistry() {
            @Override
            public <R> void add(ResourceKey<Registry<R>> key, BuilderBase<? extends R> child) {
                if (HephaestusRegistration.add(key, child)) {
                    addChildren(child);
                }
            }
        });
    }
}
