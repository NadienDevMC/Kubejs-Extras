package nadiendev.kjsinfinityextras.compat.nuclearcraft.schema;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import igentuman.nc.api.particle.ParticleIngredient;
import igentuman.nc.api.particle.ParticleStack;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ParticleKubeRecipe extends KubeRecipe {
    private static final long DEFAULT_MAX_ENERGY = Long.MAX_VALUE;

    @Nullable
    private final RecipeKey<ParticleIngredient> singleInput;
    @Nullable
    private final RecipeKey<List<ParticleIngredient>> multiInput;
    private final RecipeKey<List<ParticleStack>> outputs;
    private final String typeName;

    public ParticleKubeRecipe(String typeName, @Nullable RecipeKey<ParticleIngredient> singleInput,
                              @Nullable RecipeKey<List<ParticleIngredient>> multiInput, RecipeKey<List<ParticleStack>> outputs) {
        this.typeName = typeName;
        this.singleInput = singleInput;
        this.multiInput = multiInput;
        this.outputs = outputs;
    }

    private static ResourceLocation particleId(String id) {
        return id.indexOf(':') >= 0 ? ResourceLocation.parse(id) : ResourceLocation.fromNamespaceAndPath("nuclearcraft", id);
    }

    private List<ParticleIngredient> inputs() {
        List<ParticleIngredient> list = multiInput == null ? null : getValue(multiInput);
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }

    @Nullable
    private ParticleIngredient lastInput() {
        if (singleInput != null) {
            return getValue(singleInput);
        }

        List<ParticleIngredient> list = inputs();
        return list.isEmpty() ? null : list.getLast();
    }

    private void replaceLastInput(ParticleIngredient value) {
        if (singleInput != null) {
            setValue(singleInput, value);
        } else if (multiInput != null) {
            List<ParticleIngredient> list = inputs();

            if (list.isEmpty()) {
                list.add(value);
            } else {
                list.set(list.size() - 1, value);
            }

            setValue(multiInput, list);
        }
    }

    private void report(String message) {
        ConsoleJS.SERVER.error("nuclearcraft:" + typeName + ": " + message);
    }

    @Nullable
    private ParticleIngredient requireInput(String method) {
        ParticleIngredient last = lastInput();

        if (last == null) {
            report("call .species(id, amount) before ." + method + "()");
        }

        return last;
    }

    public ParticleKubeRecipe species(String id, long amount) {
        ResourceLocation particle = particleId(id);

        if (singleInput != null) {
            ParticleIngredient current = getValue(singleInput);

            if (current == null) {
                setValue(singleInput, new ParticleIngredient(Set.of(particle), amount, 0L, DEFAULT_MAX_ENERGY, 0.0));
            } else {
                Set<ResourceLocation> species = new LinkedHashSet<>(current.species());
                species.add(particle);
                setValue(singleInput, new ParticleIngredient(species, amount, current.minimumEnergyKeV(), current.maximumEnergyKeV(), current.minimumFocus()));
            }
        } else if (multiInput != null) {
            List<ParticleIngredient> list = inputs();
            list.add(new ParticleIngredient(Set.of(particle), amount, 0L, DEFAULT_MAX_ENERGY, 0.0));
            setValue(multiInput, list);
        }

        return this;
    }

    public ParticleKubeRecipe species(String id) {
        return species(id, 1L);
    }

    public ParticleKubeRecipe minEnergy(long keV) {
        ParticleIngredient last = requireInput("minEnergy");

        if (last == null) {
            return this;
        }

        long max = Math.max(last.maximumEnergyKeV(), keV);
        replaceLastInput(new ParticleIngredient(last.species(), last.amount(), keV, max, last.minimumFocus()));
        return this;
    }

    public ParticleKubeRecipe maxEnergy(long keV) {
        ParticleIngredient last = requireInput("maxEnergy");

        if (last == null) {
            return this;
        }

        if (keV < last.minimumEnergyKeV()) {
            report("maxEnergy(" + keV + ") is below minEnergy(" + last.minimumEnergyKeV() + ")");
            return this;
        }

        replaceLastInput(new ParticleIngredient(last.species(), last.amount(), last.minimumEnergyKeV(), keV, last.minimumFocus()));
        return this;
    }

    public ParticleKubeRecipe minFocus(double focus) {
        ParticleIngredient last = requireInput("minFocus");

        if (last == null) {
            return this;
        }

        replaceLastInput(new ParticleIngredient(last.species(), last.amount(), last.minimumEnergyKeV(), last.maximumEnergyKeV(), focus));
        return this;
    }

    private List<ParticleStack> outputList() {
        List<ParticleStack> list = getValue(outputs);
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }

    @Nullable
    private ParticleStack requireOutput(String method, List<ParticleStack> list) {
        if (list.isEmpty()) {
            report("call .particle(id, amount) before ." + method + "()");
            return null;
        }

        return list.getLast();
    }

    public ParticleKubeRecipe particle(String id, long amount) {
        List<ParticleStack> list = outputList();
        list.add(new ParticleStack(particleId(id), amount, 0L, 1.0));
        setValue(outputs, list);
        return this;
    }

    public ParticleKubeRecipe particle(String id) {
        return particle(id, 1L);
    }

    public ParticleKubeRecipe focus(double focus) {
        List<ParticleStack> list = outputList();
        ParticleStack last = requireOutput("focus", list);

        if (last == null) {
            return this;
        }

        list.set(list.size() - 1, new ParticleStack(last.particleId(), last.amount(), last.meanEnergyKeV(), focus));
        setValue(outputs, list);
        return this;
    }

    public ParticleKubeRecipe particleEnergy(long keV) {
        List<ParticleStack> list = outputList();
        ParticleStack last = requireOutput("particleEnergy", list);

        if (last == null) {
            return this;
        }

        list.set(list.size() - 1, new ParticleStack(last.particleId(), last.amount(), keV, last.focus()));
        setValue(outputs, list);
        return this;
    }

    @Override
    public void serialize() {
        boolean missing = singleInput != null ? getValue(singleInput) == null : inputs().isEmpty();

        if (missing && newRecipe) {
            String message = "nuclearcraft:" + typeName + " recipe " + getOrCreateId()
                + " has no input particle: add .species('nuclearcraft:<particle>', amount). NuclearCraft will reject it.";
            ConsoleJS.SERVER.error(message);
            KubeJSInfinityExtras.LOGGER.error(message);
        }

        super.serialize();
    }
}
