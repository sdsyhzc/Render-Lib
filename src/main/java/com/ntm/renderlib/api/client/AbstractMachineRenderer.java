package com.ntm.renderlib.api.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ntm.renderlib.api.util.ModelHelper;
import com.ntm.renderlib.api.util.PoseHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractMachineRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    protected AbstractMachineRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(T be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        renderMachine(be, partialTick, poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();
    }

    protected abstract void renderMachine(T be, float partialTick, PoseStack poseStack,
                                          MultiBufferSource buffer, int packedLight, int packedOverlay);

    protected void renderBlockModel(BlockState state, PoseStack poseStack,
                                    MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ModelHelper.renderBlockModel(state, poseStack, buffer, packedLight, packedOverlay);
    }

    protected void renderModel(BakedModel model, BlockState state, PoseStack poseStack,
                               MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ModelHelper.renderModel(model, state, poseStack, buffer, packedLight, packedOverlay);
    }

    protected void centerPivot(PoseStack poseStack) { PoseHelper.centerPivot(poseStack); }
    protected void uncenterPivot(PoseStack poseStack) { PoseHelper.uncenterPivot(poseStack); }
    protected void turnY(PoseStack poseStack, float degrees) { PoseHelper.turnY(poseStack, degrees); }
    protected void turnY(PoseStack poseStack, long gameTime, float degreesPerTick) { PoseHelper.turnY(poseStack, gameTime, degreesPerTick); }
    protected void turnX(PoseStack poseStack, float degrees) { PoseHelper.turnX(poseStack, degrees); }
    protected void turnZ(PoseStack poseStack, float degrees) { PoseHelper.turnZ(poseStack, degrees); }
    protected void scale(PoseStack poseStack, float scale) { PoseHelper.scale(poseStack, scale); }
    protected void scale(PoseStack poseStack, float x, float y, float z) { PoseHelper.scale(poseStack, x, y, z); }
    protected void translate(PoseStack poseStack, float x, float y, float z) { PoseHelper.translate(poseStack, x, y, z); }

    protected long getGameTime(T be, float partialTick) {
        long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        return gameTime + (long) partialTick;
    }
}