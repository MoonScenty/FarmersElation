package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.recipe.ChillingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 와인 냉각통의 얼음과 꽂힌 병 (설계 문서 5.3: 냉각 와인 제조).
 * <ul>
 *   <li>얼음은 {@link #MAX_ICE}칸까지 채운다: 얼음 2칸, 꽁꽁 언 얼음 4칸, 푸른 얼음 8칸.</li>
 *   <li>병입 와인을 {@link #SLOTS}병까지 꽂는다. 얼음이 있으면 병마다 레시피({@link ChillingRecipe})의 시간 뒤 얼음을 써서
 *       차가운 와인({@link ModDataComponents#CHILLED})이 된다. 얼음이 없으면 그대로 기다린다.</li>
 * </ul>
 * 얼음 양과 병은 클라이언트에 보내 렌더러가 얼음과 병을 그린다.
 */
public class WineCoolerBlockEntity extends BlockEntity {
    public static final int SLOTS = 2;
    public static final int MAX_ICE = 8;

    private final NonNullList<ItemStack> bottles = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final RecipeManager.CachedCheck<SingleRecipeInput, ChillingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.CHILLING.get());
    private final int[] progress = new int[SLOTS];
    private int ice;

    public WineCoolerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINE_COOLER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WineCoolerBlockEntity cooler) {
        boolean dirty = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack bottle = cooler.bottles.get(slot);
            ChillingRecipe recipe = AgedWineItem.isChilled(bottle) ? null : cooler.recipeFor(bottle).orElse(null);
            if (recipe == null || cooler.ice < recipe.ice()) {
                continue;
            }
            dirty = true;
            if (++cooler.progress[slot] >= recipe.processingTime()) {
                cooler.progress[slot] = 0;
                cooler.bottles.set(slot, recipe.assemble(new SingleRecipeInput(bottle), level.registryAccess()));
                cooler.ice -= recipe.ice();
                cooler.changed();
            }
        }
        if (dirty) {
            cooler.setChanged();
        }
    }

    private Optional<ChillingRecipe> recipeFor(ItemStack stack) {
        return level == null || stack.isEmpty() ? Optional.empty()
                : recipeCheck.getRecipeFor(new SingleRecipeInput(stack), level).map(RecipeHolder::value);
    }

    /** 얼음 한 개가 채우는 칸 수. 얼음이 아니면 0. */
    public static int iceValue(ItemStack stack) {
        if (stack.is(Items.BLUE_ICE)) {
            return 8;
        }
        if (stack.is(Items.PACKED_ICE)) {
            return 4;
        }
        return stack.is(Items.ICE) ? 2 : 0;
    }

    /** 얼음 하나를 넣을 수 있는지: 얼음이고, 넣어도 넘치지 않을 때. */
    public boolean canAddIce(ItemStack stack) {
        int value = iceValue(stack);
        return value > 0 && ice + value <= MAX_ICE;
    }

    public void addIce(ItemStack stack) {
        ice = Math.min(MAX_ICE, ice + iceValue(stack));
        changed();
    }

    /** 꽂을 수 있는 병: 레시피가 있고 품종이 있는 와인. 이미 식힌 병도 꽂아 둘 수 있다 (차게 보관). */
    public boolean accepts(ItemStack stack) {
        return stack.has(ModDataComponents.GRAPE.get()) && recipeFor(stack).isPresent();
    }

    public boolean canInsert(ItemStack stack) {
        return accepts(stack) && bottles.contains(ItemStack.EMPTY);
    }

    public void insert(ItemStack stack) {
        int slot = bottles.indexOf(ItemStack.EMPTY);
        bottles.set(slot, stack.copyWithCount(1));
        progress[slot] = 0;
        changed();
    }

    /** 병을 하나 꺼낸다: 다 식은 병을 먼저, 없으면 나중에 꽂은 병. 비었으면 빈 스택. */
    public ItemStack take() {
        int slot = -1;
        for (int i = SLOTS - 1; i >= 0; i--) {
            if (!bottles.get(i).isEmpty() && (slot < 0 || AgedWineItem.isChilled(bottles.get(i))
                    && !AgedWineItem.isChilled(bottles.get(slot)))) {
                slot = i;
            }
        }
        if (slot < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = bottles.get(slot);
        bottles.set(slot, ItemStack.EMPTY);
        progress[slot] = 0;
        changed();
        return taken;
    }

    public ItemStack getBottle(int slot) {
        return bottles.get(slot);
    }

    public NonNullList<ItemStack> getBottles() {
        return bottles;
    }

    /** 식은 정도 (0~1). */
    public float getProgressRatio(int slot) {
        return recipeFor(bottles.get(slot)).map(r -> Math.min(1.0F, progress[slot] / (float) r.processingTime())).orElse(0.0F);
    }

    public int getIce() {
        return ice;
    }

    public boolean isEmpty() {
        return bottles.stream().allMatch(ItemStack::isEmpty);
    }

    /** 식히는 중인 병이 있는지 (얼음이 있고 아직 덜 식은 병). */
    public boolean isChilling() {
        return ice > 0 && bottles.stream().anyMatch(b -> !b.isEmpty() && !AgedWineItem.isChilled(b));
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
        ContainerHelper.saveAllItems(tag, bottles, registries);
        tag.putIntArray("progress", progress);
        tag.putInt("ice", ice);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bottles.replaceAll(stack -> ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, bottles, registries);
        int[] saved = tag.getIntArray("progress");
        for (int i = 0; i < SLOTS; i++) {
            progress[i] = i < saved.length ? saved[i] : 0;
        }
        ice = tag.getInt("ice");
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
