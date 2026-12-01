package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class NCRadiation {
    public static final String DEFAULT_ISOTOPE = "nr:pu_239";
    public static final double DEFAULT_ATOMS = 3.57E21;

    private static final List<Binding> BINDINGS = new ArrayList<>();

    private NCRadiation() {
    }

    public record Binding(String type, String target, Map<String, Double> isotopes) {
    }

    public static final class Values {
        private final Map<String, Double> isotopes = new LinkedHashMap<>();

        public void radioactive(boolean radioactive) {
            if (radioactive) {
                if (isotopes.isEmpty()) {
                    isotopes.put(DEFAULT_ISOTOPE, DEFAULT_ATOMS);
                }
            } else {
                isotopes.clear();
            }
        }

        public void radiation(String isotope, double atoms) {
            String id = isotope.indexOf(':') >= 0 ? isotope : "nr:" + isotope;
            isotopes.put(id.toLowerCase(Locale.ROOT), atoms);
        }

        public boolean isEmpty() {
            return isotopes.isEmpty();
        }

        public Map<String, Double> map() {
            return isotopes;
        }
    }

    public static void bind(String type, String target, Map<String, Double> isotopes) {
        if (!isotopes.isEmpty()) {
            BINDINGS.add(new Binding(type, target, new LinkedHashMap<>(isotopes)));
        }
    }

    public static void generateAll(KubeDataGenerator generator) {
        for (Binding binding : BINDINGS) {
            write(generator, binding.type(), binding.target(), binding.isotopes());
        }
    }

    public static void write(KubeDataGenerator generator, String type, String target, Map<String, Double> isotopes) {
        if (isotopes.isEmpty()) {
            return;
        }

        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.addProperty("target", target);
        JsonObject map = new JsonObject();

        for (Map.Entry<String, Double> entry : isotopes.entrySet()) {
            JsonObject atoms = new JsonObject();
            atoms.addProperty("atoms", entry.getValue());
            map.add(entry.getKey(), atoms);
        }

        json.add("isotopes", map);
        String file = type + "_" + target.replace("#", "tag_").replace(':', '_').replace('/', '_');
        generator.json(KubeJSInfinityExtras.id("nuclear_radiation/bindings/nuclearcraft/" + file.toLowerCase(Locale.ROOT)), json);
    }
}
