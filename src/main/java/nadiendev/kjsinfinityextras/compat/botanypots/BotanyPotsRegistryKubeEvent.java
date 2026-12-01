package nadiendev.kjsinfinityextras.compat.botanypots;

import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.Registries;

import java.util.ArrayList;
import java.util.List;

public class BotanyPotsRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("pots");

    private final String category;
    private final List<PotBlockBuilder> created = new ArrayList<>();

    public BotanyPotsRegistryKubeEvent(String category) {
        this.category = category;
    }

    public PotBlockBuilder create(String name) {
        if (!"pots".equals(category)) {
            throw new IllegalArgumentException("Unknown Botany Pots registry '" + category + "', expected one of " + CATEGORIES);
        }

        PotBlockBuilder builder = new PotBlockBuilder(KubeRegistration.id(name, "kubejs"));
        KubeRegistration.add(Registries.BLOCK, builder);
        created.add(builder);
        return builder;
    }

    @Override
    public void afterPosted(EventResult result) {
        created.forEach(KubeRegistration::addBlockItem);
    }
}
