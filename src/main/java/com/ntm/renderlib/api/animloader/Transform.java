package com.ntm.renderlib.api.animloader;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Transform {
    public Vector3f scale = new Vector3f();
    public Vector3f translation = new Vector3f();
    public Quaternionf rotation = new Quaternionf();
    public boolean hidden = false;

    public Transform(float[] matrix) {
        Matrix4f mat = new Matrix4f().set(matrix);
        mat.getScale(scale);
        mat.getTranslation(translation);
        rotation.setFromUnnormalized(mat);
        rotation.normalize();
    }

    public void interpolateAndApply(Transform other, float inter, PoseStack poseStack) {
        Vector3f t = new Vector3f(this.translation).lerp(other.translation, inter);
        Vector3f s = new Vector3f(this.scale).lerp(other.scale, inter);
        Quaternionf r = new Quaternionf(this.rotation).slerp(other.rotation, inter);

        poseStack.translate(t.x, t.y, t.z);
        poseStack.mulPose(r);
        poseStack.scale(s.x, s.y, s.z);
    }
}