package me.moonscenty.farmerselation.block;

import java.util.List;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.SaplingPotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 묘목 화분 (설계 문서 9장). 과일나무 묘목을 심으면 화분 안에서 작은 나무가 되어 열매를 거듭 맺는다. 나무를 세울 자리가 없는 실내용이다.
 * <ul>
 *   <li>과일나무 묘목(열매 잎이 있는 나무)을 들고 우클릭: 심는다. {@link #STAGE} 1 묘목 → 2 잎 → 3 꽃 → 4 덜 익은 열매 → 5 익은 열매.</li>
 *   <li>익으면 우클릭으로 딴다. 그 나무 열매 잎 하나의 수확 루트 테이블을 그대로 쓰고 2단계로 돌아간다.</li>
 *   <li>웅크리고 빈손 우클릭: 묘목을 도로 뺀다.</li>
 *   <li>밝기 {@link #MIN_LIGHT} 이상이면 자라고, 묘목이 나무가 될 때는 위 칸이 비어야 한다. 뼛가루가 듣는다.
 *       엔드 과일나무는 빛 대신 엔드(또는 엔드 온실 유리)가 필요하고 공허·별빛 비료만 듣는다.</li>
 * </ul>
 * 심은 묘목은 {@link SaplingPotBlockEntity}가 기억하고, 나무는 렌더러가 그린다.
 */
public class SaplingPotBlock extends Block implements EntityBlock, BonemealableBlock, DimensionFertilizable {
    public static final MapCodec<SaplingPotBlock> CODEC = simpleCodec(SaplingPotBlock::new);
    /** 0 빈 화분, 1 묘목, 2~5 작은 나무 (열매 잎의 AGE + 2). */
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);
    public static final int SAPLING = 1;
    public static final int TREE = 2;
    public static final int RIPE = TREE + FruitLeavesBlock.MAX_AGE;
    public static final int MIN_LIGHT = 9;
    /** 묘목이 나무가 될 확률은 무작위 틱마다 1/7 (바닐라 묘목과 같다). 열매는 열매 잎과 같은 빠르기로 익는다. */
    public static final int SAPLING_CHANCE = 7;
    private static final float SAPLING_BONEMEAL_CHANCE = 0.45F;

    public static final String DARK_KEY = "jade." + FarmersElation.MOD_ID + ".sapling_pot.dark";
    public static final String NO_ROOM_KEY = "jade." + FarmersElation.MOD_ID + ".sapling_pot.no_room";

    private static final VoxelShape POT = Shapes.or(Block.box(4, 0, 4, 12, 6, 12), Block.box(3, 6, 3, 13, 9, 13));
    private static final VoxelShape PLANTED = Shapes.or(POT, Block.box(5, 9, 5, 11, 16, 11));

    public SaplingPotBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    /** 이 묘목 나무의 열매 잎. 이름으로 잇는다 (apple_sapling → apple_leaves). 열매 나무 묘목이 아니면 null. */
    @Nullable
    public static FruitLeavesBlock leavesOf(Block sapling) {
        if (!(sapling instanceof SaplingBlock)) {
            return null;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(sapling);
        if (!id.getPath().endsWith("_sapling")) {
            return null;
        }
        return BuiltInRegistries.BLOCK.get(id.withPath(path -> path.substring(0, path.length() - "sapling".length()) + "leaves"))
                instanceof FruitLeavesBlock leaves ? leaves : null;
    }

    @Nullable
    private static FruitLeavesBlock leavesAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SaplingPotBlockEntity pot ? pot.getLeaves() : null;
    }

    @Override
    protected MapCodec<? extends SaplingPotBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(STAGE) == 0 ? POT : PLANTED;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return POT;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SaplingPotBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(STAGE) != 0 || leavesOf(Block.byItem(stack.getItem())) == null
                || !(level.getBlockEntity(pos) instanceof SaplingPotBlockEntity pot)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            pot.setSapling(Block.byItem(stack.getItem()));
            level.setBlock(pos, state.setValue(STAGE, SAPLING), Block.UPDATE_ALL);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 0.9F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        int stage = state.getValue(STAGE);
        boolean takeOut = stage > 0 && player.isSecondaryUseActive() && player.getMainHandItem().isEmpty();
        if (!takeOut && stage < RIPE || !(level.getBlockEntity(pos) instanceof SaplingPotBlockEntity pot)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            if (takeOut) {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(pot.getSapling()));
                pot.setSapling(null);
                level.setBlock(pos, state.setValue(STAGE, 0), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.9F);
            } else {
                harvest(state, server, pos, player, player.getMainHandItem()).forEach(fruit -> popResource(level, pos.above(), fruit));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 익은 열매를 거둬 돌려주고 나무를 잎만 있는 단계로 돌린다. 익지 않았으면 빈 목록. */
    public static List<ItemStack> harvest(BlockState state, ServerLevel level, BlockPos pos, @Nullable Player player, ItemStack tool) {
        FruitLeavesBlock leaves = leavesAt(level, pos);
        if (leaves == null || state.getValue(STAGE) < RIPE) {
            return List.of();
        }
        List<ItemStack> fruit = leaves.rollHarvest(leaves.ripe(), level, pos, player, tool);
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
                0.8F + level.random.nextFloat() * 0.4F);
        level.setBlock(pos, state.setValue(STAGE, TREE), Block.UPDATE_ALL);
        return fruit;
    }

    /** 지금 자라지 못하는 까닭. 자랄 수 있거나, 비었거나, 다 익었으면 null. */
    @Nullable
    public static Component problem(LevelReader level, BlockPos pos, BlockState state) {
        int stage = state.getValue(STAGE);
        FruitLeavesBlock leaves = leavesAt(level, pos);
        if (leaves == null || stage == 0 || stage >= RIPE) {
            return null;
        }
        if (stage == SAPLING && !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
            return Component.translatable(NO_ROOM_KEY);
        }
        if (leaves instanceof EndFruitLeavesBlock) {
            return GrowthConditions.greenhouseProblem(Greenhouse.Climate.END, level, pos);
        }
        return level.getRawBrightness(pos, 0) < MIN_LIGHT ? Component.translatable(DARK_KEY) : null;
    }

    private static boolean canGrow(LevelReader level, BlockPos pos, BlockState state) {
        int stage = state.getValue(STAGE);
        return stage > 0 && stage < RIPE && leavesAt(level, pos) != null && problem(level, pos, state) == null;
    }

    private static void grow(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(STAGE, Math.min(RIPE, state.getValue(STAGE) + 1)), Block.UPDATE_ALL);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(STAGE) > 0 && state.getValue(STAGE) < RIPE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int chance = state.getValue(STAGE) == SAPLING ? SAPLING_CHANCE : FruitLeavesBlock.GROWTH_CHANCE;
        if (random.nextInt(chance) == 0 && canGrow(level, pos, state)) {
            grow(level, pos, state);
        }
    }

    // 뼛가루: 오버월드 과일나무.
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return canGrow(level, pos, state) && !(leavesAt(level, pos) instanceof EndFruitLeavesBlock);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return state.getValue(STAGE) != SAPLING || random.nextFloat() < SAPLING_BONEMEAL_CHANCE;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        grow(level, pos, state);
    }

    // 공허·별빛 비료: 엔드 과일나무.
    @Override
    public Greenhouse.Climate climate() {
        return Greenhouse.Climate.END;
    }

    @Override
    public boolean canFertilize(LevelReader level, BlockPos pos, BlockState state) {
        return canGrow(level, pos, state) && leavesAt(level, pos) instanceof EndFruitLeavesBlock;
    }

    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        grow(level, pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof SaplingPotBlockEntity pot && pot.getSapling() != null) {
                popResource(level, pos, new ItemStack(pot.getSapling()));
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** 비교기: 단계마다 3, 다 익으면 15. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(STAGE) * 3;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
