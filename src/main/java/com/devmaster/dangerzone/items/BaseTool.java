package com.devmaster.dangerzone.items;

import com.devmaster.dangerzone.util.ToolTier;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BaseTool extends Item {

    public static final int PICKAXE = 1;
    public static final int AXE = 2;
    public static final int SHOVEL = 4;
    public static final int HOE = 8;
    public static final int SWORD = 16;

    protected static final UUID MOVESPEED = UUID.fromString("35f5b798-7778-4017-98f9-ff557dc28f03");
    protected static final UUID REACH = UUID.fromString("168fad76-3979-4638-91c9-a366c0933551");
    private static final UUID ATTACK_DAMAGE = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private static final UUID ATTACK_SPEED = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");

    private static final String HAS_ENCHANTS_TAG = "hasEnchants";
    protected final ToolTier tier;

    protected final Map<Enchantment, Integer> defaultEnchantments = new HashMap<>();
    private final List<String> info = new ArrayList<>();
    private final int toolCategories;
    private final int hitCost;
    private float reach = 0;
    private float movespeed = 0;
    private float lifeSteal = 0;
    private final Multimap<Attribute, AttributeModifier> baseModifiers;
    protected Multimap<Attribute, AttributeModifier> modifiers;

    public BaseTool(ToolTier tier, int toolCategories, int hitCost) {
        super(new Item.Properties().durability(tier.getUses()));

        this.tier = tier;
        this.toolCategories = toolCategories;
        this.hitCost = hitCost;

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(ATTACK_DAMAGE, "gear_damage", tier.getAttackDamage(), AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(ATTACK_SPEED, "gear_speed", tier.getAttackSpeed(), AttributeModifier.Operation.ADDITION));

        this.baseModifiers = builder.build();
        this.modifiers = baseModifiers;
    }

    public ToolTier getTier() {
        return tier;
    }

    public int getToolCategories() {
        return toolCategories;
    }

    public boolean hasCategory(int category) {
        return (toolCategories & category) != 0;
    }

    public BaseTool addDefaultEnchantment(Enchantment enchantment, int level)
    {
        defaultEnchantments.put(enchantment, level);
        return this;
    }

    private void applyDefaultEnchantments(ItemStack stack) {
        if (stack.getOrCreateTag().getBoolean(HAS_ENCHANTS_TAG)) {
            return;
        }

        for (Map.Entry<Enchantment, Integer> entry :
                defaultEnchantments.entrySet()) {
            stack.enchant(entry.getKey(), entry.getValue());
        }

        stack.getOrCreateTag().putBoolean(HAS_ENCHANTS_TAG, true);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
    {
        super.inventoryTick(stack, level, entity, slot, selected);

        if (!level.isClientSide && entity instanceof LivingEntity) {
            applyDefaultEnchantments(stack);
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {

        if (hasCategory(PICKAXE) && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return tier.getSpeed();
        }

        if (hasCategory(AXE) && state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return tier.getSpeed();
        }

        if (hasCategory(SHOVEL) && state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return tier.getSpeed();
        }

        if (hasCategory(HOE) && state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return tier.getSpeed();
        }

        if (hasCategory(SWORD) && (state.is(BlockTags.LEAVES)
                || state.is(BlockTags.FLOWERS)
                || state.is(Blocks.COBWEB)
                || state.is(Blocks.BAMBOO)
                || state.is(Blocks.LADDER)
                || state.is(Blocks.VINE))) {
            return tier.getSpeed();
        }

        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {

        boolean correctCategory = (hasCategory(PICKAXE) && state.is(BlockTags.MINEABLE_WITH_PICKAXE))
                        || (hasCategory(AXE)
                        && state.is(BlockTags.MINEABLE_WITH_AXE))
                        || (hasCategory(SHOVEL)
                        && state.is(BlockTags.MINEABLE_WITH_SHOVEL))
                        || (hasCategory(HOE)
                        && state.is(BlockTags.MINEABLE_WITH_HOE));

        if (!correctCategory) {
            return false;
        }

        int level = tier.getLevel();

        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return level >= 3;
        }

        if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
            return level >= 2;
        }

        if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
            return level >= 1;
        }

        return true;
    }

    private void damageTool(ItemStack stack, Player player, InteractionHand hand)
    {
        stack.hurtAndBreak(hitCost, player, entity -> entity.broadcastBreakEvent(hand));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (player == null || player.isCreative()) {
            return InteractionResult.PASS;
        }

        ItemStack stack = context.getItemInHand();
        BlockState state = level.getBlockState(pos);

        if (hasCategory(AXE)) {
            BlockState stripped = state.getToolModifiedState(context, ToolActions.AXE_STRIP, false);

            if (stripped != null) {
                if (!level.isClientSide) {
                    level.setBlock(pos, stripped, 11);
                    damageTool(stack, player, context.getHand());
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        if (hasCategory(SHOVEL)) {
            BlockState path = state.getToolModifiedState(context, ToolActions.SHOVEL_FLATTEN, false);

            if (path != null) {
                if (!level.isClientSide) {
                    level.setBlock(pos, path, 11);
                    damageTool(stack, player, context.getHand());
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        if (hasCategory(HOE)) {
            BlockState tilled = state.getToolModifiedState(context, ToolActions.HOE_TILL, false);

            if (tilled != null) {
                if (!level.isClientSide) {
                    level.setBlock(pos, tilled, 11);
                    damageTool(stack, player, context.getHand());
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return super.useOn(context);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
    {

        if (attacker instanceof Player player) {
            damageTool(stack, player, InteractionHand.MAIN_HAND);

            if (!player.level().isClientSide && lifeSteal > 0.0F) {
                player.heal(lifeSteal);
            }
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player)
    {
        if (hasCategory(SWORD)) {
            return !player.isCreative();
        }

        return super.canAttackBlock(state, level, pos, player);
    }

    public BaseTool reach(float value) {
        this.reach = value;
        return rebuild();
    }

    public BaseTool movespeed(float value) {
        this.movespeed = value;
        return rebuild();
    }

    public BaseTool lifeSteal(float value) {
        this.lifeSteal = value;
        return this;
    }

    public BaseTool rebuild() {

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        builder.putAll(baseModifiers);

        if (movespeed != 0) {
            builder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(MOVESPEED, "tool_movespeed", movespeed, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (reach != 0) {
            builder.put(ForgeMod.BLOCK_REACH.get(), new AttributeModifier(REACH, "tool_reach", reach, AttributeModifier.Operation.ADDITION));
        }

        this.modifiers = builder.build();
        return this;
    }

    public BaseTool addInfo(String... lines) {
        if (lines != null) {
            Collections.addAll(info, lines);
        }

        return this;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag)
    {
        super.appendHoverText(stack, level, tooltip, flag);

        for (String line : info) {
            tooltip.add(Component.literal(line));
        }
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.MAINHAND ? modifiers : super.getDefaultAttributeModifiers(slot);
    }
}