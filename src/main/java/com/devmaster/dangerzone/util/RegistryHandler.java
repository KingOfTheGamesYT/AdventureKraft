package com.devmaster.dangerzone.util;

import com.devmaster.dangerzone.items.BaseItem;
import com.devmaster.dangerzone.misc.DangerZone;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryHandler {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DangerZone.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DangerZone.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DangerZone.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DangerZone.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DangerZone.MOD_ID);

    public static void init() {
        BLOCKS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
        SOUNDS.register(FMLJavaModLoadingContext.get().getModEventBus());
        CREATIVE_MODE_TABS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
    //=== Blocks ===

    //Block Items

    //Color Blocks

    //Generation

    //MISC

    //Ores

    //Storage

    //Trees

    // === Creative Tabs ===

    public static final RegistryObject<CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("dangerzonetab", RegistryHandler::createItemsTab);

    private static CreativeModeTab createItemsTab() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.dangerzonetab"))
                .icon(() -> new ItemStack(BASILISK_SCALE.get()))
                .displayItems((params, output) -> {
                    output.accept(BASILISK_SCALE.get());
                    output.accept(WATER_DRAGON_SCALE.get());
                })
                .withBackgroundLocation(new ResourceLocation("dangerzone", "textures/gui/inventory_tab.png"))
                .withTabsImage(new ResourceLocation("dangerzone", "textures/gui/tab_icons.png"))
                .build();
    }

    //=== Dimensions ===

    //=== Entities ===

    //Ambient

    //Animals

    //Ants

    //Bosses

    //Hostile Land

    //Hostile Water

    //MISC

    //Neutral

    //Projectiles

    //Tameables

    //Youtubers

    //=== Items ===

    //Armor

    //Boss Drops
    public static final RegistryObject<Item> BASILISK_SCALE = ITEMS.register("basilisk_scale", () -> new BaseItem(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON)) {{addInfo("\u00A72This is your badge of honor.\u00A72");}});
    public static final RegistryObject<Item> WATER_DRAGON_SCALE = ITEMS.register("water_dragon_scale", () -> new BaseItem(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON)) {{addInfo("§bDropped by the Water Dragon.§b");}});

    //Droids

    //Food

    //Gems

    //Ingots

    //Instant Structures

    //Lumps

    //MISC

    //Nuggets

    //Rituals

    //Seeds

    //Spawn Eggs

    //Tokens

    //Tools

    //Weapons

    //=== Petrified Mob Blocks ===

    //Ambient

    //Ants

    //Bosses

    //Hostile Water

    //Hostile Land

    //Youtubers

    //=== SOUNDS ===

}