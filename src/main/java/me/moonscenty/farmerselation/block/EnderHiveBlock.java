package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.recipe.HoneyMakingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import me.moonscenty.farmerselation.block.entity.AutomationItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;

/**
 * 엔더 벌통 (설계 문서 7.4 별빛 꿀): 엔드에만 놓는 벌통. 벌 없이 레시피({@link HoneyMakingRecipe})의 시간(기본 5분)마다 꿀 한 병 분량이 차고, 최대 네 병 분량까지 담는다.
 * GUI 없이 우클릭으로만 다룬다.
 * <ul>
 *   <li>유리병을 들고 우클릭하면 병 하나를 벌통 앞 선반에 건다 (선반은 네 칸). 꿀이 있으면 바로, 없으면 꿀이 찰 때 알아서
 *       병에 담겨 별빛 꿀이 된다.</li>
 *   <li>빈손(유리병이 아닌 것)으로 우클릭하면 다 담긴 별빛 꿀을 모두 꺼내고, 없으면 빈 병을 돌려받는다.</li>
 *   <li>꿀이 다 차면(병에 담긴 것 포함 네 병 분량) 더 차지 않는다. 부수면 걸린 병은 떨어지고, 병에 안 담긴 꿀은 사라진다.</li>
 * </ul>
 * 블록 엔티티 없이 블록 상태(꿀·빈 병·별빛 꿀 병 수)와 예약 틱만 쓴다. 선반의 병은 모델로 보인다.
 * 호퍼: 위·옆으로 유리병을 선반에 걸고, 아래로 다 담긴 별빛 꿀만 꺼낸다 ({@link #automation}).
 */
public class EnderHiveBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<EnderHiveBlock> CODEC = simpleCodec(EnderHiveBlock::new);
    /** 꿀 저장량(병 분량)과 선반 칸 수. */
    public static final int MAX = 4;
    /** 병에 안 담긴 꿀. */
    public static final IntegerProperty HONEY = IntegerProperty.create("honey", 0, MAX);
    /** 선반에 걸린 빈 유리병. */
    public static final IntegerProperty BOTTLES = IntegerProperty.create("bottles", 0, MAX);
    /** 선반에 걸린 별빛 꿀 병. 꿀 저장량에도 든다. */
    public static final IntegerProperty FILLED = IntegerProperty.create("filled", 0, MAX);

    public EnderHiveBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(HONEY, 0).setValue(BOTTLES, 0).setValue(FILLED, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HONEY, BOTTLES, FILLED);
    }

    /** 엔드에서만 놓을 수 있다. */
    public static boolean canPlaceIn(Level level) {
        return level.dimension() == Level.END;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (!canPlaceIn(context.getLevel())) {
            Player player = context.getPlayer();
            if (player != null && context.getLevel().isClientSide) {
                player.displayClientMessage(Component.translatable("block.farmerselation.ender_hive.end_only"), true);
            }
            return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    private static HoneyMakingRecipe recipe(Level level) {
        return ModRecipes.first(level, ModRecipes.HONEY_MAKING.get(), r -> true);
    }

    /** 꿀 한 병 분량이 차는 틱. 레시피가 없으면 차지 않으므로, 다시 확인할 때까지의 간격이다. */
    public static int productionTicks(Level level) {
        HoneyMakingRecipe recipe = recipe(level);
        return recipe == null ? HoneyMakingRecipe.DEFAULT_PROCESSING_TIME : recipe.processingTime();
    }

    /** 선반에서 꺼내는 꿀 병 count개. 레시피가 없어졌으면 별빛 꿀. */
    public static ItemStack honeyBottles(Level level, int count) {
        HoneyMakingRecipe recipe = recipe(level);
        return recipe == null ? new ItemStack(ModItems.STARLIGHT_HONEY_BOTTLE.get(), count) : recipe.result().copyWithCount(count);
    }

    /** 담긴 꿀 (병에 담긴 것 포함). */
    public static int stored(BlockState state) {
        return state.getValue(HONEY) + state.getValue(FILLED);
    }

    /** 선반에 걸린 병 (빈 병 + 별빛 꿀 병). */
    public static int hung(BlockState state) {
        return state.getValue(BOTTLES) + state.getValue(FILLED);
    }

    /** 꿀과 빈 병이 같이 있으면 빈 병에 꿀을 담는다. */
    public static BlockState settle(BlockState state) {
        int n = Math.min(state.getValue(HONEY), state.getValue(BOTTLES));
        return n == 0 ? state : state.setValue(HONEY, state.getValue(HONEY) - n)
                .setValue(BOTTLES, state.getValue(BOTTLES) - n)
                .setValue(FILLED, state.getValue(FILLED) + n);
    }

    /** 꿀 한 병 분량이 찬 상태. 다 찼으면 그대로. */
    public static BlockState produce(BlockState state) {
        return stored(state) >= MAX ? state : settle(state.setValue(HONEY, state.getValue(HONEY) + 1));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, productionTicks(level));
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState next = recipe(level) == null ? state : produce(state);
        if (next != state) {
            level.setBlock(pos, next, Block.UPDATE_ALL);
            if (next.getValue(FILLED) > state.getValue(FILLED)) {
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
        level.scheduleTick(pos, this, productionTicks(level));
    }

    /** 유리병을 들고 누르면 선반에 하나 건다. 선반이 차 있으면 빈손처럼 꺼낸다. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.GLASS_BOTTLE) || hung(state) >= MAX) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            BlockState next = settle(state.setValue(BOTTLES, state.getValue(BOTTLES) + 1));
            level.setBlock(pos, next, Block.UPDATE_ALL);
            stack.consume(1, player);
            level.playSound(null, pos, next.getValue(FILLED) > state.getValue(FILLED) ? SoundEvents.BOTTLE_FILL
                    : SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 다 담긴 별빛 꿀을 모두 꺼낸다. 없으면 빈 병을 돌려받는다. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int filled = state.getValue(FILLED);
        int bottles = state.getValue(BOTTLES);
        if (filled == 0 && bottles == 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (filled > 0) {
                ItemHandlerHelper.giveItemToPlayer(player, honeyBottles(level, filled));
                level.setBlock(pos, state.setValue(FILLED, 0), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.GLASS_BOTTLE, bottles));
                level.setBlock(pos, state.setValue(BOTTLES, 0), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.0F);
            }
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 부수면 선반의 병(빈 병, 별빛 꿀)이 떨어진다. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (state.getValue(FILLED) > 0) {
                popResource(level, pos, honeyBottles(level, state.getValue(FILLED)));
            }
            if (state.getValue(BOTTLES) > 0) {
                popResource(level, pos, new ItemStack(Items.GLASS_BOTTLE, state.getValue(BOTTLES)));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /**
     * 호퍼·파이프가 보는 벌통: 0번 칸은 선반의 빈 병(위·옆으로 유리병만 넣는다), 1번 칸은 별빛 꿀 병(아래로만 꺼낸다).
     * 블록 엔티티가 없으므로 매번 블록 상태를 읽고 바꾼다. 손으로 걸고 꺼내는 것과 같은 상태를 바꾸므로 복제나 손실이 없다.
     */
    public static IItemHandler automation(Level level, BlockPos pos, @Nullable Direction side) {
        return AutomationItemHandler.of(new Shelf(level, pos), side, slot -> slot == Shelf.BOTTLE_SLOT,
                slot -> slot == Shelf.HONEY_SLOT);
    }

    private record Shelf(Level level, BlockPos pos) implements IItemHandler {
        static final int BOTTLE_SLOT = 0;
        static final int HONEY_SLOT = 1;

        @Nullable
        private BlockState hive() {
            BlockState state = level.getBlockState(pos);
            return state.getBlock() instanceof EnderHiveBlock ? state : null;
        }

        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            BlockState state = hive();
            if (state == null) {
                return ItemStack.EMPTY;
            }
            return switch (slot) {
                case BOTTLE_SLOT -> state.getValue(BOTTLES) == 0 ? ItemStack.EMPTY
                        : new ItemStack(Items.GLASS_BOTTLE, state.getValue(BOTTLES));
                case HONEY_SLOT -> state.getValue(FILLED) == 0 ? ItemStack.EMPTY
                        : honeyBottles(level, state.getValue(FILLED));
                default -> ItemStack.EMPTY;
            };
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            BlockState state = hive();
            if (state == null || slot != BOTTLE_SLOT || !isItemValid(slot, stack)) {
                return stack;
            }
            int n = Math.min(stack.getCount(), MAX - hung(state));
            if (n <= 0) {
                return stack;
            }
            if (!simulate) {
                BlockState next = settle(state.setValue(BOTTLES, state.getValue(BOTTLES) + n));
                level.setBlock(pos, next, Block.UPDATE_ALL);
                level.playSound(null, pos, next.getValue(FILLED) > state.getValue(FILLED) ? SoundEvents.BOTTLE_FILL
                        : SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
            }
            return stack.copyWithCount(stack.getCount() - n);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            BlockState state = hive();
            if (state == null || slot != HONEY_SLOT) {
                return ItemStack.EMPTY;
            }
            int n = Math.min(amount, state.getValue(FILLED));
            if (n <= 0) {
                return ItemStack.EMPTY;
            }
            if (!simulate) {
                level.setBlock(pos, state.setValue(FILLED, state.getValue(FILLED) - n), Block.UPDATE_ALL);
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
            }
            return honeyBottles(level, n);
        }

        @Override
        public int getSlotLimit(int slot) {
            return MAX;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == BOTTLE_SLOT && stack.is(Items.GLASS_BOTTLE) && stack.getComponentsPatch().isEmpty();
        }
    }

    /** 비교기: 담긴 꿀 0~4병 분량을 0~15로. */
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return stored(state) * 15 / MAX;
    }
}
