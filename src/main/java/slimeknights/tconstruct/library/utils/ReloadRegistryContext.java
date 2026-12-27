package slimeknights.tconstruct.library.utils;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.mantle.util.typed.TypedMapBuilder;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 loadables need {@link ContextKey#REGISTRY_LOOKUP} to parse registry backed values (holders, item stacks, enchantments).
 * Stores the registry access of the current datapack reload so the Tinkers JSON managers can add it to their parsing context.
 */
public final class ReloadRegistryContext {
  private ReloadRegistryContext() {}

  private static RegistryInfoLookup lookup = toInfoLookup(RegistryHelper.BUILTIN_REGISTRY_ACCESS);
  private static boolean initialized = false;

  /** Registers the listener fetching the registry access, call during mod construction */
  public static void init() {
    if (!initialized) {
      initialized = true;
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, AddReloadListenerEvent.class, event -> lookup = toInfoLookup(event.getRegistryAccess()));
    }
  }

  /** Converts a holder lookup provider into the info lookup used by Mantle */
  public static RegistryInfoLookup toInfoLookup(HolderLookup.Provider provider) {
    return java.util.Objects.requireNonNull(ContextKey.lookupContext(provider).build().get(ContextKey.REGISTRY_LOOKUP));
  }

  /** Gets the registry lookup for the current reload */
  public static RegistryInfoLookup lookup() {
    return lookup;
  }

  /** Adds the registry lookup to the given context builder */
  public static TypedMapBuilder with(TypedMapBuilder builder) {
    return builder.put(ContextKey.REGISTRY_LOOKUP, lookup);
  }
}
