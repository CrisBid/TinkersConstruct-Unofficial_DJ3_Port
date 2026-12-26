package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.network.SyncPersistentDataPacket;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

import java.util.Optional;

/**
 * Capability to store persistent NBT data on an entity. For players, this is automatically synced to the client on load, but not during gameplay.
 * Persists after death, will reassess if we need some data to not persist death
 * <p>
 * PORT (DJ3 1.21.1): now a data attachment, see {@link TinkerAttachments#PERSISTENT_DATA}. Copying on clone is handled by the attachment
 * ({@code copyOnDeath}), so the old clone listener is gone.
 */
public class PersistentDataCapability {
  private PersistentDataCapability() {}

  /** Checks if the entity supports persistent data */
  public static boolean supports(Entity entity) {
    // must be on living entities as we use this for potions, but also support anything else with modifiers, this is their data
    return entity instanceof LivingEntity || EntityModifierCapability.supportCapability(entity);
  }

  /** Gets the data on the entity, empty if the entity does not support it */
  public static Optional<ModDataNBT> get(Entity entity) {
    if (supports(entity)) {
      return Optional.of(entity.getData(TinkerAttachments.PERSISTENT_DATA));
    }
    return Optional.empty();
  }

  /** Gets the data or warns if its missing */
  public static ModDataNBT getOrWarn(Entity entity) {
    Optional<ModDataNBT> data = get(entity);
    if (data.isEmpty()) {
      TConstruct.LOG.warn("Missing Tinkers NBT on entity {}, this should not happen", entity.getType());
      return new ModDataNBT();
    }
    return data.get();
  }

  /** Registers this capability */
  public static void register() {
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerRespawnEvent.class, PersistentDataCapability::playerRespawn);
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerChangedDimensionEvent.class, PersistentDataCapability::playerChangeDimension);
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedInEvent.class, PersistentDataCapability::playerLoggedIn);
  }

  /** Syncs the data to the given player */
  private static void sync(Player player) {
    get(player).ifPresent(data -> TinkerNetwork.getInstance().sendTo(new SyncPersistentDataPacket(data.getCopy()), player));
  }

  /** sync caps when the player respawns/returns from the end */
  private static void playerRespawn(PlayerEvent.PlayerRespawnEvent event) {
    sync(event.getEntity());
  }

  /** sync caps when the player changes dimensions */
  private static void playerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
    sync(event.getEntity());
  }

  /** sync caps when the player logs in */
  private static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
    sync(event.getEntity());
  }
}
