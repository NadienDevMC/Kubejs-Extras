package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HostileNetworksRegistryKubeEvent implements KubeEvent {
    public static final String DATA_MODELS = "data_models";
    public static final String BLOCK_DATA_MODELS = "block_data_models";
    public static final String MODEL_TIERS = "model_tiers";
    public static final String PREDICTIONS = "predictions";
    public static final List<String> CATEGORIES = List.of(PREDICTIONS, DATA_MODELS, BLOCK_DATA_MODELS, MODEL_TIERS);

    static final Map<ResourceLocation, DataModelBuilder> MODELS = new LinkedHashMap<>();
    static final Map<ResourceLocation, ModelTierBuilder> TIERS = new LinkedHashMap<>();
    static final Set<ResourceLocation> REMOVED_MODELS = new LinkedHashSet<>();
    static final Set<ResourceLocation> REMOVED_TIERS = new LinkedHashSet<>();

    private final String category;

    public HostileNetworksRegistryKubeEvent(String category) {
        this.category = category;
    }

    public Object create(String name) {
        return switch (category) {
            case DATA_MODELS -> {
                ResourceLocation id = HnnJson.id(name, "kubejs");
                EntityDataModelBuilder builder = new EntityDataModelBuilder(id);
                REMOVED_MODELS.remove(id);
                MODELS.put(id, builder);
                yield builder;
            }
            case BLOCK_DATA_MODELS -> {
                ResourceLocation id = HnnJson.id(name, "kubejs");
                BlockDataModelBuilder builder = new BlockDataModelBuilder(id);
                REMOVED_MODELS.remove(id);
                MODELS.put(id, builder);
                yield builder;
            }
            case PREDICTIONS -> {
                PredictionItemBuilder builder = new PredictionItemBuilder(HnnJson.id(name, "kubejs"));
                KubeRegistration.add(Registries.ITEM, builder);
                yield builder;
            }
            case MODEL_TIERS -> {
                ResourceLocation id = tierId(name);
                ModelTierBuilder builder = new ModelTierBuilder(id);
                REMOVED_TIERS.remove(id);
                TIERS.put(id, builder);
                yield builder;
            }
            default -> throw new IllegalArgumentException("Unknown Hostile Neural Networks registry '" + category + "', expected one of " + CATEGORIES);
        };
    }

    public void remove(String name) {
        if (PREDICTIONS.equals(category)) {
            throw new IllegalArgumentException("Predictions are items and can not be removed here");
        }

        if (MODEL_TIERS.equals(category)) {
            ResourceLocation id = tierId(name);
            TIERS.remove(id);
            REMOVED_TIERS.add(id);
        } else {
            ResourceLocation id = HnnJson.id(name, "hostilenetworks");
            MODELS.remove(id);
            REMOVED_MODELS.add(id);
        }
    }

    private static ResourceLocation tierId(String name) {
        return ResourceLocation.fromNamespaceAndPath("hostilenetworks", HnnJson.tierKey(name));
    }
}
