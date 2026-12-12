
package com.devmaster.dangerzone.items;

import com.devmaster.dangerzone.misc.ArmourEvents;
import com.devmaster.dangerzone.misc.ArmourEvents.EventType;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.ForgeMod;

import javax.annotation.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class BaseArmour extends ArmorItem {

    protected static final UUID[] SLOT_ID = new UUID[] {
            UUID.fromString("16978b34-e8de-48bb-9657-c142422c05e7"),
            UUID.fromString("87ed54a8-3dc5-44c9-a958-beb7c5b18ecf"),
            UUID.fromString("5471d8c4-5319-4101-9e56-9db077922ccd"),
            UUID.fromString("3bf6e6a0-f0ac-4879-9fb2-d800ddcbe348")
    };

    protected static final UUID MOVEMENT_SPEED = UUID.fromString("27dcaf71-b083-459a-8eca-6d937b129e0d");
    protected static final UUID SWIM_SPEED = UUID.fromString("8cce4d68-479d-4954-8349-10ac59a6a681");
    protected static final UUID GRAVITY = UUID.fromString("3010c57e-d8ba-40d8-bf18-8ae81cde244f");
    protected static final UUID SWING_SPEED = UUID.fromString("cac0fc03-0541-4c70-8266-1955ee5e0c6e");

    protected ArmourEvents event;
    protected Multimap<Attribute, AttributeModifier> modifiers;

    protected float movespeed;
    protected float swimspeed;
    protected float gravity;
    protected float swingspeed;
    protected int setid = -1;
    protected int setpieces = 1;
    private final Supplier<ArmorMaterial> materialSupplier;
    private final Supplier<Integer> hitCostSupplier;
    private volatile ArmorMaterial cachedMaterial;
    private volatile Multimap<Attribute, AttributeModifier> attributeModifiers;
    private String[] info = new String[0];
    public int durabilityMultiplier;

    public BaseArmour(Supplier<ArmorMaterial> materialSupplier, Type type, Properties properties)
    {
        this(materialSupplier, type, properties, () -> 1, null, 1);
    }

    public BaseArmour(Supplier<ArmorMaterial> materialSupplier, Type type, Properties properties, Supplier<Integer> hitCostSupplier, String infoText)
    {
        this(materialSupplier, type, properties, hitCostSupplier, infoText, 1);
    }

    public BaseArmour(Supplier<ArmorMaterial> materialSupplier, Type type, Properties properties, Supplier<Integer> hitCostSupplier, String infoText, int durabilityMultiplier)
    {
        super(createDummyMaterial(), type, properties);

        this.materialSupplier = materialSupplier;
        this.hitCostSupplier = hitCostSupplier;
        this.durabilityMultiplier = durabilityMultiplier;

        if (infoText != null && !infoText.isEmpty()) {
            this.info = new String[] { infoText };
        }

        this.modifiers = buildDefaultAttributeModifiers();
    }

    private static ArmorMaterial createDummyMaterial() {
        return new ArmorMaterial() {

            @Override
            public int getDurabilityForType(Type type)
            {
                return 1;
            }

            @Override
            public int getDefenseForType(Type type)
            {
                return 1;
            }

            @Override
            public int getEnchantmentValue()
            {
                return 1;
            }

            @Override
            public SoundEvent getEquipSound()
            {
                return SoundEvents.ARMOR_EQUIP_LEATHER;
            }

            @Override
            public Ingredient getRepairIngredient()
            {
                return Ingredient.EMPTY;
            }

            @Override
            public String getName()
            {
                return "dummy";
            }

            @Override
            public float getToughness()
            {
                return 0.0F;
            }

            @Override
            public float getKnockbackResistance()
            {
                return 0.0F;
            }
        };
    }

    protected ArmorMaterial getRealMaterial() {
        ArmorMaterial material = cachedMaterial;

        if (material == null) {
            synchronized (this) {
                material = cachedMaterial;

                if (material == null) {
                    material = materialSupplier.get();
                    cachedMaterial = material;
                }
            }
        }

        return material;
    }

    private static int getSlotIndex(EquipmentSlot slot) {
        return switch (slot) {case FEET -> 0;case LEGS -> 1;case CHEST -> 2;case HEAD -> 3;default -> throw new IllegalArgumentException("Invalid armor slot: " + slot);
        };
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type)
    {
        String materialName = getRealMaterial().getName();
        String layer = slot == EquipmentSlot.LEGS ? "layer_2" : "layer_1";

        return "dangerzone:textures/models/armor/" + materialName + "_" + layer + ".png";
    }

    private Multimap<Attribute, AttributeModifier> buildDefaultAttributeModifiers()
    {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        ArmorMaterial material = getRealMaterial();

        UUID id = SLOT_ID[getSlotIndex(this.type.getSlot())];

        builder.put(Attributes.ARMOR, new AttributeModifier(id, "Armor modifier", material.getDefenseForType(this.type), AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, "Armor toughness", material.getToughness(), AttributeModifier.Operation.ADDITION));

        if (material.getKnockbackResistance() != 0)
        {
            builder.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, "Armor knockback resistance", material.getKnockbackResistance(), AttributeModifier.Operation.ADDITION));
        }

        return builder.build();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
    {
        if (slot == this.type.getSlot()) {
            return modifiers;
        }

        return super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return Math.max(1, getRealMaterial().getDurabilityForType(this.type) * durabilityMultiplier);
    }

    @Override
    public int getEnchantmentValue() {
        return getRealMaterial().getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate)
    {
        return getRealMaterial()
                .getRepairIngredient()
                .test(repairCandidate);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
    {
        super.inventoryTick(stack, level, entity, slot, selected);

        if (level.isClientSide || event == null) {
            return;
        }

        if (event.getEventType() == EventType.Auto
                && entity instanceof Player player) {

            int pieces = getEquippedSetPieces(player);

            if (pieces >= setpieces && event.getCondition().test(player, null, null, stack)) {

                event.getAction().accept(player, null, null, stack);
            }
        }
    }

    protected int getEquippedSetPieces(Player player) {
        if (setid < 0)
        {
            return 0;
        }

        int pieces = 0;

        for (ItemStack piece : player.getArmorSlots()) {
            if (piece.getItem() instanceof BaseArmour armour
                    && armour.getSetID() == setid) {
                pieces++;
            }
        }

        return pieces;
    }

    public BaseArmour isSet(int id, int requiredPieces) {
        this.setid = id;
        this.setpieces = Math.max(1, requiredPieces);
        return this;
    }

    public int getSetID() {
        return setid;
    }

    public int getSetPiecesRequired() {
        return setpieces;
    }

    public BaseArmour addEffect(ArmourEvents event) {
        if (event.getEventType() == EventType.Auto) {
            this.event = event;
        } else {
            ArmourEvents.addEvent(event);
        }

        return this;
    }

    public BaseArmour setModifiers(EquipmentSlot slot) {
        if (slot != this.type.getSlot()) {
            return this;
        }

        modifiers = buildDefaultAttributeModifiers();
        attributeModifiers = modifiers;

        return this;
    }

    public BaseArmour setMoveSpeed(float value) {
        movespeed = value;
        return this;
    }

    public BaseArmour setSwimSpeed(float value) {
        swimspeed = value;
        return this;
    }

    public BaseArmour setGravity(float value) {
        gravity = value;
        return this;
    }

    public BaseArmour setSwingSpeed(float value) {
        swingspeed = value;
        return this;
    }

    public BaseArmour rebuildWith(Attribute attribute, UUID id, String modifierName, double value, AttributeModifier.Operation operation)
    {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        builder.putAll(modifiers);
        builder.put(attribute, new AttributeModifier(id, modifierName, value, operation));

        modifiers = builder.build();
        attributeModifiers = modifiers;

        return this;
    }

    public BaseArmour rebuild()
    {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(buildDefaultAttributeModifiers());

        if (swingspeed != 0)
        {
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(SWING_SPEED, "BaseArmour modifier", swingspeed, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (movespeed != 0)
        {
            builder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(MOVEMENT_SPEED, "BaseArmour modifier", movespeed, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (swimspeed != 0)
        {
            builder.put(ForgeMod.SWIM_SPEED.get(), new AttributeModifier(SWIM_SPEED, "BaseArmour modifier", swimspeed, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (gravity != 0)
        {
            builder.put(ForgeMod.ENTITY_GRAVITY.get(), new AttributeModifier(GRAVITY, "BaseArmour modifier", gravity, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        modifiers = builder.build();
        attributeModifiers = modifiers;

        return this;
    }

    public BaseArmour addInfo(String... newInfo)
    {
        if (newInfo != null && newInfo.length > 0) {
            String[] combined = new String[info.length + newInfo.length];
            System.arraycopy(info, 0, combined, 0, info.length);
            System.arraycopy(newInfo, 0, combined, info.length, newInfo.length);
            info = combined;
        }

        return this;
    }

    public String[] getInfo() {
        return info.clone();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        super.appendHoverText(stack, level, tooltip, flag);

        for (String line : info) {
            tooltip.add(Component.literal(line));
        }
    }

    public int getHitCost() {
        return hitCostSupplier == null ? 1 : Math.max(0, hitCostSupplier.get());
    }
}