package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** 안정성·부하 테스트가 같이 쓰는 도구: 장비를 이름 없이 등록 목록에서 찾아, 새 장비도 저절로 검사되게 한다. */
final class Equipment {
    private Equipment() {
    }

    /** 이 모드의 블록 엔티티 종류마다 대표 블록 하나. */
    static List<Block> blocks() {
        List<Block> blocks = new ArrayList<>();
        for (BlockEntityType<?> type : BuiltInRegistries.BLOCK_ENTITY_TYPE) {
            if (BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type).getNamespace().equals(FarmersElation.MOD_ID)) {
                blocks.add(type.getValidBlocks().iterator().next());
            }
        }
        return blocks;
    }

    static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    /** 놓인 장비의 위쪽 자동화 면. 호퍼가 닿지 않는 장비면 null. */
    static IItemHandler top(ServerLevel level, BlockPos pos) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
    }

    static ItemStack insert(IItemHandler handler, ItemStack stack, boolean simulate) {
        for (int slot = 0; slot < handler.getSlots() && !stack.isEmpty(); slot++) {
            stack = handler.insertItem(slot, stack, simulate);
        }
        return stack;
    }

    /** 이 장비가 위에서 받는 첫 아이템. 없으면 빈 묶음. */
    static ItemStack accepted(IItemHandler handler) {
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (!stack.isEmpty() && insert(handler, stack, true).isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** 받는 재료를 종류별로 한 묶음씩, 더 들어가지 않을 때까지 넣는다. */
    static void fill(IItemHandler handler) {
        for (int i = 0; i < 8; i++) {
            ItemStack stack = accepted(handler);
            if (stack.isEmpty()) {
                return;
            }
            insert(handler, stack.copyWithCount(stack.getMaxStackSize()), false);
        }
    }
}
