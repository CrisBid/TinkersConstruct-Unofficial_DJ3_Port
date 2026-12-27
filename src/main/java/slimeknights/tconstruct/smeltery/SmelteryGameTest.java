package slimeknights.tconstruct.smeltery;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock.TankType;
import slimeknights.tconstruct.smeltery.block.entity.FaucetBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): headless checks for the tank/drain -> faucet -> casting basin chain.
 * Only registered when the {@code neoforge.enabledGameTestNamespaces} system property includes tconstruct.
 */
@GameTestHolder(TConstruct.MOD_ID)
@PrefixGameTestTemplate(false)
public class SmelteryGameTest {
  private static void place(GameTestHelper helper, BlockPos pos, Block block, @Nullable Direction facing) {
    BlockState state = block.defaultBlockState();
    if (facing != null) {
      state = state.trySetValue(BlockStateProperties.HORIZONTAL_FACING, facing).trySetValue(BlockStateProperties.FACING, facing).trySetValue(BlockStateProperties.FACING_HOPPER, facing);
    }
    helper.setBlock(pos, state);
  }

  @Nullable
  private static IFluidHandler cap(GameTestHelper helper, BlockPos pos, @Nullable Direction side) {
    return helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(pos), side);
  }

  /** Describes what the faucet sees, to find which link of the chain is broken */
  private static String describe(GameTestHelper helper, BlockPos input, BlockPos output) {
    IFluidHandler in = cap(helper, input, Direction.SOUTH);
    IFluidHandler out = cap(helper, output, Direction.UP);
    StringBuilder builder = new StringBuilder();
    builder.append("input=").append(in == null ? "null" : in.getClass().getSimpleName());
    builder.append(" output=").append(out == null ? "null" : out.getClass().getSimpleName());
    if (in != null) {
      FluidStack drained = in.drain(144, FluidAction.SIMULATE);
      builder.append(" drainSim=").append(drained.getAmount()).append(' ').append(drained.getFluid());
      if (out != null && !drained.isEmpty()) {
        builder.append(" fillSim=").append(out.fill(drained, FluidAction.SIMULATE));
      }
    }
    return builder.toString();
  }

  private static void runFaucet(GameTestHelper helper, BlockPos input, BlockPos faucet, BlockPos basin, IFluidHandler source) {
    TConstruct.LOG.info("[DJ3 port] Faucet test start ({}): {}", source.getClass().getSimpleName(), describe(helper, input, basin));
    if (!(helper.getBlockEntity(faucet) instanceof FaucetBlockEntity faucetBE)) {
      helper.fail("No faucet block entity");
      return;
    }
    faucetBE.activate();
    helper.runAfterDelay(100, () -> {
      FluidStack left = source.getFluidInTank(0);
      IFluidHandler out = cap(helper, basin, Direction.UP);
      String basinInfo = out == null ? "null" : (out.getFluidInTank(0).getAmount() + " mB");
      TConstruct.LOG.info("[DJ3 port] Faucet test end ({}): source left {} mB, basin {}", source.getClass().getSimpleName(), left.getAmount(), basinInfo);
      if (left.getAmount() < 1000) {
        helper.succeed();
      } else {
        helper.fail("Faucet did not move fluid: " + describe(helper, input, basin));
      }
    });
  }

  @GameTest(template = "dj3_box", timeoutTicks = 300)
  public static void tankToBasin(GameTestHelper helper) {
    BlockPos tank = new BlockPos(2, 2, 2);
    BlockPos faucet = new BlockPos(2, 2, 3);
    BlockPos basin = new BlockPos(2, 1, 3);
    place(helper, tank, TinkerSmeltery.searedTank.get(TankType.INGOT_TANK), null);
    place(helper, faucet, TinkerSmeltery.searedFaucet.get(), Direction.SOUTH);
    place(helper, basin, TinkerSmeltery.searedBasin.get(), null);
    IFluidHandler handler = cap(helper, tank, null);
    if (handler == null) {
      helper.fail("Tank has no fluid capability");
      return;
    }
    int filled = handler.fill(new FluidStack(TinkerFluids.moltenIron.get(), 1000), FluidAction.EXECUTE);
    if (filled != 1000) {
      helper.fail("Tank accepted " + filled);
      return;
    }
    runFaucet(helper, tank, faucet, basin, handler);
  }

  @GameTest(template = "dj3_box", timeoutTicks = 400)
  public static void smelteryDrainToBasin(GameTestHelper helper) {
    Block bricks = TinkerSmeltery.searedBricks.get();
    // 3x3 floor and a ring of walls around a single inner block at (2, 2, 2)
    for (int x = 1; x <= 3; x++) {
      for (int z = 1; z <= 3; z++) {
        place(helper, new BlockPos(x, 1, z), bricks, null);
        if (x != 2 || z != 2) {
          place(helper, new BlockPos(x, 2, z), bricks, null);
        }
      }
    }
    BlockPos controller = new BlockPos(2, 2, 1);
    BlockPos drain = new BlockPos(2, 2, 3);
    BlockPos faucet = new BlockPos(2, 2, 4);
    BlockPos basin = new BlockPos(2, 1, 4);
    place(helper, controller, TinkerSmeltery.smelteryController.get(), Direction.NORTH);
    place(helper, drain, TinkerSmeltery.searedDrain.get(), Direction.SOUTH);
    place(helper, new BlockPos(1, 2, 2), TinkerSmeltery.searedTank.get(TankType.FUEL_TANK), null);
    place(helper, faucet, TinkerSmeltery.searedFaucet.get(), Direction.SOUTH);
    place(helper, basin, TinkerSmeltery.searedBasin.get(), null);

    // controller reforms once a second
    helper.runAfterDelay(60, () -> {
      if (!(helper.getBlockEntity(controller) instanceof HeatingStructureBlockEntity smeltery)) {
        helper.fail("No smeltery controller block entity");
        return;
      }
      if (smeltery.getStructure() == null) {
        helper.fail("Smeltery did not form, error pos " + smeltery.getErrorPos());
        return;
      }
      int filled = smeltery.getTank().fill(new FluidStack(TinkerFluids.moltenIron.get(), 1000), FluidAction.EXECUTE);
      if (filled != 1000) {
        helper.fail("Smeltery accepted " + filled);
        return;
      }
      runFaucet(helper, drain, faucet, basin, smeltery.getTank());
    });
  }
}
