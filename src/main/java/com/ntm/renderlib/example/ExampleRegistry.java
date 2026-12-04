package com.ntm.renderlib.example;

import com.ntm.renderlib.HBMRenderCore;
import com.ntm.renderlib.example.block.TestRenderBlock;
import com.ntm.renderlib.example.block.TestRenderBlockEntity;
import com.ntm.renderlib.example.client.TestRenderRenderer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExampleRegistry {
    private ExampleRegistry() {}

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, HBMRenderCore.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, HBMRenderCore.MODID);

    public static final RegistryObject<Block> TEST_RENDER_BLOCK = BLOCKS.register("test_render",
            () -> new TestRenderBlock(BlockBehaviour.Properties.of()
                    .strength(1.0f).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<BlockEntityType<TestRenderBlockEntity>> TEST_RENDER =
            BLOCK_ENTITIES.register("test_render",
                    () -> BlockEntityType.Builder.of(TestRenderBlockEntity::new, TEST_RENDER_BLOCK.get()).build(null));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TEST_RENDER.get(), TestRenderRenderer::new);
    }
}