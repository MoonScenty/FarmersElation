package me.moonscenty.farmerselation.block.entity;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.block.FertilizerSpreaderBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 비료 살포기 (설계 문서 9장): 통에 든 비료를 {@link #INTERVAL}틱마다 둘레(가로세로 {@link #RADIUS}칸, 위아래 한 칸)의
 * 작물 하나에 한 번씩 뿌린다. 그 작물에 듣는 비료일 때만 뿌리고 하나를 쓴다.
 * <ul>
 *   <li>뼛가루: 일반 작물·묘목·포도 덩굴 (뼛가루가 드는 것만. 풀·꽃은 건드리지 않는다).</li>
 *   <li>마그마 비료·공허 비료: 그 차원의 작물 ({@link DimensionFertilizerItem#fertilize}와 같은 규칙).</li>
 * </ul>
 * 통에는 한 가지 비료만 {@link #CAPACITY}개까지 든다. 레드스톤 신호를 받으면 멈춘다.
 */
public class FertilizerSpreaderBlockEntity extends BlockEntity {
    public static final int CAPACITY = 64;
    /** 뿌리는 간격 (2초). */
    public static final int INTERVAL = 40;
    /** 가운데에서 바깥까지 칸 수 (9×9). */
    public static final int RADIUS = 4;

    private final ItemStackHandler contents = new FixedItemHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return CAPACITY;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            ItemStack inside = getStackInSlot(0);
            return isFertilizer(stack) && (inside.isEmpty() || ItemStack.isSameItemSameComponents(inside, stack));
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };
    private int cooldown;

    public FertilizerSpreaderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERTILIZER_SPREADER.get(), pos, state);
    }

    public static boolean isFertilizer(ItemStack stack) {
        return stack.is(Items.BONE_MEAL) || stack.getItem() instanceof DimensionFertilizerItem;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FertilizerSpreaderBlockEntity spreader) {
        if (level.hasNeighborSignal(pos) || spreader.contents.getStackInSlot(0).isEmpty()) {
            spreader.cooldown = 0;
            return;
        }
        if (++spreader.cooldown >= INTERVAL) {
            spreader.cooldown = 0;
            spreader.spread((ServerLevel) level, level.random);
        }
    }

    /** 둘레에서 이 비료가 듣는 작물 하나를 골라 뿌린다. 뿌렸으면 true. */
    public boolean spread(ServerLevel level, RandomSource random) {
        ItemStack fertilizer = contents.getStackInSlot(0);
        if (fertilizer.isEmpty()) {
            return false;
        }
        List<BlockPos> targets = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-RADIUS, -1, -RADIUS), worldPosition.offset(RADIUS, 1, RADIUS))) {
            if (accepts(level, pos.immutable(), fertilizer)) {
                targets.add(pos.immutable());
            }
        }
        if (targets.isEmpty()) {
            return false;
        }
        BlockPos target = targets.get(random.nextInt(targets.size()));
        ItemStack one = fertilizer.copyWithCount(1);
        if (one.getItem() instanceof DimensionFertilizerItem) {
            DimensionFertilizerItem.fertilize(one, level, target);
        } else {
            BlockState state = level.getBlockState(target);
            BonemealableBlock crop = (BonemealableBlock) state.getBlock();
            if (crop.isBonemealSuccess(level, random, target, state)) {
                crop.performBonemeal(level, random, target, state);
            }
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, target, 15);
        }
        contents.extractItem(0, 1, false);
        return true;
    }

    /** 이 칸의 작물에 이 비료가 듣는지. 비료 주머니도 같은 규칙을 쓴다. */
    public static boolean accepts(Level level, BlockPos pos, ItemStack fertilizer) {
        BlockState state = level.getBlockState(pos);
        if (fertilizer.getItem() instanceof DimensionFertilizerItem) {
            // 실제로 쓰지 않고 들을지만 본다 (클라이언트 쪽 판정과 같은 길).
            return state.getBlock() instanceof me.moonscenty.farmerselation.block.DimensionFertilizable crop
                    && ((DimensionFertilizerItem) fertilizer.getItem()).suits(crop)
                    && crop.canFertilize(level, pos, state);
        }
        return state.getBlock() instanceof BonemealableBlock crop
                && (state.is(BlockTags.CROPS) || state.is(BlockTags.SAPLINGS) || state.getBlock() instanceof GrapeVineBlock
                        || state.getBlock() instanceof me.moonscenty.farmerselation.block.SaplingPotBlock)
                && crop.isValidBonemealTarget(level, pos, state);
    }

    /** 우클릭으로 넣기: 넣을 수 있는 만큼 넣고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return contents.insertItem(0, stack, false);
    }

    /** 빈손 우클릭: 든 비료를 모두 꺼낸다. */
    public ItemStack takeAll() {
        return contents.extractItem(0, CAPACITY, false);
    }

    public ItemStack getContents() {
        return contents.getStackInSlot(0);
    }

    public IItemHandler getInventory() {
        return contents;
    }

    /** 통에 든 양을 블록 모양(비료 종류와 3단계 높이)에 맞춘다. */
    private void changed() {
        setChanged();
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        BlockState shown = FertilizerSpreaderBlock.withContents(state, contents.getStackInSlot(0));
        if (shown != state) {
            level.setBlock(worldPosition, shown, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("contents", contents.serializeNBT(registries));
        tag.putInt("cooldown", cooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contents.deserializeNBT(registries, tag.getCompound("contents"));
        cooldown = tag.getInt("cooldown");
    }
}
