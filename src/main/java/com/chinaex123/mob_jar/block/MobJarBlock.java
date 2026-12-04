package com.chinaex123.mob_jar.block;

import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarBehaviors;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItems;
import com.chinaex123.mob_jar.item.MobJarItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.ArrayList;
import java.util.List;

public class MobJarBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final MapCodec<MobJarBlock> CODEC = simpleCodec(MobJarBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public MobJarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MobJarBlockEntity(pos, state);
    }

    protected Item getJarItem() {
        return MJItems.MOB_JAR.get();
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof MobJarBlockEntity jar) {
                MobJarBlockEntity.tick(tickLevel, pos, tickState, jar);
            }
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MobJarBlockEntity jar) {
            return MobData.comparatorSignal(jar.getStoredMob().maxHealth());
        }
        return 0;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof MobJarBlockEntity jar) {
            StoredMob mob = MobJarItem.getStoredMob(stack);
            if (!mob.isEmpty()) {
                jar.setStoredMob(mob);
                jar.setDisplayYaw(MobJarBlockEntity.snapDisplayYaw(
                        placer == null ? 0.0F : placer.getYRot() + 180.0F));
            }
            FluidStack fluid = MobJarItem.getFluid(stack);
            if (fluid.isEmpty() && state.getValue(WATERLOGGED)) {
                fluid = new FluidStack(Fluids.WATER, MobJarBlockEntity.FLUID_CAPACITY);
            }
            jar.setFluid(fluid);
        }
    }

    private static boolean isFluidContainer(ItemStack stack) {
        return stack.getItem() instanceof BucketItem
                || stack.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM) != null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof MobJarBlockEntity jar)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        MobJarBlockEntity.tick(level, pos, state, jar);

        StoredMob mob = jar.getStoredMob();
        MobJarContext behaviorContext = context(level, pos, jar, mob);
        MobJarBehavior behavior = MobJarBehaviors.get(behaviorContext);
        if (isFluidContainer(stack) && behavior.handlesBucketUse(stack)) {
            ItemInteractionResult result = behavior.onUseItem(behaviorContext, stack, player, hand);
            if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
                return result;
            }
        }

        if (isFluidContainer(stack)) {
            if (FluidUtil.interactWithFluidHandler(player, hand, jar.getFluidHandler())) {
                if (!level.isClientSide && jar.getFluid().isEmpty() && state.getValue(WATERLOGGED)) {
                    level.setBlock(pos, state.setValue(WATERLOGGED, false), Block.UPDATE_ALL);
                }
                return ItemInteractionResult.SUCCESS;
            }
            return ItemInteractionResult.FAIL;
        }

        if (mob.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        return behavior.onUseItem(behaviorContext, stack, player, hand);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof MobJarBlockEntity jar)) {
            return InteractionResult.PASS;
        }
        MobJarBlockEntity.tick(level, pos, state, jar);

        StoredMob mob = jar.getStoredMob();
        if (mob.isEmpty()) {
            return InteractionResult.PASS;
        }

        MobJarContext context = context(level, pos, jar, mob);
        return MobJarBehaviors.get(context).onUseWithoutItem(context, player);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        MobJarBlockEntity jar = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MobJarBlockEntity be
                ? be
                : null;
        Level level = params.getLevel();
        List<ItemStack> drops = new ArrayList<>();
        ItemStack jarStack;
        if (jar != null && !jar.getStoredMob().isEmpty()) {
            jarStack = MobJarItem.createFilled(getJarItem(), jar.getStoredMob());
        } else {
            jarStack = new ItemStack(getJarItem());
        }
        drops.add(MobJarItem.withFluid(jarStack, fluidForDrop(state, jar)));
        if (jar != null) {
            addExtraDrops(drops, level, jar.getBlockPos(), jar);
        }
        return drops;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()
                && level.getBlockEntity(pos) instanceof MobJarBlockEntity jar) {
            FluidStack fluid = fluidForDrop(state, jar);
            if (!jar.getStoredMob().isEmpty()) {
                Block.popResource(level, pos, MobJarItem.withFluid(
                        MobJarItem.createFilled(getJarItem(), jar.getStoredMob()), fluid));
            } else if (!fluid.isEmpty()) {
                Block.popResource(level, pos, MobJarItem.withFluid(new ItemStack(getJarItem()), fluid));
            }
            List<ItemStack> extraDrops = new ArrayList<>();
            addExtraDrops(extraDrops, level, pos, jar);
            for (ItemStack drop : extraDrops) {
                Block.popResource(level, pos, drop);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        MobJarBlockEntity jar = level.getBlockEntity(pos) instanceof MobJarBlockEntity be ? be : null;
        ItemStack jarStack = jar != null && !jar.getStoredMob().isEmpty()
                ? MobJarItem.createFilled(getJarItem(), jar.getStoredMob())
                : new ItemStack(getJarItem());
        return MobJarItem.withFluid(jarStack, fluidForDrop(state, jar));
    }

    private static FluidStack fluidForDrop(BlockState state, MobJarBlockEntity jar) {
        FluidStack fluid = jar == null ? FluidStack.EMPTY : jar.getFluid();
        if (fluid.isEmpty() && state.getValue(WATERLOGGED)) {
            return new FluidStack(Fluids.WATER, MobJarBlockEntity.FLUID_CAPACITY);
        }
        return fluid;
    }

    private static MobJarContext context(Level level, BlockPos pos, MobJarBlockEntity jar, StoredMob mob) {
        return new MobJarContext(level, pos, jar, mob);
    }

    private static void addExtraDrops(List<ItemStack> drops, Level level, BlockPos pos,
            MobJarBlockEntity jar) {
        MobJarContext context = context(level, pos, jar, jar.getStoredMob());
        for (ItemStack stack : MobJarBehaviors.get(context).getExtraDrops(context)) {
            if (!stack.isEmpty()) {
                drops.add(stack.copy());
            }
        }
    }
}
