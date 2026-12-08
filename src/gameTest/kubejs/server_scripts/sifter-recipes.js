ServerEvents.recipes(event => {
    event.remove({ id: 'createsifter:sifting/dust_brass' })
    event.recipes.createsifter.sifting(
        [Output.of('minecraft:clay_ball', 0.5), 'minecraft:redstone'],
        'minecraft:sand',
        'kubejs:sifter_test_advanced_mesh'
    ).processingTime(44).waterlogged(true).advancedSifter(true)
        .requirements([RecipeRequirement.minSpeed(16)])
        .id('kubejs:sifter_test_output')
})
