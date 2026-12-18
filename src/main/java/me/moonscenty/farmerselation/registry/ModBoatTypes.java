package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

/**
 * Boat.Type 에 더하는 보트 종류. META-INF/enumextensions.json 이 이 필드를 읽어 enum 값을 만든다.
 * 바닐라 보트 엔티티·렌더러·모델 층이 모든 Boat.Type 을 돌기 때문에 엔티티를 따로 만들지 않아도 된다.
 * 그림은 textures/entity/boat/crystal.png, textures/entity/chest_boat/crystal.png.
 * 이 클래스는 Boat.Type 이 처음 불릴 때 읽히므로 레지스트리 값은 람다 안에서만 꺼낸다.
 */
public final class ModBoatTypes {
    public static final EnumProxy<Boat.Type> CRYSTAL = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> ModBlocks.CRYSTAL_PLANKS.get(),
            FarmersElation.MOD_ID + ":crystal",
            (Supplier<Item>) () -> ModItems.CRYSTAL_BOAT.get(),
            (Supplier<Item>) () -> ModItems.CRYSTAL_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK,
            false);

    private ModBoatTypes() {}
}
