package com.ntm.renderlib.api.animloader;

public class AnimationController {
    public AnimationWrapper activeAnim = AnimationWrapper.EMPTY;
    public void setAnim(AnimationWrapper w) { this.activeAnim = w; }
    public void stopAnim() { this.activeAnim = AnimationWrapper.EMPTY; }
}