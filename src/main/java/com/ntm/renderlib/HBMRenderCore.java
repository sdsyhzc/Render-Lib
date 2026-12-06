package com.ntm.renderlib;

import com.ntm.renderlib.api.animloader.AnimationTestBlock;
import com.ntm.renderlib.api.animloader.AnimationTestBlockEntity;
import com.ntm.renderlib.api.animloader.DaeRenderer;
import com.ntm.renderlib.example.ExampleRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(HBMRenderCore.MODID)
public class HBMRenderCore {
    public static final String MODID = "renderlib";

    // 全局注册器
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);

    // 注册 DAE 测试方块
    public static final RegistryObject<Block> ANIM_TEST_BLOCK = BLOCKS.register("anim_test",
            () -> new AnimationTestBlock(BlockBehaviour.Properties.of()
                    .strength(1.0f).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<BlockEntityType<AnimationTestBlockEntity>> ANIM_TEST_BE =
            BLOCK_ENTITIES.register("anim_test",
                    () -> BlockEntityType.Builder.of(AnimationTestBlockEntity::new, ANIM_TEST_BLOCK.get()).build(null));

    public HBMRenderCore() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        // 注册原有示例
        ExampleRegistry.register(bus);

        // 注册测试用 DAE 方块
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }
}