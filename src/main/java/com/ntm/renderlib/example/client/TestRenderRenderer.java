package com.ntm.renderlib.example.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ntm.renderlib.api.client.AbstractMachineRenderer;
import com.ntm.renderlib.example.ExampleRegistry;
import com.ntm.renderlib.example.block.TestRenderBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class TestRenderRenderer extends AbstractMachineRenderer<TestRenderBlockEntity> {

    public TestRenderRenderer(BlockEntityRendererProvider.Context context) { super(context); }

    @Override
    protected void renderMachine(TestRenderBlockEntity be, float partialTick, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = ExampleRegistry.TEST_RENDER_BLOCK.get().defaultBlockState();
        net.minecraft.client.resources.model.BakedModel model = net.minecraft.client.Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
       // System.out.println("Model missing? " + (model == net.minecraft.client.Minecraft.getInstance().getModelManager().getMissingModel()));
        //System.out.println("Quads: " + model.getQuads(state, null, net.minecraft.util.RandomSource.create()).size());
        renderBlockModel(state, poseStack, buffer, packedLight, packedOverlay);
    }
}