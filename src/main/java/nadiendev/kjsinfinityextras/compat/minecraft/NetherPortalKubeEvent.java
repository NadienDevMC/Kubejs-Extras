package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.item.ItemPredicate;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class NetherPortalKubeEvent implements KubeEvent {
    private final NetherPortalRules rules;

    public NetherPortalKubeEvent(NetherPortalRules rules) {
        this.rules = rules;
    }

    public NetherPortalKubeEvent activator(ItemPredicate item) {
        if (item == null || item == ItemPredicate.NONE) {
            ConsoleJS.STARTUP.error("PortalEvents.nether: activator() needs an item");
        } else {
            rules.activators.add(item);
        }

        return this;
    }

    public NetherPortalKubeEvent consume(boolean consume) {
        rules.consume = consume;
        return this;
    }

    public NetherPortalKubeEvent damage(int damage) {
        if (damage < 0) {
            ConsoleJS.STARTUP.error("PortalEvents.nether: damage must be 0 or more, got " + damage);
        } else {
            rules.damage = damage;
        }

        return this;
    }

    public NetherPortalKubeEvent disableFire() {
        rules.fireLights = false;
        return this;
    }

    public NetherPortalKubeEvent fire(boolean enabled) {
        rules.fireLights = enabled;
        return this;
    }

    public NetherPortalKubeEvent sound(String id) {
        return sound(id, rules.volume, rules.pitch);
    }

    public NetherPortalKubeEvent sound(String id, float volume, float pitch) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);

        if (location == null) {
            ConsoleJS.STARTUP.error("PortalEvents.nether: invalid sound id '" + id + "'");
            return this;
        }

        rules.sound = location;
        rules.volume = volume;
        rules.pitch = pitch;
        return this;
    }

    public NetherPortalKubeEvent noSound() {
        rules.sound = null;
        return this;
    }

    public NetherPortalKubeEvent dimensions(String... ids) {
        rules.dimensions.clear();

        if (ids != null) {
            for (String id : ids) {
                ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);

                if (location == null) {
                    ConsoleJS.STARTUP.error("PortalEvents.nether: invalid dimension '" + id + "'");
                } else {
                    rules.dimensions.add(ResourceKey.create(Registries.DIMENSION, location));
                }
            }
        }

        if (rules.dimensions.isEmpty()) {
            rules.dimensions.add(Level.OVERWORLD);
            rules.dimensions.add(Level.NETHER);
        }

        return this;
    }

    public NetherPortalKubeEvent requireSneaking(boolean sneaking) {
        rules.requireSneaking = sneaking;
        return this;
    }
}
