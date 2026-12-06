package com.ntm.renderlib.api.animloader;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.util.Optional;

public class DaeRenderer implements BlockEntityRenderer<AnimationTestBlockEntity> {

    private static AnimatedModel cachedModel = null;
    private static boolean loadFailed = false;

    public DaeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(AnimationTestBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {

        // 1. 加载模型 (只会加载一次)
        if (cachedModel == null && !loadFailed) {
            try {
                // 这里换成你刚才导出的模型文件名
                ResourceLocation daeLoc = ResourceLocation.fromNamespaceAndPath("renderlib", "models/crystallizer.dae");
                Optional<Resource> optionalResource = Minecraft.getInstance().getResourceManager().getResource(daeLoc);

                if (optionalResource.isPresent()) {
                    cachedModel = ColladaLoader.load(daeLoc, true); // 注意这里我传了 daeLoc，因为我改写了 ColladaLoader 的加载逻辑

                    if (cachedModel != null) {
                        // 这里换成你模型自带的贴图名字
                        assignTexture(cachedModel, ResourceLocation.fromNamespaceAndPath("renderlib", "textures/block/crystallizer.png"));
                        System.out.println("========== [RenderLib] 成功加载 DAE 模型！ ==========");
                    } else {
                        System.err.println("[RenderLib] 模型解析失败！");
                        loadFailed = true;
                    }
                } else {
                    System.err.println("[RenderLib] 找不到文件: " + daeLoc);
                    loadFailed = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
                loadFailed = true;
            }
        }

        // 2. 渲染模型
        if (cachedModel != null) {
            poseStack.pushPose();

            // 【坐标系修正】
            // Blockbench 导出的模型通常是以 1 格 = 1 单位，但原点在中心。
            // 把它缩小到方块大小，并移动到方块左下角
            // 改成 1.0f，让它恢复到方块原本的 1x1x1 大小
            // 把 1.0f 改成 0.333f
            poseStack.scale(0.333f, 0.333f, 0.333f);

// 因为缩小了 3 倍，所以平移也要跟着变
// 如果你想让它居中，把 0.5 乘 3 就是 1.5
            poseStack.translate(1.5, 0.0, 1.5);
            // 如果模型躺平了，就把它转过来 (90度)
            // poseStack.mulPose(Axis.XP.rotationDegrees(90));

            // 渲染
            cachedModel.render(buffer, poseStack, packedLight, packedOverlay);

            poseStack.popPose();
        }
    }

    private void assignTexture(AnimatedModel m, ResourceLocation tex) {
        m.texture = tex;
        for (AnimatedModel c : m.children) {
            assignTexture(c, tex);
        }
    }
}