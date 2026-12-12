package com.devmaster.dangerzone.blocks;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.registries.RegistryObject;

import java.util.*;

public class BaseBlock extends Block implements BonemealableBlock {

    protected int xpdropped;
    protected String name;
    protected boolean isGrowable;
    protected boolean canSustainPlants;
    protected boolean randomizeSpawn = false;
    protected float damageAmount = 0F;
    protected DamageSource damageSource;
    protected Set<Class<? extends Entity>> damageTargets = new HashSet<>();
    protected Map<RegistryObject<? extends EntityType<?>>, Integer> spawnEntities = new HashMap<>();
    private String[] info = new String[0];
    private boolean glassLike = false;
    private boolean silkTouchOnlyDrop = false;

    public BaseBlock(String name, Properties properties, int xpdropped) {
        this(name, properties, xpdropped, false, false, null);
    }

    public BaseBlock(String name, Properties properties, int xpdropped, boolean isGrowable, boolean canSustainPlants, DamageSource damageSource)
    {
        super(properties);
        this.name = name;
        this.xpdropped = xpdropped;
        this.isGrowable = isGrowable;
        this.canSustainPlants = canSustainPlants;
        this.damageSource = damageSource;
    }

    public BaseBlock(String name, Properties properties, int xpdropped, String... tooltips) {
        this(name, properties, xpdropped);

        if (tooltips != null && tooltips.length > 0) {
            this.info = tooltips.clone();
        }
    }

    public BaseBlock setGlassLike(boolean value) {
        this.glassLike = value;
        return this;
    }

    public BaseBlock silkTouchOnlyDrop(boolean value) {
        this.silkTouchOnlyDrop = value;
        return this;
    }

    public BaseBlock setEntityDamage(float amount) {
        this.damageAmount = amount;
        return this;
    }

    public BaseBlock addDamageTarget(Class<? extends Entity> entity) {
        this.damageTargets.add(entity);
        return this;
    }

    public BaseBlock addSpawnEntity(RegistryObject<? extends EntityType<?>> entity, int count) {
        if (count > 0) {
            this.spawnEntities.put(entity, count);
        }
        return this;
    }

    public BaseBlock setRandomSpawn(boolean value) {
        this.randomizeSpawn = value;
        return this;
    }

    public BaseBlock addInfo(String... newInfo) {
        if (newInfo != null && newInfo.length > 0) {
            String[] combined = new String[this.info.length + newInfo.length];
            System.arraycopy(this.info, 0, combined, 0, this.info.length);
            System.arraycopy(newInfo, 0, combined, this.info.length, newInfo.length);
            this.info = combined;
        }
        return this;
    }

    @Override
    public void appendHoverText(ItemStack stack, BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        for (String s : info) {
            tooltip.add(Component.literal(s));
        }
    }

    private boolean shouldDamage(Entity entity) {
        if (damageTargets.isEmpty()) {
            return true;
        }

        for (Class<? extends Entity> target : damageTargets) {
            if (target.isInstance(entity)) {
                return true;
            }
        }

        return false;
    }

    private boolean hasSilkTouch(ItemStack stack) {
        return !stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction direction)
    {
        return glassLike && adjacentBlockState.getBlock() == this || super.skipRendering(state, adjacentBlockState, direction);
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return glassLike ? 1.0F : super.getShadeBrightness(state, level, pos);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return glassLike || super.propagatesSkylightDown(state, level, pos);
    }

    @Override
    public int getExpDrop(BlockState state, LevelReader level, RandomSource randomSource, BlockPos pos, int fortune, int silktouch)
    {
        if (xpdropped <= 0 || silktouch > 0) {
            return 0;
        }

        int min = (int) (xpdropped * 0.667);
        int max = (int) (xpdropped * 1.5);
        return max <= min ? min : randomSource.nextInt(max - min) + min;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide) {
            damageEntity(entity);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide) {
            damageEntity(entity);
        }
        super.entityInside(state, level, pos, entity);
    }

    private void damageEntity(Entity entity) {
        if (damageAmount > 0F && damageSource != null && shouldDamage(entity)) {
            entity.hurt(damageSource, damageAmount);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> original = super.getDrops(state, builder);

        if (!original.isEmpty()) {
            return original;
        }

        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        boolean silk = tool != null && hasSilkTouch(tool);

        if (silkTouchOnlyDrop && !silk) {
            return Collections.emptyList();
        }
        return Collections.singletonList(new ItemStack(this, 1));
    }

    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience)
    {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);

        if (hasSilkTouch(stack) || spawnEntities.isEmpty()) {
            return;
        }

        RandomSource random = level.random;

        if (randomizeSpawn) {
            int totalWeight = spawnEntities.values().stream().mapToInt(Integer::intValue).sum();

            if (totalWeight <= 0) {
                return;
            }

            int selection = random.nextInt(totalWeight);

            for (Map.Entry<RegistryObject<? extends EntityType<?>>, Integer> entry : spawnEntities.entrySet()) {
                selection -= entry.getValue();

                if (selection < 0) {
                    spawnEntity(level, pos, entry.getKey().get(), 0.5D, 0.5D);
                    return;
                }
            }
        } else {
            for (Map.Entry<RegistryObject<? extends EntityType<?>>, Integer> entry : spawnEntities.entrySet()) {
                for (int i = 0; i < entry.getValue(); i++) {
                    double offsetX = random.nextDouble() - 0.5D;
                    double offsetZ = random.nextDouble() - 0.5D;

                    spawnEntity(level, pos, entry.getKey().get(), 0.5D + offsetX, 0.5D + offsetZ);
                }
            }
        }
    }

    private void spawnEntity(ServerLevel level, BlockPos pos, EntityType<?> type, double offsetX, double offsetZ)
    {
        Entity entity = type.create(level);

        if (entity != null) {
            entity.setPos(pos.getX() + offsetX, pos.getY(), pos.getZ() + offsetZ);
            level.addFreshEntity(entity);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return isGrowable;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return isGrowable;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
    }

    @Override
    public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, IPlantable plantable)
    {
        return canSustainPlants;
    }
}
