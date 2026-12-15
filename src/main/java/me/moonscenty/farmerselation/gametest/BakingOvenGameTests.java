package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BakingOvenGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private BakingOvenGameTests() {
    }

    /** 불이 켜지면 화로만큼 밝고, 꺼지면 어둡다. 놓을 때는 꺼진 채로 놓인다. */
    @GameTest(template = "empty_5x4x5")
    public static void litOvenGivesLight(GameTestHelper helper) {
        BlockState off = ModBlocks.BAKING_OVEN.get().defaultBlockState();
        helper.assertFalse(off.getValue(BakingOvenBlock.LIT), "기본 상태는 꺼져 있어야 한다");
        helper.setBlock(POS, off.setValue(BakingOvenBlock.LIT, true));
        helper.assertTrue(helper.getBlockState(POS).getLightEmission(helper.getLevel(), helper.absolutePos(POS))
                == BakingOvenBlock.LIT_LIGHT, "켜진 화덕은 빛 13을 내야 한다");
        helper.setBlock(POS, off);
        helper.assertTrue(helper.getBlockState(POS).getLightEmission(helper.getLevel(), helper.absolutePos(POS)) == 0,
                "꺼진 화덕은 빛을 내지 않아야 한다");
        helper.succeed();
    }

    /** 굴뚝 히트박스가 입구 반대쪽(뒤)에 있고, 방향을 따라 돈다. */
    @GameTest(template = "empty_5x4x5")
    public static void chimneyStaysAtTheBack(GameTestHelper helper) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = ModBlocks.BAKING_OVEN.get().defaultBlockState().setValue(BakingOvenBlock.FACING, facing);
            var shape = state.getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty());
            // 굴뚝 높이(15px)에서 블록 가운데로부터 뒤로 3px은 막혀 있고, 앞으로 3px은 비어 있어야 한다.
            double back = 3 / 16.0, y = 15 / 16.0;
            Vec3 chimney = new Vec3(0.5 - facing.getStepX() * back, y, 0.5 - facing.getStepZ() * back);
            Vec3 front = new Vec3(0.5 + facing.getStepX() * back, y, 0.5 + facing.getStepZ() * back);
            helper.assertTrue(contains(shape, chimney), facing + ": 굴뚝이 뒤에 있어야 한다");
            helper.assertFalse(contains(shape, front), facing + ": 앞쪽 위는 비어 있어야 한다");
        }
        helper.succeed();
    }

    private static boolean contains(VoxelShape shape, Vec3 point) {
        return shape.toAabbs().stream().anyMatch(box -> box.contains(point));
    }
}
