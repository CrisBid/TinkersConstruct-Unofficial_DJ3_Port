package slimeknights.tconstruct.library.recipe;

import io.netty.buffer.Unpooled;
import lombok.extern.log4j.Log4j2;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * PORT (DJ3 1.21.1): debug check for the port. Round trips every recipe through {@link RecipeHolder#STREAM_CODEC} when the server starts,
 * logging each recipe whose network encode or decode fails or leaves unread bytes. A single broken recipe disconnects every player
 * on join with a generic "Failed to encode/decode packet update_recipes", so this lists all of them at once with their IDs.
 */
@Log4j2
public final class RecipeSyncValidator {
  private RecipeSyncValidator() {}

  /** Registers the check */
  public static void init() {
    NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> validate(event.getServer()));
  }

  /** Runs the check */
  public static void validate(MinecraftServer server) {
    int checked = 0;
    int failed = 0;
    for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
      checked++;
      RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
      try {
        RecipeHolder.STREAM_CODEC.encode(buffer, holder);
      } catch (Exception e) {
        failed++;
        log.error("[DJ3 port] Recipe {} ({}) failed to encode for network sync", holder.id(), holder.value().getClass().getName(), e);
        buffer.release();
        continue;
      }
      try {
        RecipeHolder.STREAM_CODEC.decode(buffer);
        if (buffer.readableBytes() != 0) {
          failed++;
          log.error("[DJ3 port] Recipe {} ({}) left {} unread bytes after network decode, encode and decode do not match", holder.id(), holder.value().getClass().getName(), buffer.readableBytes());
        }
      } catch (Exception e) {
        failed++;
        log.error("[DJ3 port] Recipe {} ({}) failed to decode after network encode", holder.id(), holder.value().getClass().getName(), e);
      } finally {
        buffer.release();
      }
    }
    if (failed > 0) {
      log.error("[DJ3 port] {} of {} recipes fail network sync, players will be disconnected on join", failed, checked);
    } else {
      log.info("[DJ3 port] All {} recipes passed the network sync check", checked);
    }
  }
}
