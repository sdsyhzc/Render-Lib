package com.ntm.renderlib;

import com.ntm.renderlib.example.ExampleRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HBMRenderCore.MODID)
public class HBMRenderCore {
    public static final String MODID = "renderlib";

    public HBMRenderCore() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ExampleRegistry.register(bus);
    }
}