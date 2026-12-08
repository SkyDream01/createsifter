package com.oierbravo.createsifter.content.contraptions.components.meshes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.oierbravo.createsifter.register.ModItemComponents;
import net.createmod.catnip.api.client.animation.AnimationTickHolder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public record MeshItemRenderer(ItemModel base) implements ItemModel {
    private static final SpecialModelRenderer<ItemStackRenderState> CONTENTS = new SpecialModelRenderer<>() {
        @Override
        public void submit(ItemStackRenderState contents, PoseStack pose, SubmitNodeCollector collector,
                           int light, int overlay, boolean foil, int outlineColor) {
            contents.submit(pose, collector, light, overlay, outlineColor);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> consumer) {}

        @Override
        public ItemStackRenderState extractArgument(ItemStack stack) {
            throw new UnsupportedOperationException("The contents are extracted by the mesh item model");
        }
    };

    @Override
    public void update(ItemStackRenderState state, ItemStack mesh, ItemModelResolver resolver,
                       ItemDisplayContext context, ClientLevel level, ItemOwner owner, int seed) {
        base.update(state, mesh, resolver, context, level, owner, seed);
        MeshItemComponent held = mesh.get(ModItemComponents.MESH_SIFTING);
        if (held == null || held.item().isEmpty() || context == ItemDisplayContext.NONE)
            return;

        ItemStackRenderState contents = new ItemStackRenderState();
        resolver.updateForTopItem(contents, held.item(), ItemDisplayContext.NONE, level, owner, seed);
        var transform = new Matrix4f();
        if (context == ItemDisplayContext.GUI) {
            transform.translate(0, 0, .35f);
        } else {
            float bob = 0;
            if (owner instanceof LivingEntity living && living.isUsingItem()) {
                float ticks = living.getTicksUsingItem() + AnimationTickHolder.getPartialTicks();
                bob = Mth.abs(Mth.sin(ticks * Mth.PI / 4)) / 10;
                state.setAnimated();
            }
            transform.translate(0, .22f + bob, -.28f);
        }
        var layer = state.newLayer();
        layer.setLocalTransform(transform.scale(.5f));
        layer.setupSpecialModel(CONTENTS, contents);
        state.appendModelIdentityElement(held);
    }
}
