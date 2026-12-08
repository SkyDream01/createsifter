package com.oierbravo.createsifter.compat.jei.category;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.compat.viewer.SifterAnimation;
import com.oierbravo.createsifter.compat.viewer.SifterRecipeText;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager.DisplayRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.oierbravo.createsifter.register.ModBlocks;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.ItemStackTemplate;

import java.text.NumberFormat;

public class SiftingCategory implements IRecipeCategory<DisplayRecipe> {
    public static final IRecipeType<DisplayRecipe> TYPE = IRecipeType.create(ModConstants.asResource("sifting"), DisplayRecipe.class);
    private final IDrawable icon;

    public SiftingCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemLike(ModBlocks.SIFTER.get());
    }

    @Override
    public IRecipeType<DisplayRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("createsifter.recipe.sifting");
    }

    @Override
    public int getWidth() {
        return 177;
    }

    @Override
    public int getHeight() {
        return 120;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DisplayRecipe display, IFocusGroup focuses) {
        var recipe = display.recipe();
        builder.addInputSlot(3, 3).setStandardSlotBackground().add(recipe.input().display());
        builder.addSlot(RecipeIngredientRole.INPUT, 3, 22).setStandardSlotBackground().add(recipe.mesh());
        if (recipe.waterlogged())
            builder.addSlot(RecipeIngredientRole.INPUT, 3, 41).setStandardSlotBackground().addFluidStack(Fluids.WATER, 1000);
        if (recipe.requiresAdvancedSifter())
            builder.addInvisibleIngredients(RecipeIngredientRole.CRAFTING_STATION).add(Ingredient.of(ModBlocks.BRASS_SIFTER.get()).display());

        for (int index = 0; index < recipe.results().size(); index++) {
            ProcessingOutput output = recipe.results().get(index);
            if (output.getStack().isEmpty())
                continue;
            var slot = builder.addOutputSlot(recipe.results().size() == 1 ? 45 : 4 + 19 * (index % 9), 62 + 18 * (index / 9))
                    .setOutputSlotBackground().setSlotName("sifted_" + index).add(ItemStackTemplate.fromNonEmptyStack(output.getStack()));
            if (output.getChance() < 1f) {
                NumberFormat percent = NumberFormat.getPercentInstance();
                percent.setMaximumFractionDigits(2);
                slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.literal(percent.format(output.getChance()))));
            }
        }
    }

    @Override
    public void createRecipeExtras(mezz.jei.api.gui.widgets.IRecipeExtrasBuilder builder, DisplayRecipe display, IFocusGroup focuses) {
        var recipe = display.recipe();
        if (recipe.results().size() <= 27)
            return;
        var slots = builder.getRecipeSlots().getSlots(RecipeIngredientRole.OUTPUT);
        builder.addScrollGridWidget(slots, 9, 3).setPosition(4, 61);
    }

    @Override
    public Identifier getIdentifier(DisplayRecipe display) {
        return display.id();
    }

    @Override
    public void draw(DisplayRecipe display, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        var recipe = display.recipe();
        AllGuiTextures.JEI_SHADOW.render(graphics, 13, 42);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 21, 3);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 52, 33);
        SifterAnimation.draw(graphics, 38, 43, recipe.requiresAdvancedSifter(), recipe.waterlogged());

        var font = Minecraft.getInstance().font;
        graphics.text(font, SifterRecipeText.TITLE, 67, 4, -1, true);
        var requirements = SifterRecipeText.requirements(recipe);
        for (int row = 0; row < Math.min(requirements.size(), 4); row++)
            graphics.text(font, requirements.get(row), 72, 18 + row * 9, 0xff808080, false);
    }

    @Override
    public void getTooltip(mezz.jei.api.gui.builder.ITooltipBuilder tooltip, DisplayRecipe display,
                           IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (mouseX >= 67 && mouseX < 177 && mouseY >= 4 && mouseY < 57)
            tooltip.addAll(SifterRecipeText.requirements(display.recipe()));
    }
}
