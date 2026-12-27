package slimeknights.tconstruct.library.utils;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import slimeknights.mantle.client.SafeClientAccess;

/**
 * PORT (DJ3 1.21.1): item stacks and many other objects need a {@link net.minecraft.core.HolderLookup.Provider} to read or write NBT in 1.21,
 * as their components may reference datapack registries such as enchantments. Tinkers stores stacks inside tool NBT where no provider is
 * passed along, so this fetches the current one: the running server, else the client level, else the builtin registries.
 */
public final class RegistryAccessHelper {
  private RegistryAccessHelper() {}

  /** Gets the best available registry access */
  public static RegistryAccess get() {
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server != null) {
      return server.registryAccess();
    }
    // datagen runs with the client dist but without a Minecraft instance, which breaks SafeClientAccess
    if (net.neoforged.neoforge.data.loading.DatagenModLoader.isRunningDataGen()) {
      return slimeknights.mantle.util.RegistryHelper.BUILTIN_REGISTRY_ACCESS;
    }
    return SafeClientAccess.getRegistryAccess();
  }

  /** Reads an item stack from NBT, replacing the removed {@code ItemStack.of(CompoundTag)} */
  public static ItemStack readStack(CompoundTag tag) {
    return ItemStack.parseOptional(get(), tag);
  }

  /** Writes an item stack to NBT, replacing the removed {@code ItemStack#save(CompoundTag)}. Empty stacks write an empty tag. */
  public static CompoundTag writeStack(ItemStack stack) {
    if (stack.isEmpty()) {
      return new CompoundTag();
    }
    Tag tag = stack.save(get());
    return tag instanceof CompoundTag compound ? compound : new CompoundTag();
  }

  /** Writes an item stack into the given tag */
  public static CompoundTag writeStack(ItemStack stack, CompoundTag tag) {
    tag.merge(writeStack(stack));
    return tag;
  }

  /**
   * Resolves a key in a datapack registry, such as an enchantment, using {@link #get()}.
   * @return  Holder, or empty if the registry or the key is missing
   */
  public static <T> Optional<Holder.Reference<T>> holder(ResourceKey<T> key) {
    ResourceKey<? extends Registry<T>> registry = ResourceKey.createRegistryKey(key.registry());
    return get().lookup(registry).flatMap(lookup -> lookup.get(key));
  }
}
