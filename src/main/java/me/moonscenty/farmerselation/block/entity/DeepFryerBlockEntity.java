package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import java.util.Optional;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.recipe.FryingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.block.entity.HeatableBlockEntity;

/**
 * 튀김솥의 바구니 내용물, 기름, 튀기기 진행 상태. 찜기와 같은 방식에 물 대신 기름을 쓴다.
 * <ul>
 *   <li>바구니에 튀길 것을 넣고 기름을 부은 뒤 열원 위에 두면 튀겨진다. 열원 판정은 FD 냄비와 같다.</li>
 *   <li>튀기는 동안 진행도가 1틱씩 오르고, processing_time에 닿으면 재료를 소비해 결과 칸에 넣고
 *       레시피의 oil만큼 기름을 쓴다 (설계 문서 3.3의 레시피별 기름 소비).</li>
 *   <li>열원이 꺼지거나 기름이 모자라면 진행도를 둔 채 멈추고, 돌아오면 이어서 튀긴다.</li>
 *   <li>결과 칸에 자리가 없으면 진행도를 둔 채 기다린다. 재료를 빼면 진행도가 처음으로 돌아간다.</li>
 * </ul>
 * 렌더러가 기름 높이, 바구니 안 재료·튀긴 것을 그리므로 내용물과 기름 양을 클라이언트에 보낸다.
 * 바구니는 재료가 있는 동안 기름에 잠기고, 재료가 다 튀겨지거나 비면 들어 올려진다 (클라이언트에서 천천히 움직인다).
 */
public class DeepFryerBlockEntity extends BlockEntity implements HeatableBlockEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    /** 담을 수 있는 기름 양. 기름 두 병이면 가득 찬다. */
    public static final int MAX_OIL = 8;
    /** 기름 한 병이 채우는 양. 기본 레시피(기름 1)로 네 번 튀길 수 있다. */
    public static final int BOTTLE_OIL = 4;
    /** 솥에 부을 수 있는 식용유. 한 병에 {@link #BOTTLE_OIL}만큼 채우고 빈 병을 돌려준다. */
    public static final TagKey<Item> COOKING_OILS = ItemTags.create(FarmersElation.id("cooking_oils"));
    /** 바구니를 들어 올렸을 때의 높이 (픽셀). 바구니 바닥이 가득 찬 기름 위로 나온다. */
    public static final float BASKET_LIFT = 5.0F;
    /** 바구니가 한 틱에 움직이는 거리 (픽셀). */
    private static final float BASKET_SPEED = 0.75F;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && isFryable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT && getStackInSlot(INPUT).isEmpty()) {
                progress = 0;
            }
            changed();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, FryingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.FRYING.get());

    private int oil;
    private int progress;

    // 클라이언트 전용: 바구니 높이 (픽셀, 0이면 잠김)
    private float basketLift = BASKET_LIFT;
    private float previousBasketLift = BASKET_LIFT;
    private boolean basketReady;

    public DeepFryerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEEP_FRYER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DeepFryerBlockEntity fryer) {
        Optional<RecipeHolder<FryingRecipe>> recipe = fryer.currentRecipe();
        if (recipe.isEmpty()) {
            fryer.progress = 0;
        }
        boolean frying = recipe.isPresent() && fryer.oil >= recipe.get().value().oil()
                && fryer.isHeated(level, pos) && fryer.outputHasRoomFor(recipe.get().value());
        if (state.getValue(DeepFryerBlock.FRYING) != frying) {
            level.setBlock(pos, state.setValue(DeepFryerBlock.FRYING, frying), Block.UPDATE_CLIENTS);
        }
        if (!frying) {
            return;
        }
        if (++fryer.progress >= recipe.get().value().processingTime()) {
            fryer.finish(recipe.get().value());
        }
        fryer.setChanged();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, DeepFryerBlockEntity fryer) {
        float target = fryer.getInput().isEmpty() ? BASKET_LIFT : 0.0F;
        if (!fryer.basketReady) {
            // 청크를 처음 불러왔을 때는 움직이지 않고 바로 맞춘다.
            fryer.basketLift = target;
            fryer.previousBasketLift = target;
            fryer.basketReady = true;
            return;
        }
        fryer.previousBasketLift = fryer.basketLift;
        fryer.basketLift += Math.max(-BASKET_SPEED, Math.min(BASKET_SPEED, target - fryer.basketLift));
    }

    /** 재료 소비, 결과 출력, 기름 사용을 한 번에 한다. */
    private void finish(FryingRecipe recipe) {
        ItemStack result = recipe.assemble(new SingleRecipeInput(getInput()), level.registryAccess());
        // 기름과 진행도를 먼저 바꿔야 재료 칸이 비며 보내는 동기화에 함께 실린다.
        oil -= recipe.oil();
        progress = 0;
        ItemStack output = inventory.getStackInSlot(OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        inventory.extractItem(INPUT, recipe.ingredient().count(), false);
        changed();
    }

    private Optional<RecipeHolder<FryingRecipe>> currentRecipe() {
        if (level == null || getInput().isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(getInput()), level);
    }

    private boolean outputHasRoomFor(FryingRecipe recipe) {
        ItemStack output = getOutput();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    /** 어떤 튀기기 레시피의 재료인지 (개수 무관). */
    public boolean isFryable(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.FRYING.get()).stream()
                .anyMatch(recipe -> recipe.value().accepts(stack));
    }

    public static boolean isCookingOil(ItemStack stack) {
        return stack.is(COOKING_OILS);
    }

    /**
     * 기름을 붓는다. 넘치는 만큼은 버린다.
     *
     * @return 조금이라도 부었으면 true (이미 가득 찼으면 false)
     */
    public boolean addOil(int amount) {
        if (oil >= MAX_OIL) {
            return false;
        }
        oil = Math.min(MAX_OIL, oil + amount);
        changed();
        return true;
    }

    public int getOil() {
        return oil;
    }

    /** 지금 바구니의 재료를 튀길 기름이 모자란지. Jade가 알려 줄 때 쓴다. */
    public boolean isMissingOil() {
        return currentRecipe().map(recipe -> oil < recipe.value().oil()).orElse(false);
    }

    /** 바구니에 넣고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return inventory.insertItem(INPUT, stack, false);
    }

    public ItemStack takeOutput() {
        return inventory.extractItem(OUTPUT, Integer.MAX_VALUE, false);
    }

    public ItemStack takeInput() {
        return inventory.extractItem(INPUT, Integer.MAX_VALUE, false);
    }

    public ItemStack getInput() {
        return inventory.getStackInSlot(INPUT);
    }

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 튀길 재료를 넣고, 아래로 다 튀긴 것을 꺼낸다. 기름은 사람이 붓는다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getProgress() {
        return progress;
    }

    /** 지금 튀기는 레시피 기준 진행률 (0~1). 튀길 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().processingTime()))
                .orElse(0.0F);
    }

    /** 렌더러용 바구니 높이 (픽셀). 0이면 기름에 잠겨 있다. */
    public float getBasketLift(float partialTick) {
        return previousBasketLift + (basketLift - previousBasketLift) * partialTick;
    }

    /** 부서질 때 떨굴 내용물 (기름은 쏟아진다). */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, getInput().copy(), getOutput().copy());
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
        tag.putInt("oil", oil);
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        oil = tag.getInt("oil");
        progress = tag.getInt("progress");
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
