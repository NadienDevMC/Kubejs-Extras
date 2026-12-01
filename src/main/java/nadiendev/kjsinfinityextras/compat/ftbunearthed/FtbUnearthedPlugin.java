package nadiendev.kjsinfinityextras.compat.ftbunearthed;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;

public class FtbUnearthedPlugin implements KubeJSPlugin {
    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("FTBUnearthedExtras", FtbUnearthedBindings.class);
    }
}
