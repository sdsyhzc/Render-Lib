package com.ntm.renderlib.api.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

public final class PoseHelper {
    private PoseHelper() {}

    public static void centerPivot(PoseStack poseStack) { poseStack.translate(0.5, 0.5, 0.5); }
    public static void uncenterPivot(PoseStack poseStack) { poseStack.translate(-0.5, -0.5, -0.5); }
    public static void turnY(PoseStack poseStack, float degrees) { poseStack.mulPose(Axis.YP.rotationDegrees(degrees)); }
    public static void turnY(PoseStack poseStack, long gameTime, float degreesPerTick) { turnY(poseStack, gameTime * degreesPerTick); }
    public static void turnX(PoseStack poseStack, float degrees) { poseStack.mulPose(Axis.XP.rotationDegrees(degrees)); }
    public static void turnZ(PoseStack poseStack, float degrees) { poseStack.mulPose(Axis.ZP.rotationDegrees(degrees)); }
    public static void scale(PoseStack poseStack, float scale) { poseStack.scale(scale, scale, scale); }
    public static void scale(PoseStack poseStack, float x, float y, float z) { poseStack.scale(x, y, z); }
    public static void translate(PoseStack poseStack, float x, float y, float z) { poseStack.translate(x, y, z); }
}