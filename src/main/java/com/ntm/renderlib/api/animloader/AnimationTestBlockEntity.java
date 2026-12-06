package com.ntm.renderlib.api.animloader;

import com.ntm.renderlib.HBMRenderCore;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class AnimationTestBlockEntity extends BlockEntity {
    public AnimationTestBlockEntity(BlockPos pos, BlockState state) {
        super(HBMRenderCore.ANIM_TEST_BE.get(), pos, state);
    }

    // 【核心修改】把渲染包围盒撑大到 10x10x10 的空间，这样就算模型飞出方块也能看见
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.getX() - 5, worldPosition.getY() - 5, worldPosition.getZ() - 5,
                worldPosition.getX() + 5, worldPosition.getY() + 5, worldPosition.getZ() + 5
        );
    }
}