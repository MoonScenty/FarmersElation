package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.recipe.PastaMakingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 제면기 안: 넣은 반죽(칸 {@link #INPUT})과 나온 면(칸 {@link #OUTPUT}).
 * 빈손으로 손잡이를 돌릴 때마다({@link #crank()}) 끼운 칼날에 맞는 레시피가 진행되고,
 * 레시피의 cranks번을 돌리면 반죽 하나가 면이 되어 앞 받이에 쌓인다. 칼날을 바꾸면 돌린 횟수가 처음으로 돌아간다.
 * 렌더러가 손잡이를 돌리고 받이에 면을 보이므로 클라이언트에 내용물을 보낸다.
 */
public class PastaMakerBlockEntity extends BlockEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final int MAX_INPUT = 16;
    /** 손잡이가 한 바퀴 도는 틱 수. */
    public static final int TURN_TICKS = 10;

    private final ItemStackHandler inventory = new FixedItemHandler(2) {
        @Override
        public int getSlotLimit(int slot) {
            return slot == INPUT ? MAX_INPUT : 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && isDough(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT && getStackInSlot(INPUT).isEmpty()) {
                cranks = 0;
            }
            changed();
        }
    };
    private int cranks;
    /** 지금까지 돌린 횟수 전체. 클라이언트가 늘어난 것을 보고 손잡이를 한 바퀴 돌린다. */
    private int turns;
    /** 클라이언트 전용: 마지막으로 돌린 게임 시각 (렌더러 애니메이션). */
    private long turnStart = Long.MIN_VALUE;

    public PastaMakerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PASTA_MAKER.get(), pos, state);
    }

    private PastaMakerBlock.Cutter cutter() {
        BlockState state = getBlockState();
        return state.hasProperty(PastaMakerBlock.CUTTER) ? state.getValue(PastaMakerBlock.CUTTER)
                : PastaMakerBlock.Cutter.WIDE;
    }

    /** 넣은 반죽과 끼운 칼날에 맞는 레시피. */
    public Optional<RecipeHolder<PastaMakingRecipe>> recipe() {
        ItemStack input = inventory.getStackInSlot(INPUT);
        if (level == null || input.isEmpty()) {
            return Optional.empty();
        }
        PastaMakerBlock.Cutter cutter = cutter();
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.PASTA_MAKING.get()).stream()
                .filter(holder -> holder.value().matches(input, cutter)).findFirst();
    }

    /** 어느 칼날로든 면을 뽑을 수 있는 반죽인지. */
    public boolean isDough(ItemStack stack) {
        return level != null && !stack.isEmpty() && level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.PASTA_MAKING.get()).stream()
                .anyMatch(holder -> holder.value().ingredient().test(stack));
    }

    /** 우클릭으로 반죽을 넣는다. 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return inventory.insertItem(INPUT, stack, false);
    }

    /** 손잡이를 한 번 돌린다. 맞는 레시피가 없거나 받이가 가득 차면 false. */
    public boolean crank() {
        Optional<RecipeHolder<PastaMakingRecipe>> holder = recipe();
        if (holder.isEmpty()) {
            return false;
        }
        PastaMakingRecipe recipe = holder.get().value();
        ItemStack out = inventory.getStackInSlot(OUTPUT);
        if (!out.isEmpty() && (!ItemStack.isSameItemSameComponents(out, recipe.result())
                || out.getCount() + recipe.result().getCount() > out.getMaxStackSize())) {
            return false;
        }
        turns++;
        if (++cranks >= recipe.cranks()) {
            cranks = 0;
            inventory.getStackInSlot(INPUT).shrink(1);
            if (out.isEmpty()) {
                inventory.setStackInSlot(OUTPUT, recipe.result().copy());
            } else {
                out.grow(recipe.result().getCount());
                changed();
            }
        } else {
            changed();
        }
        return true;
    }

    /** 칼날을 바꿀 때: 돌리던 것은 처음부터. */
    public void resetCranks() {
        cranks = 0;
        changed();
    }

    /** 빈손 우클릭: 나온 면을, 없으면 넣은 반죽을 꺼낸다. */
    public ItemStack takeOutput() {
        return inventory.extractItem(OUTPUT, 64, false);
    }

    public ItemStack takeInput() {
        return inventory.extractItem(INPUT, MAX_INPUT, false);
    }

    public ItemStack getInput() {
        return inventory.getStackInSlot(INPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getCranks() {
        return cranks;
    }

    /** 맞는 레시피에서 돌려야 하는 횟수 (없으면 0). */
    public int getRequiredCranks() {
        return recipe().map(holder -> holder.value().cranks()).orElse(0);
    }

    /** 호퍼·파이프: 위·옆으로 반죽을 넣고, 아래로 면을 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    /** 렌더러: 손잡이가 돈 각도 (0~1바퀴). 돌린 직후 한 바퀴 돌고 멈춘다. */
    public float getTurn(float partialTick) {
        if (level == null) {
            return 0.0F;
        }
        float t = (level.getGameTime() + partialTick - turnStart) / TURN_TICKS;
        if (t < 0 || t > 1) {
            return 0.0F;
        }
        // 처음과 끝이 느린 한 바퀴.
        return (1.0F - (float) Math.cos(Math.PI * t)) / 2.0F;
    }

    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        drops.add(getInput().copy());
        drops.add(getOutput().copy());
        return drops;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("cranks", cranks);
        tag.putInt("turns", turns);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int oldTurns = turns;
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        cranks = tag.getInt("cranks");
        turns = tag.getInt("turns");
        if (level != null && level.isClientSide && turns != oldTurns) {
            turnStart = level.getGameTime();
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
