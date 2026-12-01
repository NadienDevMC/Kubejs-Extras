package nadiendev.kjsinfinityextras.compat.isotopelogistics;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;

public class IsotopeLogisticsPlugin implements KubeJSPlugin {
    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("IsotopeLogistics", IsotopeLogisticsBindings.class);
    }
}
