package nadiendev.kjsinfinityextras.compat.ftbechoes;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class EchoDefinitionsKubeEvent implements KubeEvent {
    final Map<ResourceLocation, EchoBuilder> created = new LinkedHashMap<>();
    final Set<ResourceLocation> removed = new LinkedHashSet<>();

    public EchoBuilder create(ResourceLocation id) {
        EchoBuilder builder = new EchoBuilder(id);
        created.put(id, builder);
        removed.remove(id);
        return builder;
    }

    public void remove(ResourceLocation id) {
        created.remove(id);
        removed.add(id);
    }
}
