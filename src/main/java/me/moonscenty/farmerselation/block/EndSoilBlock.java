package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModBlocks;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 엔드 토양: 엔드 돌을 괭이로 간 엔드 경작지 (설계 문서 7, 8.2). 규칙은 {@link TilledSoilBlock}.
 * 기운은 에너지(ENERGY 0~7)다. 근처에 {@link #ENERGY_SOURCES} 블록(엔드 막대, 충전된 엔드 에너지 결정)이 있으면
 * 에너지를 받고, 없으면 빠진다. 다 빠지면 엔드 돌로 돌아간다. 엔드 작물({@link #CROPS})이 이 땅을 쓴다.
 * 엔더 진주로 누르면 공허 경작지, 발광석 가루로 누르면 별빛 경작지가 된다 (재료 하나를 쓰고, 새 땅의 기운은 가득 찬 채로 시작한다).
 */
public class EndSoilBlock extends TilledSoilBlock {
    public static final MapCodec<EndSoilBlock> CODEC = simpleCodec(EndSoilBlock::new);
    public static final int MAX_ENERGY = MAX_CHARGE;
    public static final IntegerProperty ENERGY = IntegerProperty.create("energy", 0, MAX_ENERGY);
    /** 에너지를 가득 받은 땅이 내는 빛 (화산 토양과 같다). */
    public static final int ENERGIZED_LIGHT = 3;
    /** 엔드 토양에 에너지를 주는 블록. 엔드 에너지 결정은 충전이 남았을 때만 친다. */
    public static final TagKey<Block> ENERGY_SOURCES = BlockTags.create(FarmersElation.id("energy_sources"));
    /** 엔드 토양에서 자라는 엔드 작물. 바닐라 작물 성장 계산에서 이 땅을 경작지처럼 쳐 준다. */
    public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("end_soil_crops"));
    /** 엔드 작물을 심는 땅. */
    public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("end_soils"));

    public EndSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty charge() {
        return ENERGY;
    }

    @Override
    protected BlockState untilled() {
        return Blocks.END_STONE.defaultBlockState();
    }

    @Override
    protected boolean isNearSource(LevelReader level, BlockPos pos) {
        return isNearEnergy(level, pos);
    }

    @Override
    protected TagKey<Block> crops() {
        return CROPS;
    }

    @Override
    protected boolean tramples() {
        return CommonConfig.endSoilTrampling();
    }

    public static boolean isEnergized(BlockState state) {
        return state.getValue(ENERGY) == MAX_ENERGY;
    }

    /** 근처(가로 4칸, 같은 높이와 한 칸 위)에 에너지원이 있는지. */
    public static boolean isNearEnergy(LevelReader level, BlockPos pos) {
        for (BlockPos p : sourceArea(pos)) {
            if (givesEnergy(level.getBlockState(p))) {
                return true;
            }
        }
        return false;
    }

    /** 에너지원 태그에 든 블록인지. 엔드 에너지 결정은 다 닳으면 에너지를 주지 않는다. */
    public static boolean givesEnergy(BlockState state) {
        if (!state.is(ENERGY_SOURCES)) {
            return false;
        }
        return !(state.getBlock() instanceof EndEnergyCrystalBlock) || EndEnergyCrystalBlock.isCharged(state);
    }

    /** 공허·별빛 경작지로 바꿀 수 있는 땅인지. 비옥한 엔드 토양은 안 된다. */
    protected boolean infusable() {
        return true;
    }

    /** 엔드 토양을 이 재료로 누르면 바뀌는 경작지. 없으면 null. */
    @Nullable
    public static BlockState infused(ItemStack stack) {
        if (stack.is(Items.ENDER_PEARL)) {
            return ModBlocks.VOID_FARMLAND.get().defaultBlockState().setValue(EndFarmlandBlock.Void.VOID, MAX_CHARGE);
        }
        if (stack.is(Items.GLOWSTONE_DUST)) {
            return ModBlocks.STARLIGHT_FARMLAND.get().defaultBlockState()
                    .setValue(EndFarmlandBlock.Starlight.STARLIGHT, MAX_CHARGE);
        }
        return null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        BlockState farmland = infusable() ? infused(stack) : null;
        if (farmland == null) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, farmland);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 괭이로 엔드 돌을 갈면 엔드 토양, 비옥한 엔드 돌을 갈면 비옥한 엔드 토양이 된다. */
    public static void tillEndStone(BlockEvent.BlockToolModificationEvent event) {
        till(event, Blocks.END_STONE, ModBlocks.END_SOIL.get().defaultBlockState());
        till(event, ModBlocks.RICH_END_STONE.get(), ModBlocks.RICH_END_SOIL.get().defaultBlockState());
    }
}
