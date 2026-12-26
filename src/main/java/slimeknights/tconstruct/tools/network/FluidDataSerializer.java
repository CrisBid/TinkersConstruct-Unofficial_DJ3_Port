package slimeknights.tconstruct.tools.network;

import slimeknights.tconstruct.library.utils.BufferHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

/** Serializer for fluid stack data in entities */
public class FluidDataSerializer implements EntityDataSerializer<FluidStack> {
  @Override
  public void write(FriendlyByteBuf buffer, FluidStack stack) {
    BufferHelper.writeFluid(buffer, stack);
  }

  @Override
  public FluidStack read(FriendlyByteBuf buffer) {
    return BufferHelper.readFluid(buffer);
  }

  @Override
  public FluidStack copy(FluidStack stack) {
    return stack.copy();
  }
}
