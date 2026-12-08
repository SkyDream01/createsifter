package com.oierbravo.createsifter.content.contraptions.components.sifter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.oierbravo.createsifter.infrastucture.config.MConfigs;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import java.util.ArrayList;
import java.util.List;

public class AbstractSifterRenderer<SBE extends AbstractSifterBlockEntity> extends KineticBlockEntityRenderer<SBE> {
    private final StandaloneModelKey<BlockStateModelPart> cog;

    protected AbstractSifterRenderer(BlockEntityRendererProvider.Context context, StandaloneModelKey<BlockStateModelPart> cog) {
        super(context);
        this.cog = cog;
    }

    @Override
    protected List<BlockStateModelPart> getRotatingModelParts(SBE sifter, BlockState state) {
        BlockStateModelPart part = Minecraft.getInstance().getModelManager().getStandaloneModel(cog);
        return part == null ? List.of() : List.of(part);
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new SifterRenderState();
    }

    @Override
    public void extractRenderState(SBE sifter, BlockEntityRenderState state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        super.extractRenderState(sifter, state, partialTick, cameraPos, crumbling);
        SifterRenderState render = (SifterRenderState) state;
        Minecraft minecraft = Minecraft.getInstance();

        render.mesh.clear();
        minecraft.getItemModelResolver().updateForTopItem(render.mesh, sifter.getMeshItemStack(),
                ItemDisplayContext.NONE, sifter.getLevel(), null, 0);
        float progress = sifter.getProgress(partialTick);
        render.meshOffset = MConfigs.client().sifter.renderMovingMesh.get() ? (float) Math.sin(progress * 100) / 40 : 0;
        render.input.clear();
        render.inputHeight = 1 - progress;
        if (!render.mesh.isEmpty() && sifter.isRunning() && render.inputHeight > 0
                && MConfigs.client().sifter.renderSiftedBlock.get()
                && sifter.getInputItemStack().getItem() instanceof BlockItem item) {
            minecraft.getModelManager().getBlockStateModelSet().get(item.getBlock().defaultBlockState())
                    .collectParts(RandomSource.create(0), render.input);
        }
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        SifterRenderState render = (SifterRenderState) state;
        if (!render.mesh.isEmpty()) {
            pose.pushPose();
            pose.translate(.5 - render.meshOffset, 1.51, .5);
            render.mesh.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        if (!render.input.isEmpty()) {
            pose.pushPose();
            pose.translate(.05 - render.meshOffset, 1.05, .05);
            pose.scale(.9f, render.inputHeight, .9f);
            collector.submitBlockModel(pose, getRotatingRenderType(render.input), render.input,
                    BlockModelRenderState.EMPTY_TINTS, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    private static final class SifterRenderState extends KineticRenderState {
        private final ItemStackRenderState mesh = new ItemStackRenderState();
        private final List<BlockStateModelPart> input = new ArrayList<>();
        private float meshOffset;
        private float inputHeight;
    }
}
