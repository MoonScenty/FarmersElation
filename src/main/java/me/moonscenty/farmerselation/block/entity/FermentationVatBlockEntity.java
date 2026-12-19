package me.moonscenty.farmerselation.block.entity;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.FermentationVatBlock;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 발효통의 액체, 발효 재료(효모), 발효 진행 상태.
 * <ul>
 *   <li>액체는 한 종류만 병 단위로 {@link #MAX_BOTTLES}병까지 담는다 (같은 아이템·같은 품종끼리만 더 붓는다).</li>
 *   <li>발효 레시피의 재료인 액체가 있고, 레시피가 발효 재료를 요구하면 효모가 들어 있을 때 1틱씩 진행한다.
 *       processing_time에 닿으면 통 안 액체 전부가 결과로 바뀌고 효모 하나를 쓴다. 열원은 필요 없다.</li>
 *   <li>액체를 더 붓거나 덜면 진행도가 처음으로 돌아간다 (새 과즙이 섞이면 처음부터 발효).</li>
 * </ul>
 * 액체와 진행도는 클라이언트에 보내 렌더러가 액체 높이와 색(발효할수록 결과 색으로 바뀜)을 그린다.
 * <p>호퍼·파이프 ({@link #automation}): 위·옆으로 과즙 병, 효모, 빈 병을 넣는다. 부은 병의 빈 병은 통 옆 빈 병 칸에 모인다.
 * 아래로는 발효가 끝난 액체만 빈 병 칸의 병을 하나씩 써서 따라 나오고, 통이 비었으면 남은 빈 병이 나온다.
 * 발효 중이거나 효모를 기다리는 과즙은 빠지지 않는다. 병 수는 늘지도 줄지도 않는다.
 * 발효 중인지는 블록 상태(FERMENTING)로 알려 기포를 그린다.
 */
public class FermentationVatBlockEntity extends BlockEntity {
    public static final int MAX_BOTTLES = 4;
    /** 빈 병 칸에 모아 두는 빈 병 최대 수. */
    public static final int MAX_EMPTY_BOTTLES = 16;
    /** 진행도를 클라이언트에 다시 보내는 간격 (틱). 액체 색이 천천히 바뀌는 정도면 된다. */
    private static final int SYNC_INTERVAL = 40;
    /** 발효 레시피 재료가 아닌 액체(다 된 와인 등)의 기본 색. */
    private static final int DEFAULT_COLOR = 0x8A5A3A;
    /** 포도 음료가 아닌 액체의 색. 뿌연 맥즙과 주스는 맑은 술로, 흑맥즙은 거의 검은 갈색으로 익는다. */
    private static final Map<Supplier<? extends Item>, Integer> COLORS = Map.ofEntries(
            Map.entry(ModItems.WORT, 0xC9A664),
            Map.entry(ModItems.BEER, 0xE8A82A),
            Map.entry(ModItems.DARK_WORT, 0x6A3E1E),
            Map.entry(ModItems.DARK_BEER, 0x2E1810),
            Map.entry(ModItems.WHEAT_WORT, 0xDCC894),
            Map.entry(ModItems.WHEAT_BEER, 0xF0D068),
            Map.entry(ModItems.APPLE_JUICE, 0xD89A3C),
            Map.entry(ModItems.APPLE_CIDER, 0xE0A030),
            Map.entry(ModItems.PEAR_JUICE, 0xDCC48C),
            Map.entry(ModItems.PEAR_WINE, 0xE6DC9A),
            Map.entry(ModItems.PEACH_JUICE, 0xF09A70),
            Map.entry(ModItems.PEACH_WINE, 0xF2B48C),
            Map.entry(() -> Items.HONEY_BOTTLE, 0xE89018),
            Map.entry(ModItems.MEAD, 0xF6C650),
            Map.entry(ModItems.BERRY_JUICE, 0xB83250),
            Map.entry(ModItems.BERRY_WINE, 0x7C2050),
            Map.entry(ModItems.GREEN_PLUM_SYRUP, 0xA8762C),
            Map.entry(ModItems.GREEN_PLUM_WINE, 0xD4C452),
            Map.entry(ModItems.SPARKLING_MUST, 0xC8B878),
            Map.entry(ModItems.SPARKLING_WINE, 0xF4E6A0),
            Map.entry(ModItems.RICE_MASH, 0xD8CCB0),
            Map.entry(ModItems.MAKGEOLLI, 0xF2ECDC),
            Map.entry(ModItems.CLEAR_RICE_MASH, 0xE6E0CC),
            Map.entry(ModItems.CHEONGJU, 0xEEE4A8));

    private final RecipeManager.CachedCheck<SingleRecipeInput, FermentingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.FERMENTING.get());

    private ItemStack liquid = ItemStack.EMPTY;
    private ItemStack starter = ItemStack.EMPTY;
    private int progress;
    /** 호퍼가 부은 병에서 나온 빈 병, 또는 옆으로 넣은 빈 병. 아래로 따를 때 쓴다. */
    private int emptyBottles;

    public FermentationVatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTATION_VAT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FermentationVatBlockEntity vat) {
        Optional<RecipeHolder<FermentingRecipe>> recipe = vat.currentRecipe();
        if (recipe.isEmpty() && vat.progress != 0) {
            vat.progress = 0;
            vat.changed();
        }
        boolean fermenting = recipe.isPresent() && vat.hasStarterFor(recipe.get().value());
        if (state.getValue(FermentationVatBlock.FERMENTING) != fermenting) {
            level.setBlock(pos, state.setValue(FermentationVatBlock.FERMENTING, fermenting), Block.UPDATE_CLIENTS);
        }
        if (!fermenting) {
            return;
        }
        if (++vat.progress >= recipe.get().value().processingTime()) {
            vat.finish(recipe.get().value());
        } else if (vat.progress % SYNC_INTERVAL == 0) {
            vat.changed();
        } else {
            vat.setChanged();
        }
    }

    private void finish(FermentingRecipe recipe) {
        liquid = recipe.assemble(new SingleRecipeInput(liquid), level.registryAccess());
        if (recipe.needsStarter()) {
            starter = ItemStack.EMPTY;
        }
        progress = 0;
        changed();
    }

    private boolean hasStarterFor(FermentingRecipe recipe) {
        return !recipe.needsStarter() || recipe.starter().test(starter);
    }

    private Optional<RecipeHolder<FermentingRecipe>> currentRecipe() {
        if (level == null || liquid.isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(liquid), level);
    }

    /** 이 병을 부을 수 있는지: 빈 통이면 발효 재료나 발효 결과인 액체, 아니면 지금 액체와 같은 것. */
    public boolean canPour(ItemStack stack) {
        if (stack.isEmpty() || level == null) {
            return false;
        }
        if (!liquid.isEmpty()) {
            return liquid.getCount() < MAX_BOTTLES && ItemStack.isSameItemSameComponents(liquid, stack);
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.FERMENTING.get()).stream()
                .anyMatch(r -> r.value().ingredient().test(stack) || r.value().result().is(stack.getItem()));
    }

    /** 한 병을 붓는다. {@link #canPour}가 참일 때만 부른다. */
    public void pour(ItemStack stack) {
        if (liquid.isEmpty()) {
            liquid = stack.copyWithCount(1);
        } else {
            liquid.grow(1);
        }
        progress = 0;
        changed();
    }

    /** 한 병을 떠낸다. 비어 있으면 빈 스택. */
    public ItemStack takeBottle() {
        if (liquid.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = liquid.split(1);
        progress = 0;
        changed();
        return taken;
    }

    /** 발효 재료(효모 등)인지, 그리고 아직 넣지 않았는지. */
    public boolean canAddStarter(ItemStack stack) {
        if (!starter.isEmpty() || stack.isEmpty() || level == null) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.FERMENTING.get()).stream()
                .anyMatch(r -> r.value().needsStarter() && r.value().starter().test(stack));
    }

    public void addStarter(ItemStack stack) {
        starter = stack.copyWithCount(1);
        changed();
    }

    public ItemStack getLiquid() {
        return liquid;
    }

    public ItemStack getStarter() {
        return starter;
    }

    public int getProgress() {
        return progress;
    }

    /** 지금 발효하는 레시피 기준 진행률 (0~1). 발효할 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().processingTime()))
                .orElse(0.0F);
    }

    /** 다 되면 나올 것 (발효할 것이 없으면 빈 스택). */
    public ItemStack getResultPreview() {
        return currentRecipe()
                .map(recipe -> recipe.value().assemble(new SingleRecipeInput(liquid), level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 효모가 필요한데 없어서 멈춰 있는지. */
    public boolean isMissingStarter() {
        return currentRecipe().map(recipe -> !hasStarterFor(recipe.value())).orElse(false);
    }

    /** 액체 색 (RGB): 발효가 진행될수록 결과 색에 가까워진다. */
    public int getLiquidColor() {
        int from = colorOf(liquid);
        ItemStack result = getResultPreview();
        if (result.isEmpty() || progress == 0) {
            return from;
        }
        return lerp(from, colorOf(result), getProgressRatio());
    }

    /** 술·주스 색 (RGB). 맥주잔도 이 색을 쓴다. */
    public static int colorOf(ItemStack stack) {
        for (var entry : COLORS.entrySet()) {
            if (stack.is(entry.getKey().get())) {
                return entry.getValue();
            }
        }
        Integer color = GrapeDrinkItem.colorOf(stack);
        return color == null ? DEFAULT_COLOR : color;
    }

    private static int lerp(int a, int b, float t) {
        return FastColor.ARGB32.color(0,
                (int) (FastColor.ARGB32.red(a) + (FastColor.ARGB32.red(b) - FastColor.ARGB32.red(a)) * t),
                (int) (FastColor.ARGB32.green(a) + (FastColor.ARGB32.green(b) - FastColor.ARGB32.green(a)) * t),
                (int) (FastColor.ARGB32.blue(a) + (FastColor.ARGB32.blue(b) - FastColor.ARGB32.blue(a)) * t))
                & 0xFFFFFF;
    }

    /** 부서질 때 떨굴 것: 아직 쓰지 않은 효모와 빈 병 칸의 병 (액체는 쏟아진다). */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, starter.copy(), new ItemStack(Items.GLASS_BOTTLE, emptyBottles));
    }

    public int getEmptyBottles() {
        return emptyBottles;
    }

    /** 발효가 끝난 액체인지: 액체가 있고, 더 발효할 레시피가 없다 (효모를 기다리는 과즙은 아직이다). */
    public boolean hasFinishedLiquid() {
        return !liquid.isEmpty() && currentRecipe().isEmpty();
    }

    /** 호퍼·파이프가 보는 칸: 0 액체, 1 효모, 2 빈 병. 면 규칙은 {@link AutomationItemHandler}를 따른다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(new Automation(), side, slot -> true, slot -> slot != STARTER_SLOT);
    }

    private static final int LIQUID_SLOT = 0;
    private static final int STARTER_SLOT = 1;
    private static final int BOTTLE_SLOT = 2;

    private final class Automation implements IItemHandler {
        @Override
        public int getSlots() {
            return 3;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return switch (slot) {
                case LIQUID_SLOT -> liquid.copy();
                case STARTER_SLOT -> starter.copy();
                case BOTTLE_SLOT -> new ItemStack(Items.GLASS_BOTTLE, emptyBottles);
                default -> ItemStack.EMPTY;
            };
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                switch (slot) {
                    case LIQUID_SLOT -> {
                        pour(stack);
                        emptyBottles++;
                        changed();
                    }
                    case STARTER_SLOT -> addStarter(stack);
                    default -> {
                        emptyBottles++;
                        changed();
                    }
                }
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }
            if (slot == LIQUID_SLOT) {
                if (!hasFinishedLiquid() || emptyBottles <= 0) {
                    return ItemStack.EMPTY;
                }
                if (simulate) {
                    return liquid.copyWithCount(1);
                }
                emptyBottles--;
                return takeBottle();
            }
            if (slot == BOTTLE_SLOT && liquid.isEmpty() && emptyBottles > 0) {
                int taken = Math.min(amount, emptyBottles);
                if (!simulate) {
                    emptyBottles -= taken;
                    changed();
                }
                return new ItemStack(Items.GLASS_BOTTLE, taken);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == LIQUID_SLOT ? MAX_BOTTLES : slot == STARTER_SLOT ? 1 : MAX_EMPTY_BOTTLES;
        }

        /** 액체 칸: 빈 병이 남는 붓기만 (빈 병 칸에 자리가 있을 때). 효모 칸: 효모. 빈 병 칸: 빈 병. */
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case LIQUID_SLOT -> emptyBottles < MAX_EMPTY_BOTTLES && canPour(stack)
                        && (!stack.hasCraftingRemainingItem() || stack.getCraftingRemainingItem().is(Items.GLASS_BOTTLE));
                case STARTER_SLOT -> canAddStarter(stack);
                case BOTTLE_SLOT -> stack.is(Items.GLASS_BOTTLE) && emptyBottles < MAX_EMPTY_BOTTLES;
                default -> false;
            };
        }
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
        if (!liquid.isEmpty()) {
            tag.put("liquid", liquid.save(registries));
        }
        if (!starter.isEmpty()) {
            tag.put("starter", starter.save(registries));
        }
        tag.putInt("progress", progress);
        tag.putInt("empty_bottles", emptyBottles);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        liquid = ItemStack.parseOptional(registries, tag.getCompound("liquid"));
        starter = ItemStack.parseOptional(registries, tag.getCompound("starter"));
        progress = tag.getInt("progress");
        emptyBottles = tag.getInt("empty_bottles");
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
