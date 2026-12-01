// KubeJS Infinity Extras - Enchanted: Witchcraft
// Requires: enchanted 4.2.x

// ============================================================================
// kubejs/startup_scripts/enchanted.js
// ============================================================================

// Chalks: chalk item + glyph block. The glyphs reuse Enchanted's glyph textures, tinted.
// Use the chalk's id in a rite's shapes to require circles drawn with it.
EnchantedEvents.registry('chalks', event => {
  event.create('kubejs:frost_chalk')       // block + item id
    .lang('chalk.kubejs.frost')            // own translation key (kubejs/assets/kubejs/lang/<locale>.json); or .displayName('Frost Chalk')
    .chalkColor(0x7FD4FF)                  // glyph colour (ritual F0F0F0, nether 801818, otherwhere 4F2F78)
    .particle('minecraft:snowflake')       // optional particle the glyphs emit
    .itemTexture('kubejs:item/frost_chalk')// default: enchanted:item/ritual_chalk
    .uses(40)                              // chalk durability (default 40)
})

// Same thing through the normal block registry:
StartupEvents.registry('block', event => {
  // no name given: the en_us name "Blood Chalk" is generated from the id
  event.create('kubejs:blood_chalk', 'enchanted:chalk').chalkColor('AA0000').particle('minecraft:crimson_spore')
})

// Poppets ("voodoo dolls"): bind with a taglock, keep in inventory or on a poppet shelf
EnchantedEvents.registry('poppets', event => {
  // Player poppet: used up instead of dying from the listed damage
  event.create('kubejs:lightning_poppet')
    .lang('poppet.kubejs.lightning')       // own translation key; the poppets below get their en_us name from the id
    .protects('minecraft:lightning_bolt')  // damage type id
    .protects('#minecraft:is_explosion')   // damage type tag
    .effect('minecraft:fire_resistance', 600)  // extra effect when it triggers (plus Enchanted's default)
    .uses(2)                               // durability (default 1)
    .colours(0xFFFF55, 0x5555FF)           // poppet shelf colours
    .texture('kubejs:item/lightning_poppet') // default: enchanted:item/poppet

  // Enchanted presets: earth, fire, hunger, magic, void, water
  event.create('kubejs:elemental_poppet').protects('fire').protects('water').protects('earth')

  // Item poppet: repairs a tool/armour piece about to break ('tool', 'armour', 'any'), restoring 50% durability
  event.create('kubejs:mending_poppet').protectsItems('any', 0.5).uses(3)
})

// Brews ("potions"): drinkable, applies the effects
EnchantedEvents.registry('brews', event => {
  event.create('kubejs:brew_of_haste')
    .lang('brew.kubejs.haste')             // own translation key; or .displayName('Brew of Haste')
    .effect('minecraft:haste', 2400, 1)    // effect, duration (ticks), amplifier
    .effect('minecraft:speed', 2400)
    .texture('kubejs:item/brew_of_haste')  // default: enchanted:item/brew_of_love
})

// Rites (circle magic). Written into the KubeJS data pack (registry enchanted:circle_magic/rite).
EnchantedEvents.registry('rites', event => {
  event.create('kubejs:rite_of_diamonds')
    .name('Rite of Diamonds')                       // en_us name (lang key rite.kubejs.rite_of_diamonds); no name = title-cased id
    .items(['minecraft:coal_block', '2x minecraft:redstone', 'enchanted:attuned_stone_charged'])
    .smallCircle('enchanted:ritual_chalk')          // or .shape('enchanted:small_circle', chalk)
    .mediumCircle('kubejs:frost_chalk')             // custom chalk from above
    .power(3000)                                    // altar power to start
    .createItem(['minecraft:diamond', '2x minecraft:emerald'])

  event.create('kubejs:rite_of_the_grove')
    .lang('rite.kubejs.grove')                      // own translation key, copied to rite.kubejs.rite_of_the_grove for every locale
    .items(['enchanted:rowan_sapling', 'minecraft:bone_meal'])
    .largeCircle('enchanted:ritual_chalk')
    .entities('minecraft:sheep')                    // entities that must be in the circle
    .weather('raining')                             // none | clear | raining | thundering
    .time(0, 12000)                                 // day time window
    .dimensions('minecraft:overworld')
    .tickPower(10)                                  // power drained per tick
    .factory('enchanted:forest')                     // any factory type, options chained below
    .factoryOption('radius', 25)
    .factoryOption('spacing', 7)

  event.create('kubejs:rite_of_command')
    .items(['minecraft:command_block'])
    .smallCircle('enchanted:otherwhere_chalk')
    .commandStep('say The rite is complete')      // one step of commands per call; .command('...') for a single one
    .commandDelay(20)                              // ticks between steps
})

// ============================================================================
// kubejs/server_scripts/enchanted.js
// Note: Enchanted machine inputs are item stacks with counts ('3x item'), not tags.
// ============================================================================
ServerEvents.recipes(event => {
  // Witch oven by-products: result, ingredient (smelted item)
  event.recipes.enchanted.byproduct('enchanted:breath_of_the_goddess', 'minecraft:cherry_sapling')

  // Distillery: results (max 4), ingredients (max 3), .duration() (default 300), .power() (default 750)
  event.recipes.enchanted.distilling(['enchanted:tear_of_the_goddess', 'minecraft:slime_ball'], ['3x enchanted:clay_jar', 'minecraft:lapis_lazuli'])
    .duration(400).power(1000)

  // Kettle: result, ingredients, power; witch_cauldron is the same recipe type (enchanted:kettle)
  event.recipes.enchanted.kettle('3x kubejs:brew_of_haste', ['minecraft:sugar', 'minecraft:redstone', 'enchanted:whiff_of_magic'], 1000)
    .requiresBottle(true)       // needs glass bottles to take the result out
    .cookColour(0xB046A5)       // colour while cooking (default 2D155E)
    .finalColour(0xF78FEB)      // colour when done (default 4A1AAD)
  event.recipes.enchanted.witch_cauldron('kubejs:frost_chalk', ['enchanted:ritual_chalk', 'minecraft:snowball', 'minecraft:ice'], 2000)

  // Spinning wheel (serializer enchanted:wheel; 'spinning' is an alias): result, exactly 3 ingredients, power
  event.recipes.enchanted.spinning('kubejs:lightning_poppet', ['enchanted:poppet', 'minecraft:lightning_rod', 'enchanted:hint_of_rebirth'], 500)
    .duration(400)
  event.recipes.enchanted.wheel('kubejs:mending_poppet', ['enchanted:sturdy_poppet', 'minecraft:experience_bottle', 'minecraft:anvil'])

  // Recipes for the other scripted chalk and poppet (startup script above)
  event.recipes.enchanted.witch_cauldron('kubejs:blood_chalk', ['enchanted:ritual_chalk', 'minecraft:redstone', 'minecraft:crimson_fungus'], 2000)
  event.recipes.enchanted.spinning('kubejs:elemental_poppet', ['enchanted:poppet', 'minecraft:magma_cream', 'minecraft:prismarine_crystals'], 750)
})
