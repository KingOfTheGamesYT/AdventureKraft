package com.devmaster.dangerzone.util;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class ToolTier implements Tier {

    private int uses = 0;
    private int harvestLevel = 2;
    private int enchantability = 0;
    private int efficiency = 0;
    private float swingSpeed = 1;
    private float damage = 0;
    private Item repairItem;

    public ToolTier(int uses, float damage, int efficiency, float swingSpeed) {
        this.uses = uses;
        this.damage = damage;
        this.efficiency = efficiency;
        this.swingSpeed = swingSpeed;
    }

    public ToolTier level(int level) {
        this.harvestLevel = level;
        return this;
    }

    public ToolTier enchanting(int enchantability) {
        this.enchantability = enchantability;
        return this;
    }

    public ToolTier material(Item item) {
        this.repairItem = item;
        return this;
    }

    @Override
    public int getUses() {
        return uses;
    }

    @Override
    public float getSpeed() {
        return efficiency;
    }

    @Override
    public float getAttackDamageBonus() {
        return damage;
    }

    @Override
    public int getLevel() {
        return harvestLevel;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairItem == null ? Ingredient.EMPTY : Ingredient.of(repairItem);
    }

    public float getAttackDamage()
    {
        return damage;
    }

    public float getAttackSpeed()
    {
        return swingSpeed;
    }
}
