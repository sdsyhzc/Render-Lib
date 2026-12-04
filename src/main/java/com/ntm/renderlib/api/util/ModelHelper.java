package com.ntm.renderlib.api.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

public final class ModelHelper {
    private ModelHelper() {}

    public static BakedModel getBlockModel(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }

    public static void renderBlockModel(BlockState state, PoseStack poseStack,
                                        MultiBufferSource buffer, int packedLight, int packedOverlay) {
        renderModel(getBlockModel(state), state, poseStack, buffer, packedLight, packedOverlay);
    }

    public static void renderModel(BakedModel model, BlockState state, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(),
                buffer.getBuffer(RenderType.cutout()),
                state,
                model,
                1.0f, 1.0f, 1.0f,
                packedLight,
                packedOverlay,
                ModelData.EMPTY,
                RenderType.cutout()
        );
    }
}