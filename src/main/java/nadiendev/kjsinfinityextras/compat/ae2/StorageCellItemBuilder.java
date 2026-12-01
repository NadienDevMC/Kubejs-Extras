package nadiendev.kjsinfinityextras.compat.ae2;

import appeng.api.client.StorageCellModels;
import appeng.api.stacks.AEKeyType;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.items.storage.BasicStorageCell;
import dev.latvian.mods.kubejs.color.SimpleColor;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import dev.latvian.mods.kubejs.registry.ModelledBuilderBase;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StorageCellItemBuilder extends ItemBuilder {
    static final List<StorageCellItemBuilder> CREATED = new ArrayList<>();

    private String keyType = "item";
    private int kilobytes = 1;
    private int bytesPerType = -1;
    private int totalTypes = -1;
    private double idleDrain = -1;
    private ResourceLocation driveModel;
    private boolean defaultUpgrades = true;
    private final Map<String, Integer> upgrades = new LinkedHashMap<>();
    private boolean customTexture;

    public StorageCellItemBuilder(ResourceLocation id) {
        super(id);
        maxStackSize(1);
        tint = (stack, index) -> new SimpleColor(BasicStorageCell.getColor(stack, index));
    }

    public StorageCellItemBuilder itemCell() {
        keyType = "item";
        return this;
    }

    public StorageCellItemBuilder fluidCell() {
        keyType = "fluid";
        return this;
    }

    public StorageCellItemBuilder keyType(String keyType) {
        this.keyType = keyType;
        return this;
    }

    public StorageCellItemBuilder kilobytes(int kilobytes) {
        if (kilobytes < 1) {
            throw new IllegalArgumentException("Storage cell '" + id + "': kilobytes must be at least 1");
        }

        this.kilobytes = kilobytes;
        return this;
    }

    public StorageCellItemBuilder capacity(int kilobytes) {
        return kilobytes(kilobytes);
    }

    public StorageCellItemBuilder bytesPerType(int bytes) {
        this.bytesPerType = Math.max(0, bytes);
        return this;
    }

    public StorageCellItemBuilder totalTypes(int types) {
        if (types < 1 || types > 63) {
            throw new IllegalArgumentException("Storage cell '" + id + "': totalTypes must be 1-63");
        }

        this.totalTypes = types;
        return this;
    }

    public StorageCellItemBuilder idleDrain(double aePerTick) {
        this.idleDrain = Math.max(0, aePerTick);
        return this;
    }

    public StorageCellItemBuilder driveModel(String model) {
        this.driveModel = ResourceLocation.parse(model);
        return this;
    }

    public StorageCellItemBuilder upgrade(String card, int max) {
        upgrades.put(card, Math.max(1, max));
        return this;
    }

    public StorageCellItemBuilder upgrade(String card) {
        return upgrade(card, 1);
    }

    public StorageCellItemBuilder noDefaultUpgrades() {
        this.defaultUpgrades = false;
        return this;
    }

    @Override
    public ModelledBuilderBase<Item> texture(String tex) {
        customTexture = true;
        return super.texture(tex);
    }

    static String tier(int kilobytes) {
        if (kilobytes <= 1) {
            return "1k";
        } else if (kilobytes <= 4) {
            return "4k";
        } else if (kilobytes <= 16) {
            return "16k";
        } else if (kilobytes <= 64) {
            return "64k";
        }

        return "256k";
    }

    private boolean isFluid() {
        String k = keyType.toLowerCase(Locale.ROOT);
        return k.equals("fluid") || k.equals("fluids") || k.equals("ae2:f");
    }

    private boolean isItem() {
        String k = keyType.toLowerCase(Locale.ROOT);
        return k.equals("item") || k.equals("items") || k.equals("ae2:i");
    }

    @SuppressWarnings("unchecked")
    private AEKeyType resolveKeyType() {
        if (isItem()) {
            return AEKeyType.items();
        } else if (isFluid()) {
            return AEKeyType.fluids();
        }

        Registry<AEKeyType> registry = (Registry<AEKeyType>) BuiltInRegistries.REGISTRY.get(AEKeyType.REGISTRY_KEY.location());
        AEKeyType type = registry == null ? null : registry.get(ResourceLocation.parse(keyType));

        if (type == null) {
            throw new IllegalArgumentException("Storage cell '" + id + "': unknown AE key type '" + keyType + "'");
        }

        return type;
    }

    @Override
    protected void generateItemModels(KubeAssetGenerator generator) {
        if (modelGenerator != null || !textures.isEmpty()) {
            super.generateItemModels(generator);
            return;
        }

        String housing = customTexture ? baseTexture : "ae2:item/" + (isFluid() ? "fluid" : "item") + "_storage_cell_" + tier(kilobytes);
        generator.itemModel(id, m -> {
            m.parent(parentModel != null ? parentModel : KubeAssetGenerator.GENERATED_ITEM_MODEL);
            m.texture("layer0", housing);
            m.texture("layer1", "ae2:item/storage_cell_led");
        });
    }

    @Override
    public Item transformObject(Item obj) {
        return ScriptLang.applyKey(super.transformObject(obj), langKey);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (ScriptLang.generatesBuilderLang(this, langKey)) {
            super.generateLang(lang);
        }
    }

    private transient String langKey;

    public StorageCellItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Item createObject() {
        AEKeyType type = resolveKeyType();
        int types = totalTypes > 0 ? totalTypes : type == AEKeyType.items() ? 63 : 18;
        int perType = bytesPerType >= 0 ? bytesPerType : kilobytes * 8;
        double drain = idleDrain >= 0 ? idleDrain : 0.5 + 0.5 * Math.max(0, Math.log(kilobytes) / Math.log(4));

        BasicStorageCell cell = new BasicStorageCell(createItemProperties(), drain, kilobytes, perType, types, type);

        ResourceLocation model = driveModel;

        if (model == null && (type == AEKeyType.items() || type == AEKeyType.fluids())) {
            model = ResourceLocation.fromNamespaceAndPath("ae2", "block/drive/cells/" + tier(kilobytes) + (type == AEKeyType.items() ? "_item_cell" : "_fluid_cell"));
        }

        if (model != null) {
            StorageCellModels.registerModel(cell, model);
        }

        CREATED.add(this);
        return cell;
    }

    @HideFromJS
    static void registerUpgrades() {
        String group = GuiText.StorageCells.getTranslationKey();

        for (StorageCellItemBuilder builder : CREATED) {
            Item cell = builder.get();

            try {
                if (builder.defaultUpgrades) {
                    if (builder.isItem()) {
                        Upgrades.add(AEItems.FUZZY_CARD, cell, 1, group);
                    }

                    Upgrades.add(AEItems.INVERTER_CARD, cell, 1, group);
                    Upgrades.add(AEItems.EQUAL_DISTRIBUTION_CARD, cell, 1, group);
                    Upgrades.add(AEItems.VOID_CARD, cell, 1, group);
                }

                for (Map.Entry<String, Integer> entry : builder.upgrades.entrySet()) {
                    Item card = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.getKey()));

                    if (card == Items.AIR || !Upgrades.isUpgradeCardItem(card)) {
                        KubeJSInfinityExtras.LOGGER.warn("Storage cell '{}': '{}' is not an AE2 upgrade card", builder.id, entry.getKey());
                        continue;
                    }

                    Upgrades.add(card, cell, entry.getValue(), group);
                }
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to register upgrades of storage cell '{}'", builder.id, ex);
            }
        }
    }
}
