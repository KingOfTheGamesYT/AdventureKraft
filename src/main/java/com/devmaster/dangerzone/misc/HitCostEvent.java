package com.devmaster.dangerzone.misc;

import com.devmaster.dangerzone.items.BaseArmour;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public class HitCostEvent {

    public HitCostEvent()
    {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event)
    {
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide()) {
            return;
        }

        applyArmorHitCost(entity);
    }

    private void applyArmorHitCost(LivingEntity entity) {
        for (ItemStack armorPiece : entity.getArmorSlots()) {
            if (armorPiece.getItem() instanceof BaseArmour armour) {
                int damage = armour.getHitCost();

                if (damage > 0) {
                    armorPiece.hurtAndBreak(damage, entity, brokenEntity -> brokenEntity.broadcastBreakEvent(armorPiece.getEquipmentSlot()));
                }
            }
        }
    }
}