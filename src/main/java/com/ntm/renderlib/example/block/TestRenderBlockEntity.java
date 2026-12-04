package com.ntm.renderlib.example.block;

import com.ntm.renderlib.example.ExampleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TestRenderBlockEntity extends BlockEntity {
    public TestRenderBlockEntity(BlockPos pos, BlockState state) {
        super(ExampleRegistry.TEST_RENDER.get(), pos, state);
    }
}