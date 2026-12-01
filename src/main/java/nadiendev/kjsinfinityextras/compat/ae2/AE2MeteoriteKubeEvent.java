package nadiendev.kjsinfinityextras.compat.ae2;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AE2MeteoriteKubeEvent implements KubeEvent {
    static final String PRESS_TAG = "ae2:inscriber_presses";
    static final List<String> AE2_PRESSES = List.of(
            "ae2:calculation_processor_press",
            "ae2:engineering_processor_press",
            "ae2:logic_processor_press",
            "ae2:silicon_press");

    static final class Entry {
        String name;
        final boolean tag;
        int min = 1;
        int max = 1;
        float chance = 1F;
        int weight = 0;
        boolean expand = false;

        boolean notWithSilkTouch = false;

        Entry(String name, boolean tag) {
            this.name = name;
            this.tag = tag;
        }

        Entry copy(String newName, boolean newTag) {
            Entry e = new Entry(newName, newTag);
            e.min = min;
            e.max = max;
            e.chance = chance;
            e.weight = weight;
            e.expand = expand;
            e.notWithSilkTouch = notWithSilkTouch;
            return e;
        }

        String display() {
            return tag ? "#" + name : name;
        }
    }

    final List<Entry> entries = new ArrayList<>();
    int rollsMin = 1;
    int rollsMax = 1;
    boolean silkTouch = true;
    @Nullable
    ResourceLocation container = null;
    @Nullable
    ResourceLocation chestLootTable = null;
    @Nullable
    String displayName = null;
    @Nullable
    String langKey = null;
    @Nullable
    private Entry last = null;

    public AE2MeteoriteKubeEvent() {
        entries.add(new Entry(PRESS_TAG, true));
        Entry guide = new Entry("ae2:guide", false);
        guide.notWithSilkTouch = true;
        entries.add(guide);
    }

    private static void error(String message) {
        ConsoleJS.SERVER.error("AE2Events.meteorite: " + message);
    }

    public AE2MeteoriteKubeEvent addItem(String item) {
        if (item == null || item.isBlank()) {
            error("addItem() needs an item id");
            return this;
        }

        String text = item.trim();
        int count = 1;
        int x = text.indexOf("x ");

        if (x > 0) {
            try {
                count = Integer.parseInt(text.substring(0, x).trim());
                text = text.substring(x + 2).trim();
            } catch (NumberFormatException ignored) {
            }
        }

        return addItem(text, count);
    }

    public AE2MeteoriteKubeEvent addItem(String item, int count) {
        Entry entry = parse(item, "addItem");

        if (entry == null) {
            return this;
        }

        entry.min = Math.max(1, count);
        entry.max = entry.min;
        entries.add(entry);
        last = entry;
        return this;
    }

    public AE2MeteoriteKubeEvent removeItem(String item) {
        if (item == null || item.isBlank()) {
            error("removeItem() needs an item id");
            return this;
        }

        boolean tag = item.startsWith("#");
        String name = normalize(tag ? item.substring(1) : item);
        splitPressTagIfNeeded(name, tag);

        if (!entries.removeIf(e -> e.tag == tag && e.name.equals(name))) {
            ConsoleJS.SERVER.warn("AE2Events.meteorite: removeItem('" + item + "') matched nothing");
        }

        if (last != null && !entries.contains(last)) {
            last = null;
        }

        return this;
    }

    public AE2MeteoriteKubeEvent replaceItem(String from, String to) {
        if (from == null || from.isBlank()) {
            error("replaceItem() needs the item to replace");
            return this;
        }

        Entry target = parse(to, "replaceItem");

        if (target == null) {
            return this;
        }

        boolean tag = from.startsWith("#");
        String name = normalize(tag ? from.substring(1) : from);
        splitPressTagIfNeeded(name, tag);
        boolean found = false;

        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);

            if (e.tag == tag && e.name.equals(name)) {
                Entry replaced = e.copy(target.name, target.tag);
                entries.set(i, replaced);
                last = replaced;
                found = true;
            }
        }

        if (!found) {
            ConsoleJS.SERVER.warn("AE2Events.meteorite: replaceItem('" + from + "', ...) matched nothing");
        }

        return this;
    }

    public AE2MeteoriteKubeEvent clear() {
        entries.clear();
        last = null;
        return this;
    }

    public AE2MeteoriteKubeEvent count(int count) {
        return count(count, count);
    }

    public AE2MeteoriteKubeEvent count(int min, int max) {
        if (requireLast("count")) {
            last.min = Math.max(1, Math.min(min, max));
            last.max = Math.max(last.min, Math.max(min, max));
        }

        return this;
    }

    public AE2MeteoriteKubeEvent chance(float chance) {
        if (requireLast("chance")) {
            if (chance <= 0F || chance > 1F) {
                error("chance(" + chance + ") must be in (0, 1]");
            } else {
                last.chance = chance;
            }
        }

        return this;
    }

    public AE2MeteoriteKubeEvent weight(int weight) {
        if (requireLast("weight")) {
            if (weight < 1) {
                error("weight(" + weight + ") must be 1 or more");
            } else {
                last.weight = weight;
            }
        }

        return this;
    }

    public AE2MeteoriteKubeEvent expand() {
        if (requireLast("expand")) {
            if (!last.tag) {
                error("expand() only applies to tag entries ('#...'), not " + last.name);
            } else {
                last.expand = true;
            }
        }

        return this;
    }

    public AE2MeteoriteKubeEvent rolls(int rolls) {
        return rolls(rolls, rolls);
    }

    public AE2MeteoriteKubeEvent rolls(int min, int max) {
        rollsMin = Math.max(0, Math.min(min, max));
        rollsMax = Math.max(rollsMin, Math.max(min, max));
        return this;
    }

    public AE2MeteoriteKubeEvent silkTouch(boolean silkTouch) {
        this.silkTouch = silkTouch;
        return this;
    }

    public AE2MeteoriteKubeEvent useChest() {
        return container("minecraft:chest");
    }

    public AE2MeteoriteKubeEvent container(String block) {
        ResourceLocation id = ResourceLocation.tryParse(normalize(block == null ? "" : block));

        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
            error("container('" + block + "'): unknown block, the meteorite keeps its current center");
            return this;
        }

        container = id;
        return this;
    }

    public AE2MeteoriteKubeEvent useCube() {
        container = null;
        return this;
    }

    public AE2MeteoriteKubeEvent chestLootTable(String lootTable) {
        ResourceLocation id = ResourceLocation.tryParse(normalize(lootTable == null ? "" : lootTable));

        if (id == null) {
            error("chestLootTable('" + lootTable + "'): invalid loot table id");
        } else {
            chestLootTable = id;
        }

        return this;
    }

    public AE2MeteoriteKubeEvent displayName(String name) {
        displayName = name;
        langKey = null;
        return this;
    }

    public AE2MeteoriteKubeEvent lang(String key) {
        langKey = key;
        displayName = null;
        return this;
    }

    boolean crater = true;
    boolean mysterious = true;
    boolean budding = true;
    boolean quartzBlock = true;
    final Set<String> dimensions = new LinkedHashSet<>();

    public AE2MeteoriteKubeEvent meteor_crater(boolean value) {
        crater = value;
        return this;
    }

    public AE2MeteoriteKubeEvent meteor_mysterious(boolean value) {
        mysterious = value;
        return this;
    }

    public AE2MeteoriteKubeEvent meteor_budding(boolean value) {
        budding = value;
        return this;
    }

    public AE2MeteoriteKubeEvent meteor_quartzblock(boolean value) {
        quartzBlock = value;
        return this;
    }

    public AE2MeteoriteKubeEvent meteor_dimension(String... values) {
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.isBlank()) {
                    dimensions.add(value.trim());
                }
            }
        }

        return this;
    }

    @HideFromJS
    public boolean crater() {
        return crater;
    }

    @HideFromJS
    public boolean mysterious() {
        return mysterious;
    }

    @HideFromJS
    public boolean budding() {
        return budding;
    }

    @HideFromJS
    public boolean quartzBlock() {
        return quartzBlock;
    }

    private boolean requireLast(String method) {
        if (last == null) {
            error("." + method + "() must follow addItem() or replaceItem()");
            return false;
        }

        return true;
    }

    private static String normalize(String id) {
        String text = id.trim().toLowerCase(Locale.ROOT);
        return text.contains(":") ? text : "minecraft:" + text;
    }

    @Nullable
    private static Entry parse(String item, String method) {
        if (item == null || item.isBlank()) {
            error(method + "() needs an item id");
            return null;
        }

        boolean tag = item.startsWith("#");
        String name = normalize(tag ? item.substring(1) : item);
        ResourceLocation id = ResourceLocation.tryParse(name);

        if (id == null) {
            error(method + "('" + item + "'): invalid id");
            return null;
        }

        if (!tag && !BuiltInRegistries.ITEM.containsKey(id)) {
            error(method + "('" + item + "'): unknown item");
            return null;
        }

        return new Entry(id.toString(), tag);
    }

    private void splitPressTagIfNeeded(String name, boolean tag) {
        if (tag || !AE2_PRESSES.contains(name)) {
            return;
        }

        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);

            if (e.tag && e.name.equals(PRESS_TAG) && !e.expand) {
                entries.remove(i);

                for (int j = 0; j < AE2_PRESSES.size(); j++) {
                    entries.add(i + j, e.copy(AE2_PRESSES.get(j), false));
                }

                return;
            }
        }
    }
}
