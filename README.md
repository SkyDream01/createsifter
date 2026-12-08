[CREATE]: https://www.curseforge.com/minecraft/mc-mods/create

# Create Sifting

A simple sifter for the amazing Create mod.
This mod it's meant to be used in modpacks.

Heavily inspired on ex nihilo sieve.

## Minecraft 26.3 port

- Requires Java 25, Minecraft 26.3, NeoForge 26.3.0.118 or a later 26.3 build, and Create: Adapted 0.996.
- Install the Create Sifter and Create: Adapted JARs in the game's `mods` folder. This port includes the sifter logic formerly supplied by Mechanicals Lib.
- For client models and textures, put the official Create 6.0.10 JAR for Minecraft 1.21.1 in `config/create-adapted/external-assets/`. Follow the instructions in the Create: Adapted bundle's `EXTERNAL_ASSETS.md`.
- JEI and EMI – Port Forward display the rotating sifter, mesh, waterlogging, requirements, and output chances. Jade and Ponder also work on 26.3.
- KubeJS retains the `createsifter:sifting` script API and both custom mesh item types. Install the 26.3 KubeJS runtime alongside the mod to enable scripting.

### Build and test

```powershell
.\gradlew.bat build
.\gradlew.bat runData runClientData
.\gradlew.bat runGameTestServer
```

The build reads `create-adapted-neoforge-26.3-0.996.jar` from `F:/Project/create-adapted/build/libs`. Override the directory with `-Pcreate_adapted_libs=<path>` if needed. The installable mod is `createsifter-26.3-2.3.0.jar` in `build/libs`. The GameTest run uses the packaged mods and writes its report to `build/gameTestServer/createsifter-gametest-report.xml`.

The Java data generators write recipes, advancements, loot and tags to `build/generated/serverData` and client models, block states and language to `build/generated/clientData`. The build packages the checked-in resources in `src/generated/resources` and `src/main/resources`.

The Maven publication provides the regular, slim and all artifacts. The CurseForge and Modrinth tasks use `CF_TOKEN` and `MODRINTH_TOKEN`, respectively.

### KubeJS for 26.3

The tested runtime is KubeJS 8.1.0 built from the upstream 26.3 port PR for NeoForge 26.3.0.118. On Windows, the following script builds it and places the runtime with Rhino and Better Advanced Tooltips in `build/kubejs-runtime`. Put all three JARs in `mods` when using the scripting integration. [KubeJS 26.3 port PR](https://github.com/Kube-Mods/KubeJS/pull/1189)

```powershell
.\gradle\prepare-kubejs.ps1
.\gradlew.bat runGameTestServer '-Pkubejs_jar=build/kubejs-runtime/kubejs-neoforge-26.3-8.1.0.jar' '-Pkubejs_runtime_dir=build/kubejs-runtime'
```

The first command can be skipped when the three runtime JARs are already present. The optional integration test checks recipe addition and removal, chanced outputs, conditions, and the two scripted mesh types.

## [Dedicated wiki](https://wiki.mechanicalmods.net/mods/create-sifter/)

## Mechanicals Lib for 1.21.1-2.x
- [Curseforge](https://www.curseforge.com/minecraft/mc-mods/mechanicals-lib)
- [Modrinth](https://modrinth.com/mod/mechanicals-lib)

## Version support & documentation
- 26.3: This port.
- 1.21.1: Supported by upstream.
- 1.20.1: Only critical issues [1.20.x Documentation](https://github.com/oierbravo/createsifter/tree/mc1.20.1/dev)
- 1.19.x: Unsupported: [1.19.x Documentation](https://github.com/oierbravo/createsifter/tree/mc1.19/dev) 
- 1.18.x: Unsupported: [1.18.x Documentation](https://github.com/oierbravo/createsifter/tree/mc1.18/dev)

## Meshes
> Works with the sifter or in hand (like create sandpaper)
- String, Andesite, Brass, Sturdy
- Advanced meshes only work with the brass sifter.
- Configurable mesh durability.
  - By default, only applies to hand sifting.
  - Enchantable with *Unbreaking*
- Added zinc mesh for modpacks.

## Sifter
> Automated sifting. Based on the Millstone block works more or less in the same way. You can toss items on top or feed it with any item automated way (hoppers, funnels, chute...)
- Right Click with a mesh to add it.
- Right Click with empty hand to clear inventories.
  1. Output
  2. Input
  3. Shift + right click: Mesh

## Brass Sifter
- `High` redstone disables processing
- Output filter.
- 8x processing per cycle, configurable.
- Bigger output capaticy, configurable.


## Recipes

### Waterlogged feature (optional)
- `"waterlogged": true`
- Sifters can be waterlogged to get different output.
- In hand meshes act as waterlogged when the player is in a LiquidBlock

### Advanced sifter per recipe (optional)
- `"advancedSifter": true`
- Recipes can require brass sifter for normal meshes too.

### Compact recipes.
- Recipes with same mesh and input block gets merged allowing easier compat.
- Current mods:
  - EnderIO
  - Ars nouveau
  - AE2

### Recipes examples
- See [Included recipes](https://github.com/oierbravo/createsifter/tree/mc1.21.1/dev/src/generated/resources/data/createsifter/recipe/sifting "Included recipes")

### KubeJS scripts
- Remove al Sifting recipes.
```js
ServerEvents.recipes(event => {
  event.remove({ type: 'createsifter:sifting' })
})
```
- Chanced output (binding)
```js
Output.of('minecraft:clay', 0.5)
```
- Add recipes
```js
ServerEvents.recipes(event => {
  /** 
    createsifter.sifting(Output[] result, Ingredient ingredient, ItemStack mesh)
    .processingTime(int time) // optional, default: 500
    .waterlogged(true) //optional, default: false
    .advancedSifter(true) //optional, default: false
  **/
  event.recipes.createsifter.sifting([Output.of('minecraft:clay',0.5),Output.of('minecraft:redstone')],'minecraft:sand',"createsifter:andesite_mesh")
})
```
- Custom meshes
  - Texture location (for this examples): `kubejs/assets/kubejs/textures/item/diamond_mesh.png`
```js
StartupEvents.registry('item', event => {
    
    //Basic mesh
	event.create('diamond_mesh','createsifter:mesh')
      .displayName('Diamond Mesh')
      .parentModel("createsifter:block/meshes/mesh")
      .texture("mesh","kubejs:item/diamond_mesh")
      .maxDamage(77) //Mesh durability
	
	//Advanced mesh
	event.create('advanced_diamond_mesh','createsifter:advanced_mesh')
      .displayName('Advanced Diamond Mesh')
      .parentModel("createsifter:block/meshes/mesh")
      .texture("mesh","kubejs:item/diamond_mesh")
      .texture("frame","minecraft:block/diamond_block")
      .maxDamage(200) //Mesh durability
	
})
```


**Thanks to the Creators of Create.**
