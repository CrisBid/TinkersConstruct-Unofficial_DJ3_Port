package slimeknights.tconstruct.library.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 loadables require {@link ContextKey#REGISTRY_LOOKUP} to serialize registry backed values (item stacks, holders, components).
 * Rather than changing the constructor of every data provider, the datagen registry lookup is stored here during {@code GatherDataEvent} and fetched when providers run.
 */
public final class DatagenContext {
  private DatagenContext() {}

  @Nullable
  private static CompletableFuture<HolderLookup.Provider> lookupFuture;
  @Nullable
  private static TypedMap context;
  @Nullable
  private static DynamicOps<JsonElement> ops;

  /** Sets the lookup used for datagen, call during gather data */
  public static void setLookup(CompletableFuture<HolderLookup.Provider> lookup) {
    lookupFuture = lookup;
    context = null;
    ops = null;
  }

  /** Gets the registry lookup, blocking until it is available */
  public static HolderLookup.Provider lookup() {
    if (lookupFuture == null) {
      throw new IllegalStateException("Datagen registry lookup not set, was DatagenContext.setLookup called during GatherDataEvent?");
    }
    return lookupFuture.join();
  }

  /** Gets the serialization context containing the registry lookup */
  public static TypedMap get() {
    if (context == null) {
      context = ContextKey.lookupContext(lookup()).build();
    }
    return context;
  }

  /** Gets JSON dynamic ops with registry access */
  public static DynamicOps<JsonElement> ops() {
    if (ops == null) {
      ops = lookup().createSerializationContext(JsonOps.INSTANCE);
    }
    return ops;
  }
}
