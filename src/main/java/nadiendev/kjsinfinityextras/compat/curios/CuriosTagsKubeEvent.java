package nadiendev.kjsinfinityextras.compat.curios;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.server.tag.TagKubeEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public class CuriosTagsKubeEvent implements KubeEvent {
    private final TagKubeEvent tags;

    public CuriosTagsKubeEvent(TagKubeEvent tags) {
        this.tags = tags;
    }

    public CuriosTagsKubeEvent add_item_tag(ResourceLocation tag, Object... items) {
        if (check(Registries.ITEM, "add_item_tag", tag)) {
            tags.add(tag, items);
        }

        return this;
    }

    public CuriosTagsKubeEvent remove_item_tag(ResourceLocation tag, Object... items) {
        if (check(Registries.ITEM, "remove_item_tag", tag)) {
            tags.remove(tag, items);
        }

        return this;
    }

    public CuriosTagsKubeEvent add_block_tag(ResourceLocation tag, Object... blocks) {
        if (check(Registries.BLOCK, "add_block_tag", tag)) {
            tags.add(tag, blocks);
        }

        return this;
    }

    public CuriosTagsKubeEvent remove_block_tag(ResourceLocation tag, Object... blocks) {
        if (check(Registries.BLOCK, "remove_block_tag", tag)) {
            tags.remove(tag, blocks);
        }

        return this;
    }

    private boolean check(Object registry, String method, ResourceLocation tag) {
        if (!registry.equals(tags.registryKey)) {
            String expected = Registries.ITEM.equals(registry) ? "item" : "block";
            ConsoleJS.SERVER.error("CuriosEvents.tags: " + method + "('" + tag + "') only works in CuriosEvents.tags('" + expected + "', ...)");
            return false;
        }

        return true;
    }
}
