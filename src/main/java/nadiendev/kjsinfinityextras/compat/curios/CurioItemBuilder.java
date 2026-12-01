package nadiendev.kjsinfinityextras.compat.curios;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class CurioItemBuilder {
    private static final int EFFECT_DURATION = 260;
    private static final int EFFECT_REFRESH = 200;

    public final ResourceLocation itemId;
    private final Set<String> slots = new LinkedHashSet<>();
    private final List<AttributeEntry> attributes = new ArrayList<>();
    private final List<SlotEntry> slotModifiers = new ArrayList<>();
    private final List<EffectEntry> effects = new ArrayList<>();
    private Consumer<CurioContext> onTick;
    private Consumer<CurioContext> onEquip;
    private Consumer<CurioContext> onUnequip;
    private Predicate<CurioContext> canEquip;
    private Predicate<CurioContext> canUnequip;
    private int fortune;
    private int looting;
    private boolean piglinNeutral;
    private boolean powderSnow;
    private boolean enderMask;
    private boolean equipFromUse;
    private ICurio.DropRule dropRule = ICurio.DropRule.DEFAULT;
    private ResourceLocation equipSound;

    public CurioItemBuilder(ResourceLocation itemId) {
        this.itemId = itemId;
    }

    public CurioItemBuilder slots(String... ids) {
        if (ids != null) {
            for (String id : ids) {
                if (id != null && !id.isBlank()) {
                    slots.add(CuriosRegistryKubeEvent.parseId(id).getPath());
                }
            }
        }

        return this;
    }

    public CurioItemBuilder attribute(String attribute, double amount, String operation) {
        ResourceLocation id = ResourceLocation.tryParse(attribute == null ? "" : attribute);

        if (id == null) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): " + itemId + " invalid attribute '" + attribute + "'");
            return this;
        }

        attributes.add(new AttributeEntry(id, amount, parseOperation(operation)));
        return this;
    }

    public CurioItemBuilder attribute(String attribute, double amount) {
        return attribute(attribute, amount, "add_value");
    }

    public CurioItemBuilder slotModifier(String slot, int amount) {
        if (slot != null && !slot.isBlank()) {
            slotModifiers.add(new SlotEntry(CuriosRegistryKubeEvent.parseId(slot).getPath(), amount));
        }

        return this;
    }

    public CurioItemBuilder effect(String effect, int amplifier) {
        ResourceLocation id = ResourceLocation.tryParse(effect == null ? "" : effect);

        if (id == null) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): " + itemId + " invalid effect '" + effect + "'");
            return this;
        }

        effects.add(new EffectEntry(id, Math.max(0, amplifier)));
        return this;
    }

    public CurioItemBuilder effect(String effect) {
        return effect(effect, 0);
    }

    public CurioItemBuilder onTick(Consumer<CurioContext> callback) {
        this.onTick = callback;
        return this;
    }

    public CurioItemBuilder onEquip(Consumer<CurioContext> callback) {
        this.onEquip = callback;
        return this;
    }

    public CurioItemBuilder onUnequip(Consumer<CurioContext> callback) {
        this.onUnequip = callback;
        return this;
    }

    private String equipMessage;
    private String unequipMessage;
    private float healAmount;
    private int healInterval;
    private float lockHealth = -1;

    public CurioItemBuilder equipMessage(String text) {
        this.equipMessage = text;
        return this;
    }

    public CurioItemBuilder unequipMessage(String text) {
        this.unequipMessage = text;
        return this;
    }

    public CurioItemBuilder heal(float amount, int everyTicks) {
        if (amount <= 0 || everyTicks < 1) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): " + itemId + " heal(amount, everyTicks) needs positive values");
            return this;
        }

        this.healAmount = amount;
        this.healInterval = everyTicks;
        return this;
    }

    public CurioItemBuilder lockBelowHealth(float health) {
        this.lockHealth = health;
        return this;
    }

    public CurioItemBuilder canEquip(Predicate<CurioContext> predicate) {
        this.canEquip = predicate;
        return this;
    }

    public CurioItemBuilder canUnequip(Predicate<CurioContext> predicate) {
        this.canUnequip = predicate;
        return this;
    }

    public CurioItemBuilder fortune(int levels) {
        this.fortune = levels;
        return this;
    }

    public CurioItemBuilder looting(int levels) {
        this.looting = levels;
        return this;
    }

    public CurioItemBuilder piglinNeutral() {
        this.piglinNeutral = true;
        return this;
    }

    public CurioItemBuilder powderSnowWalker() {
        this.powderSnow = true;
        return this;
    }

    public CurioItemBuilder enderMask() {
        this.enderMask = true;
        return this;
    }

    public CurioItemBuilder equipFromUse() {
        this.equipFromUse = true;
        return this;
    }

    public CurioItemBuilder dropRule(String rule) {
        String value = rule == null ? "" : rule.trim().toUpperCase(Locale.ROOT);
        value = switch (value) {
            case "KEEP" -> "ALWAYS_KEEP";
            case "DROP" -> "ALWAYS_DROP";
            default -> value;
        };

        try {
            this.dropRule = ICurio.DropRule.valueOf(value);
        } catch (IllegalArgumentException ex) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): " + itemId + " unknown drop rule '" + rule + "'");
        }

        return this;
    }

    public CurioItemBuilder equipSound(String sound) {
        this.equipSound = ResourceLocation.tryParse(sound == null ? "" : sound);
        return this;
    }

    @HideFromJS
    public Set<String> slotTags() {
        return slots;
    }

    @HideFromJS
    public void register() {
        if (!BuiltInRegistries.ITEM.containsKey(itemId)) {
            ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): item '" + itemId + "' does not exist, skipped");
            return;
        }

        Item item = BuiltInRegistries.ITEM.get(itemId);
        List<ResolvedAttribute> resolvedAttributes = new ArrayList<>();

        for (AttributeEntry entry : attributes) {
            Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.getHolder(entry.id).orElse(null);

            if (holder == null) {
                ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): " + itemId + " unknown attribute '" + entry.id + "'");
            } else {
                resolvedAttributes.add(new ResolvedAttribute(holder, entry.amount, entry.operation));
            }
        }

        List<ResolvedEffect> resolvedEffects = new ArrayList<>();

        for (EffectEntry entry : effects) {
            Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.getHolder(entry.id).orElse(null);

            if (holder == null) {
                ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): " + itemId + " unknown effect '" + entry.id + "'");
            } else {
                resolvedEffects.add(new ResolvedEffect(holder, entry.amplifier));
            }
        }

        SoundEvent sound = equipSound == null ? null : BuiltInRegistries.SOUND_EVENT.get(equipSound);
        CuriosApi.registerCurio(item, new ScriptCurio(this, resolvedAttributes, resolvedEffects, sound));
    }

    private static AttributeModifier.Operation parseOperation(String operation) {
        String value = operation == null ? "" : operation.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "add_multiplied_base", "multiply_base" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case "add_multiplied_total", "multiply_total", "multiply" -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
    }

    private record AttributeEntry(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
    }

    private record SlotEntry(String slot, int amount) {
    }

    private record EffectEntry(ResourceLocation id, int amplifier) {
    }

    private record ResolvedAttribute(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
    }

    private record ResolvedEffect(Holder<MobEffect> effect, int amplifier) {
    }

    private static final class ScriptCurio implements ICurioItem {
        private final CurioItemBuilder b;
        private final List<ResolvedAttribute> attributes;
        private final List<ResolvedEffect> effects;
        private final SoundEvent sound;

        ScriptCurio(CurioItemBuilder builder, List<ResolvedAttribute> attributes, List<ResolvedEffect> effects, SoundEvent sound) {
            this.b = builder;
            this.attributes = attributes;
            this.effects = effects;
            this.sound = sound;
        }

        private void run(String name, Consumer<CurioContext> callback, CurioContext ctx) {
            if (callback == null) {
                return;
            }

            try {
                callback.accept(ctx);
            } catch (Exception ex) {
                ConsoleJS.SERVER.error("Curio " + b.itemId + " " + name + " failed: " + ex.getMessage());
            }
        }

        private boolean test(String name, Predicate<CurioContext> predicate, CurioContext ctx) {
            if (predicate == null) {
                return true;
            }

            try {
                return predicate.test(ctx);
            } catch (Exception ex) {
                ConsoleJS.SERVER.error("Curio " + b.itemId + " " + name + " failed: " + ex.getMessage());
                return true;
            }
        }

        @Override
        public void curioTick(SlotContext slotContext, ItemStack stack) {
            LivingEntity entity = slotContext.entity();

            if (!effects.isEmpty() && !entity.level().isClientSide() && !slotContext.cosmetic()) {
                for (ResolvedEffect effect : effects) {
                    MobEffectInstance current = entity.getEffect(effect.effect);

                    if (current == null || current.getAmplifier() < effect.amplifier
                        || (current.getAmplifier() == effect.amplifier && !current.isInfiniteDuration() && current.getDuration() < EFFECT_REFRESH)) {
                        entity.addEffect(new MobEffectInstance(effect.effect, EFFECT_DURATION, effect.amplifier, true, false, true));
                    }
                }
            }

            if (entity.level().isClientSide() || slotContext.cosmetic()) {
                return;
            }

            if (b.healInterval > 0 && entity.tickCount % b.healInterval == 0 && entity.getHealth() < entity.getMaxHealth()) {
                entity.heal(b.healAmount);
            }

            run("onTick", b.onTick, new CurioContext(slotContext, stack, null));
        }

        private static boolean sameItem(ItemStack a, ItemStack b) {
            return !a.isEmpty() && ItemStack.isSameItem(a, b);
        }

        private static void tell(LivingEntity entity, String text) {
            if (text != null && entity instanceof Player player) {
                player.displayClientMessage(Component.literal(text), true);
            }
        }

        @Override
        public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
            if (slotContext.entity().level().isClientSide()) {
                return;
            }

            if (!sameItem(prevStack, stack)) {
                tell(slotContext.entity(), b.equipMessage);
            }

            run("onEquip", b.onEquip, new CurioContext(slotContext, stack, prevStack));
        }

        @Override
        public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
            LivingEntity entity = slotContext.entity();

            if (!effects.isEmpty() && !entity.level().isClientSide() && !ItemStack.isSameItem(stack, newStack)) {
                for (ResolvedEffect effect : effects) {
                    MobEffectInstance current = entity.getEffect(effect.effect);

                    if (current != null && current.getAmplifier() == effect.amplifier && current.isAmbient()
                        && !current.isInfiniteDuration() && current.getDuration() <= EFFECT_DURATION) {
                        entity.removeEffect(effect.effect);
                    }
                }
            }

            if (entity.level().isClientSide()) {
                return;
            }

            if (!sameItem(newStack, stack)) {
                tell(entity, b.unequipMessage);
            }

            run("onUnequip", b.onUnequip, new CurioContext(slotContext, stack, newStack));
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return test("canEquip", b.canEquip, new CurioContext(slotContext, stack, null));
        }

        @Override
        public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
            if (b.lockHealth >= 0 && slotContext.entity().getHealth() <= b.lockHealth) {
                return false;
            }

            return test("canUnequip", b.canUnequip, new CurioContext(slotContext, stack, null));
        }

        @Override
        public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
            Multimap<Holder<Attribute>, AttributeModifier> map = LinkedHashMultimap.create();

            if (slotContext.cosmetic()) {
                return map;
            }

            for (int i = 0; i < attributes.size(); i++) {
                ResolvedAttribute entry = attributes.get(i);
                ResourceLocation modifierId = id.withSuffix("/kubejs_attribute_" + i);
                map.put(entry.attribute, new AttributeModifier(modifierId, entry.amount, entry.operation));
            }

            for (int i = 0; i < b.slotModifiers.size(); i++) {
                SlotEntry entry = b.slotModifiers.get(i);
                CuriosApi.addSlotModifier(map, entry.slot, id.withSuffix("/kubejs_slot_" + i), entry.amount, AttributeModifier.Operation.ADD_VALUE);
            }

            return map;
        }

        @Override
        public int getFortuneLevel(SlotContext slotContext, LootContext lootContext, ItemStack stack) {
            return b.fortune;
        }

        @Override
        public int getLootingLevel(SlotContext slotContext, LootContext lootContext, ItemStack stack) {
            return b.looting;
        }

        @Override
        public boolean makesPiglinsNeutral(SlotContext slotContext, ItemStack stack) {
            return b.piglinNeutral;
        }

        @Override
        public boolean canWalkOnPowderedSnow(SlotContext slotContext, ItemStack stack) {
            return b.powderSnow;
        }

        @Override
        public boolean isEnderMask(SlotContext slotContext, EnderMan enderMan, ItemStack stack) {
            return b.enderMask;
        }

        @Override
        public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
            return b.equipFromUse;
        }

        @Override
        public ICurio.DropRule getDropRule(SlotContext slotContext, DamageSource source, boolean recentlyHit, ItemStack stack) {
            return b.dropRule;
        }

        @Override
        public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
            return sound == null ? ICurioItem.super.getEquipSound(slotContext, stack) : new ICurio.SoundInfo(sound, 1.0F, 1.0F);
        }
    }
}
