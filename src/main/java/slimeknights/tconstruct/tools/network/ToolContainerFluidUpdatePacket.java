package slimeknights.tconstruct.tools.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import slimeknights.tconstruct.library.utils.BufferHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.fluids.FluidStack;
import slimeknights.tconstruct.common.network.IThreadsafePacket.Context;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.tconstruct.common.network.IThreadsafePacket;
import slimeknights.tconstruct.tools.menu.ToolContainerMenu;

/** Packet used when a fluid is changed inside a tool container menu */
public record ToolContainerFluidUpdatePacket(FluidStack fluid) implements IThreadsafePacket {
  public ToolContainerFluidUpdatePacket(RegistryFriendlyByteBuf buffer) {
    this(BufferHelper.readFluid(buffer));
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer) {
    BufferHelper.writeFluid(buffer, fluid);
  }

  @Override
  public void handleThreadsafe(Context context) {
    Player player = SafeClientAccess.getPlayer();
    if (player != null && player.containerMenu instanceof ToolContainerMenu toolMenu) {
      toolMenu.getTank().setFluid(fluid);
    }
  }
}
