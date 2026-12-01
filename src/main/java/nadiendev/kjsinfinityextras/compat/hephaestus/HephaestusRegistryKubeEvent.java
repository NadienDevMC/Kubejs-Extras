package nadiendev.kjsinfinityextras.compat.hephaestus;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class HephaestusRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("fluids", "fuels", "casts", "walls", "tanks", "drains", "controllers");

    private final String category;
    private final List<BuilderBase<?>> created = new ArrayList<>();
    private boolean finished;

    public HephaestusRegistryKubeEvent(String category) {
        this.category = category;
    }

    public Object create(String name) {
        ResourceLocation id = HephaestusJson.id(name, "kubejs");

        switch (category) {
            case "fluids" -> {
                MoltenFluidBuilder builder = new MoltenFluidBuilder(id);

                if (HephaestusRegistration.add(Registries.FLUID, builder)) {
                    created.add(builder);
                }

                return builder;
            }
            case "fuels" -> {
                FuelBuilder builder = new FuelBuilder(id);
                FuelBuilder.ALL.put(id, builder);
                return builder;
            }
            case "casts" -> {
                CastItemBuilder builder = new CastItemBuilder(id);

                if (HephaestusRegistration.add(Registries.ITEM, builder)) {
                    created.add(builder);
                }

                return builder;
            }
            case "walls" -> {
                return block(new SmelteryWallBlockBuilder(id));
            }
            case "tanks" -> {
                return block(new SmelteryTankBlockBuilder(id));
            }
            case "drains" -> {
                return block(new SmelteryIoBlockBuilder(id));
            }
            case "controllers" -> {
                return block(new SmelteryControllerBlockBuilder(id));
            }
            default -> {
                HephaestusJson.error("Unknown HephaestusEvents.registry category '" + category + "', expected one of " + CATEGORIES);
                return null;
            }
        }
    }

    private <B extends BuilderBase<?>> B block(B builder) {
        @SuppressWarnings("unchecked")
        BuilderBase<Block> block = (BuilderBase<Block>) builder;

        if (HephaestusRegistration.add(Registries.BLOCK, block)) {
            created.add(builder);
        }

        return builder;
    }

    @HideFromJS
    public void finish() {
        if (finished) {
            return;
        }

        finished = true;

        for (BuilderBase<?> builder : created) {
            try {
                HephaestusRegistration.addChildren(builder);
            } catch (Exception ex) {
                HephaestusJson.error("Failed to register '" + builder.id + "' from HephaestusEvents.registry('" + category + "')", ex);
            }
        }
    }
}
