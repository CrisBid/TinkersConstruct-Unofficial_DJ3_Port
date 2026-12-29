package slimeknights.tconstruct.library.recipe;

import io.netty.buffer.Unpooled;
import lombok.extern.log4j.Log4j2;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * PORT (DJ3 1.21.1): verificação de depuração do port. Passa cada receita pelo {@link RecipeHolder#STREAM_CODEC} (codifica e
 * decodifica) e registra no log as que falham ou sobram bytes. Uma única receita quebrada desconecta todos os jogadores ao entrar
 * com um "Failed to encode/decode packet update_recipes" genérico; assim o log já mostra todas, com os IDs.
 *
 * DJ3: roda no {@link OnDatapackSyncEvent} (com prioridade mínima, depois dos outros mods), que é o momento em que as receitas
 * são enviadas de verdade: na primeira entrada de jogador depois de o servidor subir e a cada /reload. Antes rodava no
 * {@link ServerStartedEvent} e dava falso alarme no {@code immersiveengineering:arc_recycling_list}, cuja lista o IE só termina
 * de calcular nos ticks seguintes e reenvia nesse mesmo evento.
 */
@Log4j2
public final class RecipeSyncValidator {
  private RecipeSyncValidator() {}

  /** DJ3: se já rodou desde que o servidor subiu (zera ao subir e a cada /reload) */
  private static boolean checked = false;

  /** Registra a verificação */
  public static void init() {
    NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> checked = false);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, OnDatapackSyncEvent.class, event -> {
      // DJ3: sem jogador = /reload (envio para todos); com jogador = entrada, verifica só a primeira
      if (event.getPlayer() == null || !checked) {
        checked = true;
        validate(event.getPlayerList().getServer());
      }
    });
  }

  /** Runs the check */
  public static void validate(MinecraftServer server) {
    int total = 0;
    int failed = 0;
    for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
      total++;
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
      log.error("[DJ3 port] {} of {} recipes fail network sync, players will be disconnected on join", failed, total);
    } else {
      log.info("[DJ3 port] All {} recipes passed the network sync check", total);
    }
  }
}
