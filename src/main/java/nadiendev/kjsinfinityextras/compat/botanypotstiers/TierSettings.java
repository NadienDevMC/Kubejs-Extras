package nadiendev.kjsinfinityextras.compat.botanypotstiers;

import com.ultramega.botanypotstiers.common.impl.BotanyPotsTiersMod;
import com.ultramega.botanypotstiers.common.impl.PotTier;
import com.ultramega.botanypotstiers.common.impl.config.Config;
import com.ultramega.botanypotstiers.common.impl.config.Gameplay;
import com.ultramega.botanypotstiers.common.impl.config.Recipes;

public class TierSettings {
    private final PotTier tier;

    TierSettings(PotTier tier) {
        this.tier = tier;
    }

    private static Config config() {
        return BotanyPotsTiersMod.CONFIG.get();
    }

    public TierSettings speedMultiplier(int value) {
        Gameplay g = config().gameplay;
        switch (tier) {
            case ELITE -> g.elite_botany_pot_speed_multiplier = value;
            case ULTRA -> g.ultra_botany_pot_speed_multiplier = value;
            case MEGA -> g.mega_botany_pot_speed_multiplier = value;
        }
        return this;
    }

    public TierSettings outputMultiplier(int value) {
        Gameplay g = config().gameplay;
        switch (tier) {
            case ELITE -> g.elite_botany_pot_output_multiplier = value;
            case ULTRA -> g.ultra_botany_pot_output_multiplier = value;
            case MEGA -> g.mega_botany_pot_output_multiplier = value;
        }
        return this;
    }

    public TierSettings craftBasic(boolean value) {
        Recipes r = config().recipes;
        switch (tier) {
            case ELITE -> r.craft_elite_basic_pots = value;
            case ULTRA -> r.craft_ultra_basic_pots = value;
            case MEGA -> r.craft_mega_basic_pots = value;
        }
        return this;
    }

    public TierSettings craftHopper(boolean value) {
        Recipes r = config().recipes;
        switch (tier) {
            case ELITE -> r.craft_elite_hopper_pots = value;
            case ULTRA -> r.craft_ultra_hopper_pots = value;
            case MEGA -> r.craft_mega_hopper_pots = value;
        }
        return this;
    }

    public TierSettings craftWaxed(boolean value) {
        Recipes r = config().recipes;
        switch (tier) {
            case ELITE -> r.craft_elite_wax_pots = value;
            case ULTRA -> r.craft_ultra_wax_pots = value;
            case MEGA -> r.craft_mega_wax_pots = value;
        }
        return this;
    }

    public int getSpeedMultiplier() {
        return tier.getSpeedMultiplier();
    }

    public int getOutputMultiplier() {
        return tier.getOutputMultiplier();
    }
}
