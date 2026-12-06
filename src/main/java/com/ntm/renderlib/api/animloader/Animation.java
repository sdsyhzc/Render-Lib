package com.ntm.renderlib.api.animloader;

import java.util.HashMap;
import java.util.Map;

public class Animation {
    public static final Animation EMPTY = new Animation();
    public int length = 0;
    public int numKeyFrames = 0;
    public Map<String, Transform[]> objectTransforms = new HashMap<>();
}