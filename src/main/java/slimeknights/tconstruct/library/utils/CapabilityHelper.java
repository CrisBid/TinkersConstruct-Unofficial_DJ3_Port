package slimeknights.tconstruct.library.utils;

import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;

/** PORT (DJ3 1.21.1): block entities no longer have {@code getCapability}, query the level instead */
public final class CapabilityHelper {
  private CapabilityHelper() {}

  /** Gets the item handler of a block entity, or null if missing */
  @Nullable
  public static IItemHandler itemHandler(@Nullable BlockEntity be, @Nullable Direction side) {
    if (be == null) {
      return null;
    }
    Level level = be.getLevel();
    if (level == null) {
      return null;
    }
    return level.getCapability(Capabilities.ItemHandler.BLOCK, be.getBlockPos(), be.getBlockState(), be, side);
  }

  /** Gets the fluid handler of a block entity, or null if missing */
  @Nullable
  public static IFluidHandler fluidHandler(@Nullable BlockEntity be, @Nullable Direction side) {
    if (be == null) {
      return null;
    }
    Level level = be.getLevel();
    if (level == null) {
      return null;
    }
    return level.getCapability(Capabilities.FluidHandler.BLOCK, be.getBlockPos(), be.getBlockState(), be, side);
  }
}
