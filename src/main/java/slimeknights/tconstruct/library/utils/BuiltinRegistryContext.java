package slimeknights.tconstruct.library.utils;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): loadable context containing only the builtin (static) registries, such as items and data component types.
 * Used where 1.21 codecs need registry ops but no datapack registry lookup is available, for instance the Gson based station layout loader.
 */
public final class BuiltinRegistryContext {
  private BuiltinRegistryContext() {}

  @Nullable
  private static TypedMap context;

  /** Gets the context */
  public static TypedMap get() {
    if (context == null) {
      context = ContextKey.lookupContext(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)).build();
    }
    return context;
  }
}
