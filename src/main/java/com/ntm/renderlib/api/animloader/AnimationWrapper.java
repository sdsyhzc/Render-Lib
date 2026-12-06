package com.ntm.renderlib.api.animloader;

public class AnimationWrapper {
    public static final AnimationWrapper EMPTY = new AnimationWrapper(Animation.EMPTY) {
        @Override
        public AnimationWrapper onEnd(EndResult res) { return this; }
    };

    public Animation anim;
    public long startTime;
    public float speedScale = 1.0f;
    public boolean reverse;
    public EndResult endResult = EndResult.END;
    public int prevFrame = 0;

    public AnimationWrapper(Animation a) {
        this.anim = a;
        this.startTime = System.currentTimeMillis();
    }

    public AnimationWrapper onEnd(EndResult res) {
        this.endResult = res;
        return this;
    }

    public static class EndResult {
        public static final EndResult END = new EndResult();
        public EndType type = EndType.END;
    }

    public enum EndType { END, REPEAT, REPEAT_REVERSE, START_NEW, STAY }
}