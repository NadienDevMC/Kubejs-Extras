package nadiendev.kjsinfinityextras.datagen.providers;

import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    private static final String RM = "gui.kjsinfinityextras.recipe_maker.";
    private static final String MSG = "message.kjsinfinityextras.extendedcrafting.recipe_maker.";

    private final boolean spanish;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, KubeJSInfinityExtras.MOD_ID, locale);
        this.spanish = locale.startsWith("es");
    }

    private void lang(String key, String english, String spanishText) {
        add(key, spanish ? spanishText : english);
    }

    @Override
    protected void addTranslations() {
        lang("jei.kjsinfinityextras.fusion_fuel", "Fusion Reactor Fuel", "Combustible del reactor de fusión");
        lang("jei.kjsinfinityextras.fusion_fuel.direct", "Piped into the reactor", "Se inyecta en el reactor");
        lang("jei.kjsinfinityextras.fusion_fuel.energy", "Energy: x%s (D-T fuel = x1)", "Energía: x%s (combustible D-T = x1)");

        lang("tooltip.kjsinfinityextras.fusion_fuel", "Fusion Reactor Fuel:", "Combustible del reactor de fusión:");
        lang("tooltip.kjsinfinityextras.fusion_fuel.energy", " - Energy: x%s (D-T fuel = x1)", " - Energía: x%s (combustible D-T = x1)");
        lang("tooltip.kjsinfinityextras.fusion_fuel.pair", " - Paired with: %s", " - Junto con: %s");
        lang("tooltip.kjsinfinityextras.fusion_fuel.second", "Fusion Reactor Fuel: second fuel of %s", "Combustible del reactor de fusión: segundo combustible de %s");
        lang("tooltip.kjsinfinityextras.fission_fuel", "Fission Reactor Fuel:", "Combustible del reactor de fisión:");
        lang("tooltip.kjsinfinityextras.fission_fuel.heat", " - Heat: %s J/mB", " - Calor: %s J/mB");
        lang("tooltip.kjsinfinityextras.fission_fuel.waste", " - Waste: %s mB of %s per mB", " - Residuo: %s mB de %s por mB");

        lang("kjsinfinityextras.jei.ae2.inscriber.mode", "Mode: %s", "Modo: %s");
        lang("kjsinfinityextras.jei.ae2.inscriber.inscribe", "Inscribe", "Inscribir");
        lang("kjsinfinityextras.jei.ae2.inscriber.inscribe.desc", "The top and bottom presses are kept", "Las prensas de arriba y abajo no se gastan");
        lang("kjsinfinityextras.jei.ae2.inscriber.press", "Press", "Prensar");
        lang("kjsinfinityextras.jei.ae2.inscriber.press.desc", "The top and bottom items are consumed", "Los objetos de arriba y abajo se gastan");
        lang("kjsinfinityextras.jei.ae2.inscriber.not_consumed", "Not consumed", "No se gasta");
        lang("kjsinfinityextras.jei.ae2.matter_cannon_ammo", "Matter Cannon Ammo", "Munición del cañón de materia");
        lang("kjsinfinityextras.jei.ae2.matter_cannon_ammo.weight", "Weight: %s", "Peso: %s");

        lang(RM + "title", "KubeJS Recipe Maker", "Creador de recetas KubeJS");
        lang(RM + "mode.basic", "Basic 3x3", "Básica 3x3");
        lang(RM + "mode.basic.tooltip", "Basic Table (3x3)", "Mesa básica (3x3)");
        lang(RM + "mode.advanced", "Advanced 5x5", "Avanzada 5x5");
        lang(RM + "mode.advanced.tooltip", "Advanced Table (5x5)", "Mesa avanzada (5x5)");
        lang(RM + "mode.elite", "Elite 7x7", "Élite 7x7");
        lang(RM + "mode.elite.tooltip", "Elite Table (7x7)", "Mesa élite (7x7)");
        lang(RM + "mode.ultimate", "Ultimate 9x9", "Definitiva 9x9");
        lang(RM + "mode.ultimate.tooltip", "Ultimate Table (9x9)", "Mesa definitiva (9x9)");
        lang(RM + "mode.ender", "Ender Crafter", "Ender Crafter");
        lang(RM + "mode.ender.tooltip", "Ender Crafter (3x3)", "Ender Crafter (3x3)");
        lang(RM + "mode.flux", "Flux Crafter", "Flux Crafter");
        lang(RM + "mode.flux.tooltip", "Flux Crafter (3x3)", "Flux Crafter (3x3)");
        lang(RM + "mode.combination", "Combination", "Combinación");
        lang(RM + "mode.combination.tooltip", "Combination: pedestal items", "Combinación: objetos de los pedestales");
        lang(RM + "mode.compressor", "Compressor", "Compresor");
        lang(RM + "mode.compressor.tooltip", "Quantum Compressor", "Compresor cuántico");
        lang(RM + "help.compressor",
            "Put the item to compress in Input and, optionally, a catalyst in Catalyst (default: Ultimate Catalyst). Input count: how many items the compressor needs (empty = stack size).",
            "Pon el objeto a comprimir en Entrada y, si quieres, un catalizador en Catalizador (por defecto: Catalizador definitivo). Cantidad: cuántos objetos necesita el compresor (vacío = tamaño de la pila).");
        lang(RM + "shaped", "Shaped", "Con forma");
        lang(RM + "shapeless", "Shapeless", "Sin forma");
        lang(RM + "shape.tooltip", "Switch between a shaped and a shapeless recipe", "Cambia entre receta con forma y sin forma");
        lang(RM + "tier.exact", "Exact tier", "Tier exacto");
        lang(RM + "tier.any", "Any table", "Cualquier mesa");
        lang(RM + "tier.tooltip",
            "Exact tier: only this table can craft it (.tier(%s)). Any table: every table big enough can craft it.",
            "Tier exacto: solo esta mesa puede fabricarla (.tier(%s)). Cualquier mesa: toda mesa lo bastante grande puede fabricarla.");
        lang(RM + "save", "Save", "Guardar");
        lang(RM + "save.tooltip", "Write the recipe to kubejs/server_scripts/generated_<output namespace>.js",
            "Escribe la receta en kubejs/server_scripts/generated_<namespace del resultado>.js");
        lang(RM + "output", "Output", "Resultado");
        lang(RM + "core", "Core", "Núcleo");
        lang(RM + "input", "Input", "Entrada");
        lang(RM + "catalyst", "Catalyst", "Catalizador");
        lang(RM + "field.default", "default", "por defecto");
        lang(RM + "field.craftingTime", "Time", "Tiempo");
        lang(RM + "field.craftingTime.tooltip", "Crafting time in ticks: .craftingTime(value). Empty = Extended Crafting default",
            "Tiempo de fabricación en ticks: .craftingTime(valor). Vacío = valor de Extended Crafting");
        lang(RM + "field.powerRequired", "Power", "Energía");
        lang(RM + "field.powerRequired.tooltip", "Total FE needed: .powerRequired(value). Empty = 100000",
            "FE total necesario: .powerRequired(valor). Vacío = 100000");
        lang(RM + "field.powerCost", "Power", "Energía");
        lang(RM + "field.powerCost.tooltip", "Total FE needed: .powerCost(value). Empty = Extended Crafting default",
            "FE total necesario: .powerCost(valor). Vacío = valor de Extended Crafting");
        lang(RM + "field.powerRate", "Rate", "Ritmo");
        lang(RM + "field.powerRate.tooltip", "FE per tick: .powerRate(value). Empty = Extended Crafting default",
            "FE por tick: .powerRate(valor). Vacío = valor de Extended Crafting");
        lang(RM + "field.inputCount", "Count", "Cantidad");
        lang(RM + "field.inputCount.tooltip", "How many input items the compressor needs ('Nx item'). Empty = stack size in the Input slot",
            "Cuántos objetos de entrada necesita el compresor ('Nx objeto'). Vacío = tamaño de la pila en Entrada");
        lang(RM + "status.written", "Saved to kubejs/server_scripts/%s. Run /reload to load it.", "Guardada en kubejs/server_scripts/%s. Usa /reload para cargarla.");
        lang(RM + "status.duplicate", "That recipe is already in %s.", "Esa receta ya está en %s.");
        lang(RM + "status.no_permission", "Only operators can write KubeJS scripts.", "Solo los operadores pueden escribir scripts de KubeJS.");
        lang(RM + "status.no_output", "Put the recipe output in the Output slot.", "Pon el resultado de la receta en la casilla Resultado.");
        lang(RM + "status.invalid", "The recipe is incomplete: add ingredients (and the Core / Input item).",
            "La receta está incompleta: añade ingredientes (y el objeto de Núcleo / Entrada).");
        lang(RM + "status.error", "Could not write the script file (see the log).", "No se pudo escribir el script (mira el log).");

        lang(RM + "category.extendedcrafting", "Extended Crafting", "Extended Crafting");
        lang(RM + "category.vanilla", "Vanilla", "Vanilla");
        lang(RM + "machine.vanilla.shaped", "Shaped Crafting", "Mesa (con forma)");
        lang(RM + "machine.vanilla.shapeless", "Shapeless Crafting", "Mesa (sin forma)");
        lang(RM + "machine.vanilla.smelting", "Furnace", "Horno");
        lang(RM + "machine.vanilla.blasting", "Blast Furnace", "Alto horno");
        lang(RM + "machine.vanilla.smoking", "Smoker", "Ahumador");
        lang(RM + "machine.vanilla.campfire_cooking", "Campfire", "Fogata");
        lang(RM + "machine.vanilla.stonecutting", "Stonecutter", "Cortapiedras");
        lang(RM + "machine.vanilla.smithing", "Smithing Table", "Mesa de herrería");
        lang(RM + "machine.ae2.inscriber", "Inscriber", "Inscriptor");
        lang(RM + "machine.ae2.charger", "Charger", "Cargador");
        lang(RM + "machine.ae2.transform", "In-world Transform", "Transformación en el mundo");
        lang(RM + "machine.ae2.entropy", "Entropy Manipulator", "Manipulador de entropía");
        lang(RM + "machine.nuclearcraft.alloy_smelter", "Alloy Furnace", "Horno de aleaciones");
        lang(RM + "machine.nuclearcraft.analyzer", "Analyzer", "Analizador");
        lang(RM + "machine.nuclearcraft.assembler", "Assembler", "Ensamblador");
        lang(RM + "machine.nuclearcraft.centrifuge", "Centrifuge", "Centrifugadora");
        lang(RM + "machine.nuclearcraft.chemical_reactor", "Chemical Reactor", "Reactor químico");
        lang(RM + "machine.nuclearcraft.crystallizer", "Crystallizer", "Cristalizador");
        lang(RM + "machine.nuclearcraft.decay_hastener", "Decay Hastener", "Acelerador de desintegración");
        lang(RM + "machine.nuclearcraft.electrolyzer", "Electrolyzer", "Electrolizador");
        lang(RM + "machine.nuclearcraft.extractor", "Extractor", "Extractor");
        lang(RM + "machine.nuclearcraft.fluid_enricher", "Fluid Enricher", "Enriquecedor de fluidos");
        lang(RM + "machine.nuclearcraft.fluid_infuser", "Fluid Infuser", "Infusor de fluidos");
        lang(RM + "machine.nuclearcraft.fuel_reprocessor", "Fuel Reprocessor", "Reprocesador de combustible");
        lang(RM + "machine.nuclearcraft.gas_scrubber", "Gas Scrubber", "Depurador de gases");
        lang(RM + "machine.nuclearcraft.ingot_former", "Ingot Former", "Formador de lingotes");
        lang(RM + "machine.nuclearcraft.irradiator", "Irradiator", "Irradiador");
        lang(RM + "machine.nuclearcraft.isotope_separator", "Isotope Separator", "Separador de isótopos");
        lang(RM + "machine.nuclearcraft.leacher", "Leacher", "Lixiviador");
        lang(RM + "machine.nuclearcraft.manufactory", "Manufactory", "Manufactura");
        lang(RM + "machine.nuclearcraft.melter", "Melter", "Fundidor");
        lang(RM + "machine.nuclearcraft.msr_controller", "MSR Controller", "Controlador MSR");
        lang(RM + "machine.nuclearcraft.pressurizer", "Pressurizer", "Presurizador");
        lang(RM + "machine.nuclearcraft.pump", "Pump", "Bomba");
        lang(RM + "machine.nuclearcraft.rock_crusher", "Rock Crusher", "Trituradora de rocas");
        lang(RM + "machine.nuclearcraft.steam_turbine", "Steam Turbine", "Turbina de vapor");
        lang(RM + "machine.nuclearcraft.subatomic_liquifier", "Subatomic Liquifier", "Licuador subatómico");
        lang(RM + "machine.nuclearcraft.supercooler", "Supercooler", "Superenfriador");
        lang(RM + "machine.nuclearcraft.fission_reactor", "Fission Reactor", "Reactor de fisión");
        lang(RM + "machine.nuclearcraft.nuclear_blast", "Nuclear Blast", "Explosión nuclear");
        lang(RM + "machine.nuclearcraft.kugelblitz_chamber", "Kugelblitz Chamber", "Cámara Kugelblitz");
        lang(RM + "machine.mekmm.planting", "Planting Station", "Estación de plantación");
        lang(RM + "machine.mekmm.recycler", "Recycler", "Reciclador");
        lang(RM + "machine.mekmm.stamper", "CNC Stamper", "Estampadora CNC");
        lang(RM + "machine.mekmm.lathe", "CNC Lathe", "Torno CNC");
        lang(RM + "machine.mekmm.rolling_mill", "CNC Rolling Mill", "Laminadora CNC");
        lang(RM + "machine.mekmm.pressing", "Presser", "Prensa");
        lang(RM + "machine.mekanismelements.adsorption", "Adsorption Separator", "Separador por adsorción");
        lang(RM + "machine.mekanismelements.chemical_demolition", "Chemical Demolition", "Demolición química");
        lang(RM + "machine.mekanismelements.infinity_ore_reprocessing", "Infinity Ore Reprocessing", "Reprocesado infinito de menas");
        lang(RM + "machine.mekanismelements.radiation_irradiating", "Radiation Irradiator", "Irradiador de radiación");
        lang(RM + "machine.hephaestus.melting", "Melting", "Fundición");
        lang(RM + "machine.hephaestus.casting_table", "Casting Table", "Mesa de colado");
        lang(RM + "machine.hephaestus.casting_basin", "Casting Basin", "Cuenca de colado");
        lang(RM + "machine.hephaestus.alloying", "Alloying (smeltery)", "Aleación (fundición)");
        lang(RM + "machine.twilightforest.uncrafting", "Uncrafting Table", "Mesa de descrafteo");
        lang(RM + "machine.twilightforest.drying", "Drying Rack", "Tendedero");
        lang(RM + "machine.ad_astra.compressing", "Compressor", "Compresor");
        lang(RM + "machine.ad_astra.alloying", "Etrionic Blast Furnace", "Alto horno etriónico");
        lang(RM + "machine.ad_astra.cryo_freezing", "Cryo Freezer", "Congelador criogénico");
        lang(RM + "machine.ad_astra.nasa_workbench", "NASA Workbench", "Mesa de trabajo NASA");
        lang(RM + "machine.excessive_utilities.crusher", "Crusher", "Trituradora");
        lang(RM + "machine.excessive_utilities.enchanter", "Enchanter", "Encantador");
        lang(RM + "machine.excessive_utilities.resonator", "Resonator", "Resonador");
        lang(RM + "machine.irregular_implements.imbuing", "Imbuing Station", "Estación de imbuición");
        lang(RM + "machine.createaddition.rolling", "Rolling Mill", "Laminadora");
        lang(RM + "machine.createaddition.charging", "Charging (Tesla Coil)", "Carga (bobina Tesla)");
        lang(RM + "machine.farmingforblockheads.market", "Market", "Mercado");
        lang(RM + "machine.enchanted.byproduct", "Witch Oven By-product", "Subproducto del horno de bruja");
        lang(RM + "machine.enchanted.distilling", "Distillery", "Destilería");
        lang(RM + "machine.enchanted.kettle", "Kettle", "Caldero");
        lang(RM + "machine.enchanted.witch_cauldron", "Witch's Cauldron", "Caldero de bruja");
        lang(RM + "machine.enchanted.spinning", "Spinning Wheel", "Rueca");
        lang(RM + "machine.agritechtwo.crop", "Crop (Planter)", "Cultivo (plantadora)");
        lang(RM + "machine.agritechtwo.tree", "Tree (Planter)", "Árbol (plantadora)");
        lang(RM + "machine.agritechevolved.crop", "Crop (Planter)", "Cultivo (plantadora)");
        lang(RM + "machine.agritechevolved.tree", "Tree (Planter)", "Árbol (plantadora)");
        lang(RM + "machine.agritechevolved.durability_shapeless", "Tool Crafting (durability)", "Fabricación con herramienta (durabilidad)");
        lang(RM + "machine.botanypots.crop", "Crop", "Cultivo");
        lang(RM + "machine.botanypots.soil", "Soil", "Suelo");
        lang(RM + "machine.justdirethings.goospread", "Goo Spread", "Expansión de goo");
        lang(RM + "machine.justdirethings.ability", "Ability Upgrade", "Mejora de habilidad");
        lang(RM + "machine.justdirethings.paxel", "Paxel", "Paxel");
        lang(RM + "machine.justdynathings.reforger", "Reforger", "Reforjador");
        lang(RM + "machine.justdynathings.paradox_mixer", "Paradox Mixer", "Mezclador de paradojas");
        lang(RM + "machine.xycraft_machines.extractor", "Extractor", "Extractor");
        lang(RM + "machine.xycraft_machines.isolator", "Isolator", "Aislador");
        lang(RM + "machine.ftbstuff.dripper", "Dripper", "Goteador");
        lang(RM + "machine.ftbstuff.hammer", "Hammer", "Martillo");
        lang(RM + "machine.ftbstuff.crook", "Crook", "Cayado");
        lang(RM + "machine.ftbstuff.sluice", "Sluice", "Tamiz de agua");
        lang(RM + "machine.ftbstuff.supercooler", "Super Cooler", "Superenfriador");
        lang(RM + "machine.ftbstuff.fusing_machine", "Fusing Machine", "Máquina de fusión");
        lang(RM + "machine.ftbstuff.jar", "Jar", "Tarro");
        lang(RM + "machine.ftbstuff.wooden_basin", "Wooden Basin", "Cuenco de madera");
        lang(RM + "machine.ftbstuff.temperature_source", "Temperature Source", "Fuente de temperatura");
        lang(RM + "machine.twilightforest.portal_activator", "Portal Activator", "Activador del portal");
        lang(RM + "machine.masterfulbotany.infuser", "Mana Infuser", "Infusor de maná");
        lang(RM + "machine.apotheosis.salvaging", "Salvaging Table", "Mesa de desguace");
        lang(RM + "machine.apotheosis.sized_upgrade_recipe", "Smithing Upgrade (count)", "Mejora de herrería (cantidad)");
        lang(RM + "slot.top", "Top", "Arriba");
        lang(RM + "slot.middle", "Middle", "Centro");
        lang(RM + "slot.bottom", "Bottom", "Abajo");
        lang(RM + "slot.template", "Template", "Plantilla");
        lang(RM + "slot.base", "Base", "Base");
        lang(RM + "slot.addition", "Addition", "Añadido");
        lang(RM + "slot.input", "Input", "Entrada");
        lang(RM + "slot.input_a", "Input A", "Entrada A");
        lang(RM + "slot.input_b", "Input B", "Entrada B");
        lang(RM + "slot.seed", "Seed", "Semilla");
        lang(RM + "slot.sapling", "Sapling", "Brote");
        lang(RM + "slot.soil", "Soil", "Suelo");
        lang(RM + "slot.mold", "Mold", "Molde");
        lang(RM + "slot.primary", "Primary", "Primario");
        lang(RM + "slot.secondary", "Secondary", "Secundario");
        lang(RM + "slot.tertiary", "Tertiary", "Terciario");
        lang(RM + "slot.cast", "Cast", "Molde");
        lang(RM + "slot.uncrafted", "Uncrafted item", "Objeto a descraftear");
        lang(RM + "slot.nose", "Nose cone", "Cono");
        lang(RM + "slot.engine", "Engine", "Motor");
        lang(RM + "slot.left", "Left", "Izquierda");
        lang(RM + "slot.right", "Right", "Derecha");
        lang(RM + "slot.center", "Center", "Centro");
        lang(RM + "slot.payment", "Payment", "Pago");
        lang(RM + "slot.tool", "Tool", "Herramienta");
        lang(RM + "slot.catalyst", "Catalyst", "Catalizador");
        lang(RM + "slot.target", "Target block", "Bloque objetivo");
        lang(RM + "slot.adjacent", "Adjacent", "Adyacente");
        lang(RM + "field.empty", "Empty = schema default (not written)", "Vacío = valor por defecto (no se escribe)");
        lang(RM + "field.hint.amount", "id amount", "id cantidad");
        lang(RM + "field.xp", "XP", "Experiencia");
        lang(RM + "field.cookingTime", "Time", "Tiempo");
        lang(RM + "field.time", "Time", "Tiempo");
        lang(RM + "field.ticks", "Ticks", "Ticks");
        lang(RM + "field.duration", "Duration", "Duración");
        lang(RM + "field.energy", "Energy", "Energía");
        lang(RM + "field.power", "Power", "Energía");
        lang(RM + "field.heat", "Heat", "Calor");
        lang(RM + "field.chance", "Chance", "Probabilidad");
        lang(RM + "field.timeModifier", "Time mult.", "Mult. tiempo");
        lang(RM + "field.powerModifier", "Power mult.", "Mult. energía");
        lang(RM + "field.temperature", "Temperature", "Temperatura");
        lang(RM + "field.coolingTime", "Cooling time", "Enfriado");
        lang(RM + "field.cost", "XP cost", "Coste XP");
        lang(RM + "field.dryingTime", "Drying time", "Secado");
        lang(RM + "field.entropy", "Entropy", "Entropía");
        lang(RM + "field.xynergy", "Xynergy", "Xynergy");
        lang(RM + "field.directions", "Sides (orientations)", "Lados (orientaciones)");
        lang(RM + "field.fePerTick", "FE/tick", "FE/tick");
        lang(RM + "field.enchantingPower", "Ench. power", "Poder encant.");
        lang(RM + "field.gpCost", "GP cost", "Coste GP");
        lang(RM + "field.maxChargeRate", "Max FE/t", "FE/t máx.");
        lang(RM + "field.growTime", "Grow time", "Crecimiento");
        lang(RM + "field.growthModifier", "Growth", "Crecimiento");
        lang(RM + "field.yieldModifier", "Yield", "Rendimiento");
        lang(RM + "field.tier", "Tier", "Tier");
        lang(RM + "field.durability", "Durability", "Durabilidad");
        lang(RM + "field.mana", "Mana", "Maná");
        lang(RM + "field.fluid", "Fluid (id or #tag)", "Fluido (id o #tag)");
        lang(RM + "field.fluid.tooltip", "Fluid the items are dropped into: .fluid('#minecraft:lava'). Empty = water",
            "Fluido en el que se tiran los objetos: .fluid('#minecraft:lava'). Vacío = agua");
        lang(RM + "field.fluidsIn", "Fluid inputs", "Fluidos de entrada");
        lang(RM + "field.fluidsIn.tooltip", "Fluids as \"id amount\", separated by commas: minecraft:water 1000, minecraft:lava 250",
            "Fluidos como \"id cantidad\", separados por comas: minecraft:water 1000, minecraft:lava 250");
        lang(RM + "field.fluidsOut", "Fluid outputs", "Fluidos de salida");
        lang(RM + "field.fluidsOut.tooltip", "Fluids as \"id amount\", separated by commas: minecraft:water 1000, minecraft:lava 250",
            "Fluidos como \"id cantidad\", separados por comas: minecraft:water 1000, minecraft:lava 250");
        lang(RM + "field.fluidIn", "Fluid input", "Fluido de entrada");
        lang(RM + "field.fluidIn.tooltip", "One fluid as \"id amount\" (mB), e.g. minecraft:water 1000",
            "Un fluido como \"id cantidad\" (mB), por ejemplo minecraft:water 1000");
        lang(RM + "field.fluidOut", "Fluid output", "Fluido de salida");
        lang(RM + "field.fluidOut.tooltip", "One fluid as \"id amount\" (mB), e.g. minecraft:lava 250",
            "Un fluido como \"id cantidad\" (mB), por ejemplo minecraft:lava 250");
        lang(RM + "field.fuel", "Fuel", "Combustible");
        lang(RM + "field.fuel.tooltip", "Fuel fluid as \"id amount\": .fuel(Fluid.of(...)). Empty = lava 50 mB",
            "Fluido combustible como \"id cantidad\": .fuel(Fluid.of(...)). Vacío = lava 50 mB");
        lang(RM + "field.chemicalIn", "Chemical input", "Químico de entrada");
        lang(RM + "field.chemicalIn.tooltip", "One chemical as \"id amount\" (mB), written as '100x mekanism:hydrogen'; #tags work",
            "Un químico como \"id cantidad\" (mB), se escribe '100x mekanism:hydrogen'; los #tags sirven");
        lang(RM + "field.chemicalOut", "Chemical output", "Químico de salida");
        lang(RM + "field.chemicalOut.tooltip", "One chemical as \"id amount\" (mB), written as '500x mekanism:oxygen'",
            "Un químico como \"id cantidad\" (mB), se escribe '500x mekanism:oxygen'");
        lang(RM + "field.secondaryChance", "2nd chance", "Prob. 2ª");
        lang(RM + "field.secondaryChance.tooltip", "Chance (0-1) of the second output slot: .secondaryChance(value). Empty = 1",
            "Probabilidad (0-1) de la segunda casilla de resultado: .secondaryChance(valor). Vacío = 1");
        lang(RM + "field.count", "Count", "Cantidad");
        lang(RM + "field.count.tooltip", "Items needed: .inputCount(value). Empty = stack size of the uncrafted item",
            "Objetos necesarios: .inputCount(valor). Vacío = tamaño de la pila del objeto a descraftear");
        lang(RM + "field.category", "Category", "Categoría");
        lang(RM + "field.category.tooltip", "Market category id: .category('farmingforblockheads:seeds'). Empty = other",
            "Id de la categoría del mercado: .category('farmingforblockheads:seeds'). Vacío = otros");
        lang(RM + "field.preset", "Preset", "Preset");
        lang(RM + "field.preset.tooltip", "Market preset id: .preset('...'). Empty = kjsinfinityextras:default",
            "Id del preset del mercado: .preset('...'). Vacío = kjsinfinityextras:default");
        lang(RM + "field.display", "Display block", "Bloque mostrado");
        lang(RM + "field.display.tooltip", "Block (state) shown in the pot: .blockState('minecraft:wheat'). Empty = the block of the item",
            "Bloque (estado) que se ve en la maceta: .blockState('minecraft:wheat'). Vacío = el bloque del objeto");
        lang(RM + "field.chance1", "Chance 1", "Prob. 1");
        lang(RM + "field.chance2", "Chance 2", "Prob. 2");
        lang(RM + "field.chance3", "Chance 3", "Prob. 3");
        lang(RM + "field.chance4", "Chance 4", "Prob. 4");
        lang(RM + "field.outputChance.tooltip", "Chance (0-1) of the output slot with the same number: { item, chance }. Empty = 1",
            "Probabilidad (0-1) de la casilla de resultado con el mismo número: { item, chance }. Vacío = 1");
        lang(RM + "field.max", "Max drops", "Máx. drops");
        lang(RM + "field.maxResults", "Max results", "Máx. resultados");
        lang(RM + "field.meshes", "Meshes", "Mallas");
        lang(RM + "field.meshes.tooltip", "Meshes that work, separated by commas: cloth, iron, gold, diamond, blazing",
            "Mallas que sirven, separadas por comas: cloth, iron, gold, diamond, blazing");
        lang(RM + "field.ftbEnergy.tooltip", "Required: energy as { fePerTick, ticksToProcess }",
            "Obligatorio: energía como { fePerTick, ticksToProcess }");
        lang(RM + "field.stage", "Stage", "Etapa");
        lang(RM + "field.efficiency", "Efficiency", "Eficiencia");
        lang(RM + "field.consumeChance", "Use-up chance", "Prob. de gastar");
        lang(RM + "field.blockState", "Block state", "Estado de bloque");
        lang(RM + "field.blockState.tooltip", "Block id, block state ('minecraft:campfire[lit=true]') or #tag. Empty = the block in the Input slot",
            "Id de bloque, estado de bloque ('minecraft:campfire[lit=true]') o #tag. Vacío = el bloque de la casilla Entrada");
        lang(RM + "choice.mode", "Mode: %s", "Modo: %s");
        lang(RM + "choice.circumstance", "In: %s", "En: %s");
        lang(RM + "choice.damageable", "Damageable: %s", "Dañable: %s");
        lang(RM + "choice.castConsumed", "Cast used up: %s", "Gasta molde: %s");
        lang(RM + "choice.perTickUsage", "Per tick: %s", "Por tick: %s");
        lang(RM + "choice.requiresBottle", "Bottle: %s", "Botella: %s");
        lang(RM + "choice.consumeFluidOnFail", "Use fluid on fail: %s", "Gasta al fallar: %s");
        lang(RM + "choice.replaceDrops", "Replace drops: %s", "Reemplaza drops: %s");
        lang(RM + "choice.temperature", "Temp: %s", "Temp.: %s");
        lang(RM + "choice.canRepeat", "Repeat: %s", "Repetir: %s");
        lang(RM + "choice.dropItems", "Drop items: %s", "Soltar objetos: %s");
        lang(RM + "choice.hideFromJei", "Hide in JEI: %s", "Ocultar en JEI: %s");
        lang(RM + "choice.keepDefault", "Keep default: %s", "Mantener original: %s");
        lang(RM + "option.normal", "normal", "normal");
        lang(RM + "option.hot", "hot", "caliente");
        lang(RM + "option.superheated", "superheated", "sobrecalentado");
        lang(RM + "option.chilled", "chilled", "helado");
        lang(RM + "option.default", "default", "por defecto");
        lang(RM + "option.press", "press", "prensar");
        lang(RM + "option.inscribe", "inscribe", "inscribir");
        lang(RM + "option.water", "water", "agua");
        lang(RM + "option.explosion", "explosion", "explosión");
        lang(RM + "option.heat", "heat", "calentar");
        lang(RM + "option.cool", "cool", "enfriar");
        lang(RM + "option.yes", "yes", "sí");
        lang(RM + "option.no", "no", "no");

        lang(MSG + "no_permission", "Only operators can write KubeJS scripts with the recipe maker.",
            "Solo los operadores pueden escribir scripts de KubeJS con el creador de recetas.");
        lang(MSG + "no_output", "Hold the recipe output in your other hand (the off hand) and use the KubeJS Recipe Maker again.",
            "Ten el resultado de la receta en la otra mano (la secundaria) y vuelve a usar el creador de recetas KubeJS.");
        lang(MSG + "no_output_gui", "Put the recipe output in the Output slot.", "Pon el resultado de la receta en la casilla Resultado.");
        lang(MSG + "error", "Could not write the KubeJS recipe: %s", "No se pudo escribir la receta de KubeJS: %s");
        lang(MSG + "duplicate", "That recipe is already in %s", "Esa receta ya está en %s");
        lang(MSG + "written", "KubeJS recipe %s added to %s. Run /reload to load it.", "Receta de KubeJS %s añadida a %s. Usa /reload para cargarla.");
        lang(MSG + "empty_grid", "The crafting grid is empty.", "La cuadrícula está vacía.");
        lang(MSG + "empty_core", "Put the center item on the Crafting Core first.", "Pon primero el objeto central en el Crafting Core.");
        lang(MSG + "empty_pedestals", "Put the ingredients on the pedestals around the Crafting Core first.",
            "Pon primero los ingredientes en los pedestales alrededor del Crafting Core.");
        lang(MSG + "empty_input", "Put the item to compress in the Input slot.", "Pon el objeto a comprimir en la casilla Entrada.");
        lang(MSG + "copy_path", "Click to copy the path", "Haz clic para copiar la ruta");
        lang(MSG + "missing_input", "Put an item in the %s slot.", "Pon un objeto en la casilla %s.");
        lang(MSG + "xynergy", "Write the Xynergy amount.", "Escribe la cantidad de Xynergy.");
        lang(MSG + "bad_direction", "Unknown side '%s' (down, up, north, south, west, east).", "Lado desconocido '%s' (down, up, north, south, west, east).");
        lang(MSG + "missing_output", "Put an item in output slot %s.", "Pon un objeto en la casilla de resultado %s.");
        lang(MSG + "no_inputs", "Add at least one ingredient.", "Añade al menos un ingrediente.");
        lang(MSG + "no_outputs", "Add at least one output.", "Añade al menos un resultado.");
        lang(MSG + "missing_field", "Fill in the %s field.", "Rellena el campo %s.");
        lang(MSG + "bad_number", "%s is not a valid number: %s", "%s no es un número válido: %s");
        lang(MSG + "bad_fluid", "%s: write \"id amount\" (e.g. minecraft:water 1000), not \"%s\".",
            "%s: escribe \"id cantidad\" (por ejemplo minecraft:water 1000), no \"%s\".");
        lang(MSG + "one_fluid", "%s takes a single fluid.", "%s admite un solo fluido.");
        lang(MSG + "fluid_tag", "%s: tags are not supported here, use an id (%s).", "%s: aquí no se admiten tags, usa un id (%s).");
        lang(MSG + "bad_id", "%s: \"%s\" is not a valid id.", "%s: \"%s\" no es un id válido.");
        lang(MSG + "not_block", "%s must be a block.", "%s tiene que ser un bloque.");
        lang(MSG + "bad_mesh", "%s: unknown mesh \"%s\" (cloth, iron, gold, diamond, blazing).",
            "%s: malla desconocida \"%s\" (cloth, iron, gold, diamond, blazing).");
        lang(MSG + "explosion_or_fluid", "Choose either an explosion or a fluid, not both.", "Elige explosión o fluido, no los dos.");
    }
}
