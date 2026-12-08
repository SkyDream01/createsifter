StartupEvents.registry('item', event => {
    event.create('sifter_test_mesh', 'createsifter:mesh').maxDamage(77)
        .parentModel('createsifter:block/meshes/mesh')
        .texture('mesh', 'kubejs:item/sifter_test_mesh')

    event.create('sifter_test_advanced_mesh', 'createsifter:advanced_mesh').maxDamage(200)
        .parentModel('createsifter:block/meshes/mesh')
        .texture('mesh', 'kubejs:item/sifter_test_mesh')
        .texture('frame', 'minecraft:block/diamond_block')
})
