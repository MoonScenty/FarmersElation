package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.recipe.ChurningRecipe;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 버터 제조기: 우유 한 양동이를 붓고 교반봉을 레시피({@link ChurningRecipe})의 횟수만큼 저으면 버터가 나온다.
 * <ul>
 *   <li>칸 0(우유): 늘 비어 보이는 넣기 전용 칸. 우유 양동이를 넣으면 우유가 차고 빈 양동이는 칸 2로 간다 (호퍼용).</li>
 *   <li>칸 1(버터)·칸 2(빈 양동이): 꺼내기 전용. 버터 칸이 가득 차면 젓지 못한다.</li>
 * </ul>
 * 저은 횟수는 클라이언트에 보내, 렌더러가 저을 때마다 교반봉을 한 번 내리찍게 한다.
 */
public class ButterChurnBlockEntity extends BlockEntity {
    public static final int MILK = 0;
    public static final int BUTTER = 1;
    public static final int BUCKETS = 2;
    public static final int MAX_STACK = 16;
    /** 교반봉이 한 번 내려갔다 올라오는 틱 수. */
    public static final int PLUNGE_TICKS = 8;

    private final ItemStackHandler inventory = new FixedItemHandler(3) {
        @Override
        public int getSlotLimit(int slot) {
            return MAX_STACK;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == MILK && isIngredient(stack);
        }

        /** 우유 칸에 넣은 양동이는 담기지 않고 우유로 바뀐다. */
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != MILK) {
                return stack;
            }
            ItemStack container = stack.getCraftingRemainingItem();
            ItemStack buckets = getStackInSlot(BUCKETS);
            if (hasMilk() || !isIngredient(stack) || !container.isEmpty() && !buckets.isEmpty()
                    && (!ItemStack.isSameItemSameComponents(buckets, container) || buckets.getCount() >= MAX_STACK)) {
                return stack;
            }
            if (!simulate) {
                pour(stack);
                if (!container.isEmpty()) {
                    setStackInSlot(BUCKETS, container.copyWithCount(buckets.getCount() + 1));
                }
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, ChurningRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.CHURNING.get());
    /** 통에 부은 것 (우유 양동이). 비었으면 빈 스택. */
    private ItemStack milk = ItemStack.EMPTY;
    private int churns;
    /** 클라이언트 전용: 마지막으로 저은 게임 시각 (렌더러 애니메이션). */
    private long plungeStart = Long.MIN_VALUE;

    public ButterChurnBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BUTTER_CHURN.get(), pos, state);
    }

    private Optional<ChurningRecipe> recipeFor(ItemStack stack) {
        return level == null || stack.isEmpty() ? Optional.empty()
                : recipeCheck.getRecipeFor(new SingleRecipeInput(stack), level).map(RecipeHolder::value);
    }

    /** 부어서 저을 수 있는 것인지. */
    public boolean isIngredient(ItemStack stack) {
        return recipeFor(stack).isPresent();
    }

    public boolean hasMilk() {
        return !milk.isEmpty();
    }

    public ItemStack getMilk() {
        return milk;
    }

    /** 지금 든 것을 다 젓는 횟수. 비었거나 레시피가 없으면 0. */
    public int getRequiredChurns() {
        return recipeFor(milk).map(ChurningRecipe::churns).orElse(0);
    }

    public int getChurns() {
        return churns;
    }

    /** 우유를 붓는다 (빈 양동이는 부르는 쪽이 돌려준다). 이미 차 있으면 false. */
    public boolean pour(ItemStack stack) {
        if (hasMilk()) {
            return false;
        }
        milk = stack.copyWithCount(1);
        churns = 0;
        changed();
        return true;
    }

    /** 버터 칸에 다 된 버터가 들어갈 자리가 있는지. */
    private boolean hasRoom(ItemStack result) {
        ItemStack butter = inventory.getStackInSlot(BUTTER);
        return butter.isEmpty() || ItemStack.isSameItemSameComponents(butter, result)
                && butter.getCount() + result.getCount() <= MAX_STACK;
    }

    /** 한 번 젓는다. 우유가 없거나 버터 칸이 가득 차면 false. 다 저으면 우유가 버터가 된다. */
    public boolean churn() {
        ChurningRecipe recipe = recipeFor(milk).orElse(null);
        if (recipe == null || !hasRoom(recipe.result())) {
            return false;
        }
        if (++churns >= recipe.churns()) {
            milk = ItemStack.EMPTY;
            churns = 0;
            ItemStack butter = inventory.getStackInSlot(BUTTER);
            inventory.setStackInSlot(BUTTER, recipe.result().copyWithCount(butter.getCount() + recipe.result().getCount()));
        }
        changed();
        return true;
    }

    /** 버터를, 없으면 빈 양동이를 한 묶음 꺼낸다. */
    public ItemStack takeOut() {
        ItemStack butter = inventory.extractItem(BUTTER, MAX_STACK, false);
        return butter.isEmpty() ? inventory.extractItem(BUCKETS, MAX_STACK, false) : butter;
    }

    /** 호퍼로 부은 우유에서 남은 빈 양동이. */
    public ItemStack getBuckets() {
        return inventory.getStackInSlot(BUCKETS);
    }

    public ItemStack getButter() {
        return inventory.getStackInSlot(BUTTER);
    }

    /** 호퍼·파이프: 위·옆으로 우유 양동이를 붓고, 아래로 버터와 빈 양동이를 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == MILK, slot -> slot != MILK);
    }

    /** 렌더러: 교반봉이 내려간 깊이 (0~1). 저은 직후 내려갔다 올라온다. */
    public float getPlunge(float partialTick) {
        if (level == null) {
            return 0.0F;
        }
        float t = level.getGameTime() + partialTick - plungeStart;
        if (t < 0 || t > PLUNGE_TICKS) {
            return 0.0F;
        }
        return (float) Math.sin(Math.PI * t / PLUNGE_TICKS);
    }

    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        drops.add(inventory.getStackInSlot(BUTTER).copy());
        drops.add(inventory.getStackInSlot(BUCKETS).copy());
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
        if (hasMilk()) {
            tag.put("liquid", milk.save(registries));
        }
        tag.putInt("churns", churns);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int oldChurns = churns;
        boolean oldMilk = hasMilk();
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        milk = ItemStack.parseOptional(registries, tag.getCompound("liquid"));
        if (milk.isEmpty() && tag.getBoolean("milk")) {
            milk = new ItemStack(Items.MILK_BUCKET); // 레시피 타입이 되기 전에 저장한 제조기
        }
        churns = tag.getInt("churns");
        // 클라이언트: 저은 횟수가 늘었거나 다 저어 우유가 버터가 됐으면 교반봉을 한 번 내리찍는다.
        if (level != null && level.isClientSide && (churns > oldChurns || oldMilk && !hasMilk())) {
            plungeStart = level.getGameTime();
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
