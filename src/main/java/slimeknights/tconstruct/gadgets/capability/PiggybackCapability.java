package slimeknights.tconstruct.gadgets.capability;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * PORT (DJ3 1.21.1): capabilities de entidade (AttachCapabilitiesEvent/LazyOptional) foram removidas da NeoForge.
 * O handler nao e salvo (os passageiros desmontam ao sair), entao um mapa fraco por jogador basta.
 */
public class PiggybackCapability {
  private static final Map<Player,PiggybackHandler> HANDLERS = new WeakHashMap<>();

  private PiggybackCapability() {}

  /** Mantido por compatibilidade com o fluxo de registro do TinkerGadgets; nada a registrar */
  public static void register() {}

  /** Gets the piggyback handler for the given player */
  public static synchronized PiggybackHandler get(Player player) {
    return HANDLERS.computeIfAbsent(player, PiggybackHandler::new);
  }
}
