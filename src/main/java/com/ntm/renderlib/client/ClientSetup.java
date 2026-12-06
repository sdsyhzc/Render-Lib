package com.ntm.renderlib.client;

import com.ntm.renderlib.HBMRenderCore;
import com.ntm.renderlib.api.animloader.DaeRenderer;
import com.ntm.renderlib.example.ExampleRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HBMRenderCore.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ExampleRegistry.registerRenderers(event);

        // 【新增】注册 DAE 测试渲染器
        event.registerBlockEntityRenderer(HBMRenderCore.ANIM_TEST_BE.get(), DaeRenderer::new);
    }
}