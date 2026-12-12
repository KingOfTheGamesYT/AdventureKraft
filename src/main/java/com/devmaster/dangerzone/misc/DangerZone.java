package com.devmaster.dangerzone.misc;

//import com.devmaster.dangerzone.configs.BaseConfig;
//import com.devmaster.dangerzone.util.RegistryHandler;
//import com.devmaster.dangerzone.world.gen.ArmoredMobSpawnEvents;

import com.devmaster.dangerzone.util.RegistryHandler;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DangerZone.MOD_ID)
public class DangerZone {
    public static final String MOD_ID = "dangerzone";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final TagKey<Block> MINERS_DREAM_MINEABLE = TagKey.create(Registries.BLOCK, new ResourceLocation(DangerZone.MOD_ID, "miners_dream_breakable"));

    public DangerZone() {
    //    BaseConfig.register();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        RegistryHandler.init();
        modEventBus.addListener(this::onCommonSetup);
     //   MinecraftForge.EVENT_BUS.register(ArmoredMobSpawnEvents.class);
        new HitCostEvent();
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
    }
}
