package com.ntm.renderlib.api.animloader;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class AnimatedModel {
    public AnimationController controller;
    public String name = "";
    public float[] transform;
    public boolean hasGeometry = true;
    public boolean hasTransform = false;
    public String geo_name = "";
    public AnimatedModel parent;
    public List<AnimatedModel> children = new ArrayList<>();
    public ColladaLoader.MeshData meshData;

    // 贴图路径
    public ResourceLocation texture;

    public void renderAnimated(long sysTime, MultiBufferSource buffer, PoseStack poseStack, int light, int overlay) {
        if (this.controller == null || this.controller.activeAnim == AnimationWrapper.EMPTY) {
            this.render(buffer, poseStack, light, overlay);
            return;
        }

        AnimationWrapper activeAnim = this.controller.activeAnim;
        int numKeyFrames = activeAnim.anim.numKeyFrames;
        int diff = (int) (sysTime - activeAnim.startTime);

        if (diff > activeAnim.anim.length) {
            int diff2 = diff % activeAnim.anim.length;
            switch (activeAnim.endResult.type) {
                case REPEAT -> activeAnim.startTime = sysTime - diff2;
                case REPEAT_REVERSE -> {
                    activeAnim.startTime = sysTime - diff2;
                    activeAnim.reverse = !activeAnim.reverse;
                }
                case STAY -> activeAnim.startTime = sysTime - activeAnim.anim.length;
                case END -> {
                    this.controller.activeAnim = AnimationWrapper.EMPTY;
                    this.render(buffer, poseStack, light, overlay);
                    return;
                }
            }
        }

        diff = (int) (sysTime - activeAnim.startTime);
        if (activeAnim.reverse) diff = activeAnim.anim.length - diff;
        diff = (int) (diff * activeAnim.speedScale);

        float remappedTime = Mth.clamp(diff * (numKeyFrames - 1) / (float) activeAnim.anim.length, 0.0f, numKeyFrames - 1);
        int first = (int) remappedTime;
        int next = Math.min(first + 1, numKeyFrames - 1);

        this.renderWithIndex(remappedTime - first, first, next, buffer, poseStack, light, overlay);
    }

    protected void renderWithIndex(float inter, int firstIndex, int nextIndex, MultiBufferSource buffer, PoseStack poseStack, int light, int overlay) {
        poseStack.pushPose();
        boolean hidden = false;

        if (this.hasTransform) {
            Transform[] transforms = this.controller.activeAnim.anim.objectTransforms.get(this.name);
            if (transforms != null && firstIndex < transforms.length && nextIndex < transforms.length) {
                hidden = transforms[firstIndex].hidden;
                transforms[firstIndex].interpolateAndApply(transforms[nextIndex], inter, poseStack);
            }
        }

        if (this.hasGeometry && !hidden && meshData != null) {
            drawMesh(buffer, poseStack, light, overlay);
        }

        for (AnimatedModel m : this.children) {
            m.renderWithIndex(inter, firstIndex, nextIndex, buffer, poseStack, light, overlay);
        }
        poseStack.popPose();
    }

    public void render(MultiBufferSource buffer, PoseStack poseStack, int light, int overlay) {
        poseStack.pushPose();
        if (this.hasTransform && this.transform != null) {
            poseStack.mulPoseMatrix(new Matrix4f().set(this.transform));
        }

        if (this.hasGeometry && meshData != null) {
            drawMesh(buffer, poseStack, light, overlay);
        }

        for (AnimatedModel m : this.children) {
            m.render(buffer, poseStack, light, overlay);
        }
        poseStack.popPose();
    }

    private void drawMesh(MultiBufferSource bufferSource, PoseStack poseStack, int light, int overlay) {
        if (this.texture == null) return;

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture));
        Matrix4f matrix = poseStack.last().pose();

        int[] idx = meshData.indices;
        float[] pos = meshData.positions;
        float[] uv = meshData.texCoords;

        if (idx.length > 0 && pos.length > 0) {
            // 【核心防拉丝魔法】
            // 我们不再管什么三角形组合，我们假定 DAE 导出的数据是按 3 个顶点为一个面片的
            // 步长严格设为每次跳 9 个数字（3个顶点 * (1个顶点索引 + 1个法线索引 + 1个UV索引)）
            for (int i = 0; i < idx.length - 8; i += 9) {
                for (int j = 0; j < 3; j++) {
                    // 取当前顶点的三个属性索引
                    int vIndex = idx[i + j * 3] * 3;
                    int nIndex = idx[i + j * 3 + 1] * 3;
                    int tIndex = idx[i + j * 3 + 2] * 2;

                    // 防止越界（安全第一）
                    if (vIndex >= pos.length || tIndex >= uv.length) continue;

                    float x = pos[vIndex];
                    float y = pos[vIndex + 1];
                    float z = pos[vIndex + 2];

                    float u = uv[tIndex];
                    float v = 1.0f - uv[tIndex + 1]; // V轴翻转

                    // 法线处理（如果越界，默认朝上，防止纯黑）
                    float nx = 0, ny = 1, nz = 0;
                    if (meshData.normals != null && nIndex < meshData.normals.length - 2) {
                        nx = meshData.normals[nIndex];
                        ny = meshData.normals[nIndex + 1];
                        nz = meshData.normals[nIndex + 2];
                    }

                    consumer.vertex(matrix, x, y, z)
                            .color(1.0f, 1.0f, 1.0f, 1.0f)
                            .uv(u, v)
                            .overlayCoords(overlay)
                            .uv2(light)
                            .normal(poseStack.last().normal(), nx, ny, nz)
                            .endVertex();
                }
            }
        }
    }
}