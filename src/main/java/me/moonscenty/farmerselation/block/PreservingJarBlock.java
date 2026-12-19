package me.moonscenty.farmerselation.block;

import java.util.Locale;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.PreservingJarBlockEntity;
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
import java.util.function.Supplier;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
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
 * 보존용 항아리 (유리 저장병). 빈 병에 과일 4개와 설탕 하나를 넣으면 천 뚜껑이 덮여 하루 뒤 잼이 되고,
 * 유리병을 들고 우클릭해 한 번씩 떠낸다. 빈손 우클릭은 떠 둔 잼이나 익기 전 재료를 꺼낸다.
 */
public class PreservingJarBlock extends BaseEntityBlock {
    public static final MapCodec<PreservingJarBlock> CODEC = simpleCodec(PreservingJarBlock::new);
    public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);

    /** 모델 모양 그대로: 유리 몸통과 목 (뚜껑 높이까지). */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3, 0, 3, 13, 9.5, 13),
            Block.box(4, 9.5, 4, 12, 11.5, 12));

    /** 병 모습: 빈 병, 잼마다 익는 중(_raw)과 다 된 것 (모델 이름 preserving_jar_ 뒤에 쓴다). */
    public enum Contents implements StringRepresentable {
        EMPTY(null),
        STRAWBERRY_JAM_RAW(ModItems.STRAWBERRY_JAM), STRAWBERRY_JAM(ModItems.STRAWBERRY_JAM),
        CHERRY_JAM_RAW(ModItems.CHERRY_JAM), CHERRY_JAM(ModItems.CHERRY_JAM),
        PEACH_JAM_RAW(ModItems.PEACH_JAM), PEACH_JAM(ModItems.PEACH_JAM),
        PLUM_JAM_RAW(ModItems.PLUM_JAM), PLUM_JAM(ModItems.PLUM_JAM),
        GRAPE_JAM_RAW(ModItems.GRAPE_JAM), GRAPE_JAM(ModItems.GRAPE_JAM),
        BLUEBERRY_JAM_RAW(ModItems.BLUEBERRY_JAM), BLUEBERRY_JAM(ModItems.BLUEBERRY_JAM),
        RASPBERRY_JAM_RAW(ModItems.RASPBERRY_JAM), RASPBERRY_JAM(ModItems.RASPBERRY_JAM),
        BLACKBERRY_JAM_RAW(ModItems.BLACKBERRY_JAM), BLACKBERRY_JAM(ModItems.BLACKBERRY_JAM),
        CRANBERRY_JAM_RAW(ModItems.CRANBERRY_JAM), CRANBERRY_JAM(ModItems.CRANBERRY_JAM),
        ORANGE_MARMALADE_RAW(ModItems.ORANGE_MARMALADE), ORANGE_MARMALADE(ModItems.ORANGE_MARMALADE),
        LEMON_CHEONG_RAW(ModItems.LEMON_CHEONG), LEMON_CHEONG(ModItems.LEMON_CHEONG);

        @Nullable
        private final Supplier<? extends Item> jam;

        Contents(@Nullable Supplier<? extends Item> jam) {
            this.jam = jam;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public boolean isRaw() {
            return name().endsWith("_RAW");
        }

        /** 잼에 맞는 모습. 따로 그리지 않은 잼(다른 모드 레시피)은 딸기잼 모습이다. */
        public static Contents of(ItemStack jam, boolean raw) {
            for (Contents contents : values()) {
                if (contents.jam != null && contents.isRaw() == raw && jam.is(contents.jam.get())) {
                    return contents;
                }
            }
            return raw ? STRAWBERRY_JAM_RAW : STRAWBERRY_JAM;
        }
    }

    public PreservingJarBlock(Properties properties) {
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
        return new PreservingJarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.PRESERVING_JAR.get(), PreservingJarBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PreservingJarBlockEntity jar)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (jar.getServings() == 0) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, jar.scoop()));
                level.playSound(null, pos, SoundEvents.HONEY_DRINK, SoundSource.BLOCKS, 0.6F, 1.2F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!stack.is(Items.SUGAR) && !jar.isPreservable(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack left = jar.insert(player.getAbilities().instabuild ? stack.copy() : stack);
            if (left.getCount() == stack.getCount()) {
                // 잼이 남았거나, 다른 과일이거나, 가득 찼다.
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, left);
            }
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        // 빈손일 때만 꺼낸다 (다른 물건을 들고 누르면 이리로도 온다).
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof PreservingJarBlockEntity jar)
                || jar.takeOutPreview().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, jar.takeOut());
            level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PreservingJarBlockEntity jar) {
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
