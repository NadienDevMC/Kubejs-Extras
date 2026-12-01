package nadiendev.kjsinfinityextras.compat.botania;

import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import velrondevs.botania.common.item.material.RuneItem;

public class RuneItemBuilder extends ItemBuilder {
    public RuneItemBuilder(ResourceLocation id) {
        super(id);
        texture("botania:item/rune_mana");
        tag(new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath("botania", "runes")});
    }

    @Override
    public Item createObject() {
        return new RuneItem(createItemProperties());
    }
}
