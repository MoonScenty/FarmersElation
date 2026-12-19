package me.moonscenty.farmerselation.block;

import net.minecraft.world.ItemInteractionResult;

import net.minecraft.world.InteractionHand;

import me.moonscenty.farmerselation.item.FruitPickerItem;

import javax.annotation.Nullable;

import java.util.List;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 과일나무의 열매 잎. 바닐라 참나무 잎 사이에 섞여 자란다 (설계 문서 4.3: 묘목, 줄기, 잎, 열매 잎).
 * <ul>
 *   <li>AGE 0 잎 → 1 꽃 → 2 덜 익은 열매 → 3 익은 열매. 나무에 달린 잎(PERSISTENT=false)만 무작위 틱에 자란다.
 *       플레이어가 놓은 잎은 장식이라 자라지 않는다.</li>
 *   <li>익은 잎을 우클릭하면 수확 루트 테이블(farmerselation:harvest/&lt;잎 이름&gt;)대로 열매가 떨어지고 AGE 0으로 돌아간다.
 *       수확량과 행운 효과는 그 루트 테이블이 정한다.</li>
 *   <li>뼛가루를 주면 한 단계 자란다.</li>
 *   <li>잎이 썩는 규칙(원목과의 거리), 불, 퇴비는 바닐라 잎과 같다.</li>
 * </ul>
 * 일반 작물처럼 블록 엔티티 없이 블록 상태만 쓴다 (설계 문서 14.4).
 */
public class FruitLeavesBlock extends LeavesBlock implements BonemealableBlock {
    public static final MapCodec<FruitLeavesBlock> CODEC = simpleCodec(FruitLeavesBlock::new);
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    /** 무작위 틱마다 1/GROWTH_CHANCE 확률로 한 단계 자란다. 기본 틱 속도에서 한 단계에 평균 5~6분. */
    public static final int GROWTH_CHANCE = 5;

    private final boolean petals;

    public FruitLeavesBlock(Properties properties) {
        this(properties, false);
    }

    /** @param petals 바닐라 벚나무 잎처럼 아래로 꽃잎 입자를 흩날리는지 (체리나무). */
    public FruitLeavesBlock(Properties properties, boolean petals) {
        super(properties);
        this.petals = petals;
        registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    /** 바닐라 벚나무 잎과 같다: 1/10 확률로, 아래가 막혀 있지 않으면 꽃잎 하나가 떨어진다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (petals && random.nextInt(10) == 0) {
            BlockPos below = pos.below();
            if (!isFaceFull(level.getBlockState(below).getCollisionShape(level, below), Direction.UP)) {
                net.minecraft.util.ParticleUtils.spawnParticleBelow(level, pos, random,
                        net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES);
            }
        }
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE);
    }

    /** 수확 루트 테이블: farmerselation:harvest/&lt;블록 이름&gt;. */
    public ResourceKey<LootTable> harvestLootTable() {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(this);
        return ResourceKey.create(Registries.LOOT_TABLE, FarmersElation.id("harvest/" + id.getPath()));
    }

    private static boolean canGrow(BlockState state) {
        return !state.getValue(PERSISTENT) && state.getValue(AGE) < MAX_AGE;
    }

    /** 이 자리에서 자랄 수 있는지 (엔드 열매 잎은 엔드나 엔드 온실 유리 아래에서만). */
    protected boolean canGrowHere(LevelReader level, BlockPos pos) {
        return true;
    }

    /** 뼛가루가 듣는지 (차원 열매 잎은 그 차원 비료만 듣는다). */
    protected boolean acceptsBonemeal() {
        return true;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return super.isRandomlyTicking(state) || canGrow(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random); // 원목에서 멀어진 잎은 여기서 썩어 없어진다
        if (!level.getBlockState(pos).is(this)) {
            return;
        }
        if (canGrow(state) && canGrowHere(level, pos) && random.nextInt(GROWTH_CHANCE) == 0) {
            level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (state.getValue(AGE) < MAX_AGE) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            harvest(state, serverLevel, pos, player, hit.getDirection());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void harvest(BlockState state, ServerLevel level, BlockPos pos, Player player, Direction face) {
        for (ItemStack stack : pick(state, level, pos, player, player.getMainHandItem())) {
            popResourceFromFace(level, pos, face, stack);
        }
    }

    /** 다 익은 잎이면 거둔 열매(수확 루트 테이블, 도구의 행운 적용)를 돌려주고 잎을 처음 단계로 돌린다. 아니면 빈 목록. */
    public static List<ItemStack> pick(BlockState state, ServerLevel level, BlockPos pos, @Nullable Player player, ItemStack tool) {
        if (!(state.getBlock() instanceof FruitLeavesBlock leaves) || state.getValue(AGE) < MAX_AGE) {
            return List.of();
        }
        List<ItemStack> drops = leaves.rollHarvest(state, level, pos, player, tool);
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
                0.8F + level.random.nextFloat() * 0.4F);
        BlockState picked = state.setValue(AGE, 0);
        level.setBlock(pos, picked, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
        return drops;
    }

    /** 다 익은 잎의 블록 상태. */
    public BlockState ripe() {
        return defaultBlockState().setValue(AGE, MAX_AGE);
    }

    /** 수확 루트 테이블만 굴린다 (블록은 그대로). 묘목 화분의 작은 나무도 이것으로 거둔다. */
    public List<ItemStack> rollHarvest(BlockState state, ServerLevel level, BlockPos pos, @Nullable Player player, ItemStack tool) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, tool)
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.BLOCK);
        return level.getServer().reloadableRegistries().getLootTable(harvestLootTable()).getRandomItems(params);
    }

    /** 과일 수확기를 들고 누르면 잎이 아니라 수확기가 딴다 (둘레를 한꺼번에, 바구니로). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof FruitPickerItem) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return acceptsBonemeal() && canGrow(state) && canGrowHere(level, pos);
    }

    /** 다 자라지 않은 나무 잎이고 이 자리에서 자랄 수 있는지 (차원 비료 판단용). */
    protected boolean canGrowNow(LevelReader level, BlockPos pos, BlockState state) {
        return canGrow(state) && canGrowHere(level, pos);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, Math.min(MAX_AGE, state.getValue(AGE) + 1)), Block.UPDATE_CLIENTS);
    }

    /** 바닐라 잎과 같은 불 붙는 정도. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 60;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 30;
    }
}
