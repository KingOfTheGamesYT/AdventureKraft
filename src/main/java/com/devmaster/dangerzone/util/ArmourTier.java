
package com.devmaster.dangerzone.util;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;

public class ArmourTier implements ArmorMaterial {

    protected String resourcename;
    protected int durability;
    protected int armor;
    protected int enchantability;
    protected float toughness;
    protected float knockback;
    protected Ingredient repairitem;
    protected boolean ismetal;

    public ArmourTier(String resourcename, int dura, int armor, int enchantability, float toughness, float knockbackresist, boolean ismetal, Item... repairitem)
    {
        this.resourcename = resourcename;
        this.durability = dura;
        this.armor = armor;
        this.enchantability = enchantability;
        this.toughness = toughness;
        this.knockback = knockbackresist;
        this.repairitem = Ingredient.of(repairitem);
        this.ismetal = ismetal;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> durability;
            case LEGGINGS -> durability;
            case CHESTPLATE -> durability;
            case HELMET -> durability;
        };
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type)
    {
        return armor;
    }

    @Override
    public int getEnchantmentValue()
    {
        return enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return ismetal ? SoundEvents.ARMOR_EQUIP_IRON : SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient()
    {
        return repairitem;
    }

    @Override
    public String getName()
    {
        return resourcename;
    }

    @Override
    public float getToughness()
    {
        return toughness;
    }

    @Override
    public float getKnockbackResistance()
    {
        return knockback;
    }
}