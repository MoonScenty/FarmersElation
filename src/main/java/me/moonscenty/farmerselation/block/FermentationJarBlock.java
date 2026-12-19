package me.moonscenty.farmerselation.block;

import java.util.Locale;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 발효 항아리 (설계 문서 3장, 옹기). 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>버무린 배추·무, 피클용 오이, 메주, 고추장 반죽, 설탕에 재운 매실을 들고 우클릭: 항아리에 넣고 뚜껑을 덮는다 (한 가지만 16개까지).</li>
 *   <li>다 익으면 뚜껑이 열려 김치·깍두기·피클·된장·고추장·매실청이 보인다. 빈손 우클릭으로 모두 꺼낸다.</li>
 *   <li>익는 중에 빈손 우클릭: 넣은 재료를 도로 꺼낸다.</li>
 *   <li>호퍼로 위·옆에서 넣고, 아래로 다 익은 것을 꺼낸다.</li>
 * </ul>
 * 익는 동작은 {@link FermentationJarBlockEntity}.
 */
public class FermentationJarBlock extends BaseEntityBlock {
    public static final MapCodec<FermentationJarBlock> CODEC = simpleCodec(FermentationJarBlock::new);
    public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);

    /** 모델 모양 그대로: 굽, 불룩한 몸, 어깨, 입 (뚜껑 높이까지). */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3, 0, 3, 13, 4, 13),
            Block.box(2, 4, 2, 14, 10, 14),
            Block.box(3, 10, 3, 13, 12, 13),
            Block.box(4, 12, 4, 12, 14, 12));

    /** 항아리 모습: 비었음, 뚜껑 덮고 익는 중, 김치, 깍두기, 피클, 된장, 고추장, 매실청 (모델 이름에 쓴다). */
    public enum Contents implements StringRepresentable {
        EMPTY, FERMENTING, KIMCHI, KKAKDUGI, PICKLE, DOENJANG, GOCHUJANG, GREEN_PLUM_SYRUP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** 다 익은 것이 있으면 그 모습(따로 그린 것이 아니면 김치), 재료만 있으면 익는 중. */
        public static Contents of(ItemStack input, ItemStack output) {
            if (!output.isEmpty()) {
                if (output.is(ModItems.KKAKDUGI.get())) {
                    return KKAKDUGI;
                }
                if (output.is(ModItems.PICKLE.get())) {
                    return PICKLE;
                }
                if (output.is(ModItems.DOENJANG.get())) {
                    return DOENJANG;
                }
                if (output.is(ModItems.GREEN_PLUM_SYRUP.get())) {
                    return GREEN_PLUM_SYRUP;
                }
                return output.is(ModItems.GOCHUJANG.get()) ? GOCHUJANG : KIMCHI;
            }
            return input.isEmpty() ? EMPTY : FERMENTING;
        }
    }

    public FermentationJarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CONTENTS, Contents.EMPTY));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONTENTS);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FermentationJarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.FERMENTATION_JAR.get(), FermentationJarBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FermentationJarBlockEntity jar) || !jar.isFermentable(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack left = jar.insert(player.getAbilities().instabuild ? stack.copy() : stack);
            if (left.getCount() == stack.getCount()) {
                // 다 익은 것이 남았거나, 다른 재료이거나, 가득 찼다.
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, left);
            }
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        // 빈손일 때만 꺼낸다 (다른 물건을 들고 누르면 이리로도 온다).
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof FermentationJarBlockEntity jar)
                || (jar.getInput().isEmpty() && jar.getOutput().isEmpty())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, jar.takeOut());
            level.playSound(null, pos, SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FermentationJarBlockEntity jar) {
            for (ItemStack stack : jar.getDrops()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
