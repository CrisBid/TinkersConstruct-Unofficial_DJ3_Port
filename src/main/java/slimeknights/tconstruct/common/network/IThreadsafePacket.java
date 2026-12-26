package slimeknights.tconstruct.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import slimeknights.mantle.network.ISimplePacket;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): replacement for Mantle 1.20's {@code IThreadsafePacket}, which Mantle 1.21 removed in favor of {@link ISimplePacket} with stream codecs.
 * Keeps the old encode/constructor style so the ~25 Tinkers packets port with minimal changes. NeoForge 1.21 runs payload handlers on the main thread by default,
 * matching the old "threadsafe" behavior.
 */
public interface IThreadsafePacket extends TinkerNetwork.IEncodablePacket {
  /** Handles the packet on the main thread */
  void handleThreadsafe(Context context);

  @Override
  default void handle(IPayloadContext context) {
    handleThreadsafe(new Context(context));
  }

  /** Thin wrapper around the payload context mimicking the 1.20 network context */
  record Context(IPayloadContext context) {
    /** Gets the player who sent the packet, if this packet was sent to the server */
    @Nullable
    public ServerPlayer getSender() {
      return context.player() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
    }

    /** Gets the player receiving or sending the packet */
    public Player player() {
      return context.player();
    }
  }

  /** Helper for {@link FriendlyByteBuf} usages that need registry access, all play packets receive a registry buffer */
  static RegistryFriendlyByteBuf registry(FriendlyByteBuf buffer) {
    return (RegistryFriendlyByteBuf) buffer;
  }
}
