package me.moonscenty.farmerselation.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FarmBlock;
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
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 포도 덩굴 (설계 문서 5.2). 포도가 감긴 지지대로, 지지대처럼 이웃 지지대·덩굴과 가로대로 이어진다.
 * <ul>
 *   <li>심기: 흙·경작지 바로 위 지지대를 포도로 우클릭하면 그 품종 덩굴(뿌리, DISTANCE 0)이 된다.
 *       삽목으로 심으면 한 단계 자란 덩굴(AGE 1)로 시작한다.</li>
 *   <li>차원 품종(네더·엔드): 흙 대신 그 품종의 땅(진홍포도는 나일리움, 영혼포도는 영혼 모래·흙,
 *       공허포도는 엔드 돌) 위 지지대에 심고, 빛 조건 없이 자란다.</li>
 *   <li>자라기: 밝은 곳(빛 9 이상)에서 무작위 틱마다 AGE 0 새순 → 1 기둥을 덮음 → 2 가로대까지 잎 → 3 송이.
 *       뼛가루로 한 단계씩 키울 수 있다.</li>
 *   <li>뻗기: AGE 2 이상이면 이어진 이웃 지지대나 바로 위 지지대로 같은 품종 새순을 낸다.
 *       새 덩굴의 DISTANCE는 하나씩 늘고, {@link #MAX_DISTANCE}에서 멈춘다 (덩굴 길이 제한).</li>
 *   <li>철제 지지대의 덩굴({@link #IRON}): 불과 용암에 타지 않고 폭발을 더 견딘다. 철제에서 바로 위 철제로 뻗을 때는
 *       DISTANCE가 늘지 않아, 높은 시렁도 뿌리 하나로 올리고 나서 옆으로 네 칸을 뻗는다.</li>
 *   <li>수확: 익은 덩굴(AGE 3)을 우클릭하면 수확 루트 테이블(farmerselation:harvest/&lt;덩굴 이름&gt;)대로
 *       포도가 떨어지고 AGE 2로 돌아간다. 덩굴은 남는다. 포도 수확 가위로 거두면 포도가 하나 더 나오고
 *       1/4 확률로 그 품종 삽목이 나온다.</li>
 *   <li>부수기: 지지대와 (익었으면) 포도가 떨어진다.</li>
 * </ul>
 * 모양은 지지대 멀티파트 위에 덩굴 조각(models/block/grape_vine_*)과 품종별 송이 모델을 덧붙인다.
 */
public class GrapeVineBlock extends GrapeTrellisBlock implements BonemealableBlock, DimensionFertilizable {
    public static final MapCodec<GrapeVineBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("grape").forGetter(block -> block.getGrape().asItem()),
            TagKey.codec(Registries.BLOCK).optionalFieldOf("dimension_soil")
                    .forGetter(block -> Optional.ofNullable(block.dimensionSoil)),
            propertiesCodec()).apply(instance, (grape, soil, properties) ->
                    new GrapeVineBlock(() -> grape, soil.orElse(null), properties)));

    public static final int MAX_AGE = 3;
    /** 이 단계부터 가로대에 잎이 퍼지고 이웃 지지대로 뻗는다. */
    public static final int SPREAD_AGE = 2;
    public static final int MAX_DISTANCE = 4;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 0, MAX_DISTANCE);
    /** 철제 지지대에 감긴 덩굴. 부수면 철제 지지대가 나온다. */
    public static final BooleanProperty IRON = BooleanProperty.create("iron");
    /** 철제 지지대와 그 덩굴의 폭발 저항 (철창과 같다). */
    public static final float IRON_EXPLOSION_RESISTANCE = 6.0F;
    /** 무작위 틱마다 1/이 값 확률로 한 단계 자란다 (밀보다 조금 느리다). */
    private static final int GROWTH_CHANCE = 6;
    /** 무작위 틱마다 1/이 값 확률로 이웃 지지대로 뻗는다. */
    private static final int SPREAD_CHANCE = 8;
    private static final int MIN_LIGHT = 9;

    private final Supplier<? extends ItemLike> grape;
    /** 엔드 품종(공허포도)이 뿌리내리는 땅. 기본은 엔드 돌, 데이터팩으로 늘릴 수 있다. */
    public static final TagKey<Block> END_SOIL = BlockTags.create(FarmersElation.id("end_grape_soil"));

    /**
     * 차원 품종(네더·엔드)이 뿌리내리는 땅 (진홍포도는 나일리움, 영혼포도는 영혼 모래·흙, 공허포도는 엔드 돌).
     * 오버월드 품종은 null. 차원 품종은 어두운 네더·엔드에서도 자라고 불에 타지 않으며, 잎·덩굴도 자기 그림을 쓴다.
     */
    @Nullable
    private final TagKey<Block> dimensionSoil;

    public GrapeVineBlock(Supplier<? extends ItemLike> grape, Properties properties) {
        this(grape, null, properties);
    }

    public GrapeVineBlock(Supplier<? extends ItemLike> grape, @Nullable TagKey<Block> dimensionSoil, Properties properties) {
        super(properties);
        this.grape = grape;
        this.dimensionSoil = dimensionSoil;
        registerDefaultState(defaultBlockState().setValue(AGE, 0).setValue(DISTANCE, 0).setValue(IRON, false));
    }

    @Override
    protected MapCodec<? extends CrossCollisionBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE, DISTANCE, IRON);
    }

    public ItemLike getGrape() {
        return grape.get();
    }

    public boolean isDimensional() {
        return dimensionSoil != null;
    }

    /** 이 포도(또는 그 품종 삽목)를 심으면 나는 덩굴. 포도나 품종 있는 삽목이 아니면 null. */
    public static GrapeVineBlock forGrape(ItemStack stack) {
        Item grape = stack.is(ModItems.GRAPE_CUTTING.get()) ? stack.get(ModDataComponents.GRAPE.get()) : stack.getItem();
        if (grape == null) {
            return null;
        }
        for (var vine : ModBlocks.GRAPE_VINES) {
            if (vine.get().getGrape().asItem() == grape) {
                return vine.get();
            }
        }
        return null;
    }

    /** 심은 덩굴이 시작하는 단계: 삽목은 기둥을 덮은 AGE 1, 포도알은 새순 AGE 0. */
    public static int plantedAge(ItemStack stack) {
        return stack.is(ModItems.GRAPE_CUTTING.get()) ? 1 : 0;
    }

    /**
     * 뿌리를 내릴 수 있는 땅. 오버월드 품종은 흙 종류(흙, 잔디, 거친 흙, FD 비옥한 흙 등)와 경작지,
     * 차원 품종은 그 품종의 땅 태그.
     */
    public boolean canRootOn(BlockState soil) {
        return dimensionSoil != null ? soil.is(dimensionSoil) : soil.is(BlockTags.DIRT) || soil.getBlock() instanceof FarmBlock;
    }

    /** 차원 품종의 고향 차원 (엔드 돌에 뿌리내리면 엔드, 나머지 차원 품종은 네더). 오버월드 품종은 null. */
    @Nullable
    @Override
    public Greenhouse.Climate climate() {
        if (dimensionSoil == null) {
            return null;
        }
        return dimensionSoil.equals(END_SOIL) ? Greenhouse.Climate.END : Greenhouse.Climate.NETHER;
    }

    /** 영혼포도(영혼 모래·영혼 흙에 뿌리내린다)는 영혼 계열이라 영혼 비료가 듣는다. */
    @Override
    public boolean soulCrop() {
        return BlockTags.SOUL_FIRE_BASE_BLOCKS.equals(dimensionSoil);
    }

    /** 차원 품종은 고향 차원이거나 그 차원의 온실 유리 아래에서만 자라고 뻗는다 ({@link Greenhouse}). */
    public boolean canGrowHere(BlockGetter level, BlockPos pos) {
        Greenhouse.Climate climate = climate();
        return climate == null || Greenhouse.allowsGrowth(climate, level, pos);
    }

    /** 자라는 데 필요한 밝기. 차원 품종은 빛이 없어도 자란다. */
    public int minLight() {
        return isDimensional() ? 0 : MIN_LIGHT;
    }

    /** 지지대 상태(가로대 방향, 철제인지)를 그대로 두고 이 덩굴의 새순으로 바꾼 상태. */
    public BlockState fromTrellis(BlockState trellis, int distance) {
        return defaultBlockState()
                .setValue(NORTH, trellis.getValue(NORTH)).setValue(EAST, trellis.getValue(EAST))
                .setValue(SOUTH, trellis.getValue(SOUTH)).setValue(WEST, trellis.getValue(WEST))
                .setValue(IRON, trellis.is(ModBlocks.IRON_TRELLIS.get()))
                .setValue(DISTANCE, distance);
    }

    /** 수확 루트 테이블: farmerselation:harvest/&lt;블록 이름&gt;. */
    public ResourceKey<LootTable> harvestLootTable() {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(this);
        return ResourceKey.create(Registries.LOOT_TABLE, FarmersElation.id("harvest/" + id.getPath()));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(WATERLOGGED)
                && (state.getValue(AGE) < MAX_AGE || state.getValue(DISTANCE) < MAX_DISTANCE || state.getValue(IRON));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowHere(level, pos)) {
            return;
        }
        int age = state.getValue(AGE);
        if (age < MAX_AGE && level.getRawBrightness(pos, 0) >= minLight()
                && CommonHooks.canCropGrow(level, pos, state, random.nextInt(GROWTH_CHANCE) == 0)) {
            level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
        if (age >= SPREAD_AGE && random.nextInt(SPREAD_CHANCE) == 0) {
            spread(state, level, pos, random);
        }
    }

    /** 이어진 이웃 지지대 하나 또는 바로 위 지지대로 새순을 낸다. 빈 지지대가 없거나 길이 끝이면 아무 일도 없다 (철제에서 위 철제로는 길이와 상관없이 오른다). */
    public boolean spread(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int distance = state.getValue(DISTANCE);
        boolean climbsIron = state.getValue(IRON) && level.getBlockState(pos.above()).is(ModBlocks.IRON_TRELLIS.get());
        List<BlockPos> targets = new ArrayList<>();
        if (distance < MAX_DISTANCE) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (state.getValue(PROPERTY_BY_DIRECTION.get(direction))) {
                    targets.add(pos.relative(direction));
                }
            }
        }
        if (distance < MAX_DISTANCE || climbsIron) {
            targets.add(pos.above());
        }
        targets.removeIf(target -> !isBareTrellis(level.getBlockState(target)));
        if (targets.isEmpty()) {
            return false;
        }
        BlockPos target = targets.get(random.nextInt(targets.size()));
        int reached = climbsIron && target.equals(pos.above()) ? distance : distance + 1;
        level.setBlock(target, fromTrellis(level.getBlockState(target), reached), Block.UPDATE_ALL);
        return true;
    }

    private static boolean isBareTrellis(BlockState state) {
        return (state.is(ModBlocks.GRAPE_TRELLIS.get()) || state.is(ModBlocks.IRON_TRELLIS.get())) && !state.getValue(WATERLOGGED);
    }

    /**
     * 포도 수확 가위로 익은 덩굴을 거두면 가위를 도구로 쳐서 수확한다 (수확 루트 테이블이 포도 하나를 더 주고 가끔 삽목을 준다).
     * 가위는 한 번 쓸 때마다 닳는다. 덩굴에는 다시 심지 않는다. 그 밖에는 뼛가루는 뼛가루대로 쓰고,
     * 나머지는 빈손 우클릭(손 수확)으로 넘긴다.
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.PRUNING_SHEARS.get()) || state.getValue(AGE) < MAX_AGE) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel serverLevel) {
            harvest(state, serverLevel, pos, player, stack, hit.getDirection());
            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.6F, 1.4F);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (state.getValue(AGE) < MAX_AGE) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            harvest(state, serverLevel, pos, player, ItemStack.EMPTY, hit.getDirection());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** @param tool 수확 루트 테이블이 보는 도구 (가위로 거두면 가위, 손으로 따면 빈 스택) */
    private void harvest(BlockState state, ServerLevel level, BlockPos pos, Player player, ItemStack tool,
                         Direction face) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, tool)
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.BLOCK);
        for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(harvestLootTable())
                .getRandomItems(params)) {
            popResourceFromFace(level, pos, face, stack);
        }
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
                0.8F + level.random.nextFloat() * 0.4F);
        BlockState picked = state.setValue(AGE, SPREAD_AGE);
        level.setBlock(pos, picked, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        // 차원 품종은 뼛가루 대신 고향 차원의 비료로 키운다.
        return state.getValue(AGE) < MAX_AGE && !isDimensional();
    }

    @Override
    public boolean canFertilize(LevelReader level, BlockPos pos, BlockState state) {
        return isDimensional() && state.getValue(AGE) < MAX_AGE && canGrowHere(level, pos);
    }

    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        performBonemeal(level, random, pos, state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, Math.min(MAX_AGE, state.getValue(AGE) + 1)), Block.UPDATE_CLIENTS);
    }

    /** 덩굴을 가운데 버튼으로 집으면 그 품종 포도. */
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(getGrape());
    }

    /** 바닐라 덩굴과 같은 불 붙는 정도. 차원 품종은 진홍빛 자루처럼, 철제 지지대의 덩굴은 지지대처럼 타지 않는다. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return isDimensional() || state.getValue(IRON) ? 0 : 100;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return isDimensional() || state.getValue(IRON) ? 0 : 15;
    }

    @Override
    public boolean ignitedByLava(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return !state.getValue(IRON) && super.ignitedByLava(state, level, pos, direction);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return state.getValue(IRON) ? IRON_EXPLOSION_RESISTANCE : super.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return state.getValue(IRON) ? SoundType.METAL : super.getSoundType(state, level, pos, entity);
    }
}
