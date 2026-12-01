package nadiendev.kjsinfinityextras.compat.create;

import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.utility.BlockHelper;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class CreateHeatKubeEvent implements KubeEvent {
    public static final String BASIN = "basin";
    public static final String BOILER = "boiler";
    public static final List<String> SYSTEMS = List.of(BASIN, BOILER);

    private final String system;
    private final String name;

    public CreateHeatKubeEvent(String system) {
        this.system = system;
        this.name = "CreateHeatEvents.registry('" + system + "')";
    }

    public String getSystem() {
        return system;
    }

    public CreateHeatKubeEvent add(Object block, Object heat) {
        if (isBasin()) {
            HeatLevel level = BasinHeat.parse(heat);

            if (level == null) {
                ConsoleJS.STARTUP.error(name + ".add: '" + heat + "' is not a heat level (none, smouldering, fading, kindled, seething), entry skipped");
                return this;
            }

            for (HeatTarget target : targets("add", block)) {
                BasinHeat.RULES.add(target, state -> level);
            }
        } else {
            if (!(heat instanceof Number number) || Float.isNaN(number.floatValue())) {
                ConsoleJS.STARTUP.error(name + ".add: '" + heat + "' is not a boiler heat (a number: 0 passive, 1+ active, -1 none), entry skipped");
                return this;
            }

            Float value = number.floatValue();

            for (HeatTarget target : targets("add", block)) {
                BoilerHeat.RULES.add(target, state -> value);
            }
        }

        return this;
    }

    public CreateHeatKubeEvent passive(Object block) {
        for (HeatTarget target : targets("passive", block)) {
            if (isBasin()) {
                BasinHeat.RULES.add(target, state -> BlockHelper.isNotUnheated(state) ? HeatLevel.SMOULDERING : HeatLevel.NONE);
            } else {
                BoilerHeat.RULES.add(target, state -> BlockHelper.isNotUnheated(state) ? (float) BoilerHeater.PASSIVE_HEAT : (float) BoilerHeater.NO_HEAT);
            }
        }

        return this;
    }

    public CreateHeatKubeEvent byState(Object block, @Nullable StateFunction function) {
        if (function == null) {
            ConsoleJS.STARTUP.error(name + ".byState: missing callback for '" + block + "', entry skipped");
            return this;
        }

        for (HeatTarget target : targets("byState", block)) {
            if (isBasin()) {
                BasinHeat.RULES.add(target, HeatRules.scripted(name, target.source, function, BasinHeat::convert));
            } else {
                BoilerHeat.RULES.add(target, HeatRules.scripted(name, target.source, function, BoilerHeat::convert));
            }
        }

        return this;
    }

    public CreateHeatKubeEvent remove(Object block) {
        for (HeatTarget target : targets("remove", block)) {
            if (isBasin()) {
                BasinHeat.RULES.add(target, state -> HeatLevel.NONE);
            } else {
                BoilerHeat.RULES.add(target, state -> (float) BoilerHeater.NO_HEAT);
            }
        }

        return this;
    }

    private boolean isBasin() {
        return BASIN.equals(system);
    }

    private List<HeatTarget> targets(String method, @Nullable Object input) {
        List<Object> raw = new ArrayList<>();

        if (input instanceof Iterable<?> iterable) {
            iterable.forEach(raw::add);
        } else if (input != null && input.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(input); i++) {
                raw.add(Array.get(input, i));
            }
        } else {
            raw.add(input);
        }

        List<HeatTarget> targets = new ArrayList<>(raw.size());

        for (Object entry : raw) {
            HeatTarget target = HeatTarget.parse(name + "." + method, entry);

            if (target != null) {
                targets.add(target);
            }
        }

        return targets;
    }
}
