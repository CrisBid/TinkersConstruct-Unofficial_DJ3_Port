package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Capability provider for tool stacks, returns the proper cap for the tool's modifiers.
 * <p>
 * PORT (DJ3 1.21.1): NeoForge 1.21 has no per-stack capability provider objects. Item capabilities are registered per item in
 * {@link RegisterCapabilitiesEvent} and queried on every call, so this is now a static registry. Each query builds a {@link ToolStack}
 * view of the stack; edits through it are mirrored on the stack as the tinkers tag is shared (see {@code TinkerItemData}).
 */
public final class ToolCapabilityProvider {
  private ToolCapabilityProvider() {}

  private static final List<IToolCapabilityProvider> PROVIDERS = new ArrayList<>();
  private static final Set<ItemCapability<?,Void>> CAPABILITIES = new LinkedHashSet<>();

  /**
   * Registers a tool capability provider.
   * @param provider      Provider instance
   * @param capabilities  All capabilities the provider may return, they are registered on every modifiable item
   */
  @SafeVarargs
  public static void register(IToolCapabilityProvider provider, ItemCapability<?,Void>... capabilities) {
    PROVIDERS.add(provider);
    CAPABILITIES.addAll(List.of(capabilities));
  }

  /** Gets the capability from the first provider that supports it */
  @Nullable
  public static <T> T getCapability(ItemStack stack, ItemCapability<T,Void> cap) {
    if (PROVIDERS.isEmpty()) {
      return null;
    }
    ToolStack tool = ToolStack.from(stack);
    for (IToolCapabilityProvider provider : PROVIDERS) {
      T result = provider.getCapability(stack, tool, cap);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

  /** Registers all provided capabilities on every modifiable item. Call after all providers are registered. */
  public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    Item[] items = BuiltInRegistries.ITEM.stream().filter(item -> item instanceof IModifiable).toArray(Item[]::new);
    if (items.length > 0) {
      for (ItemCapability<?,Void> cap : CAPABILITIES) {
        registerItems(event, cap, items);
      }
    }
  }

  /** Helper to capture the capability generic */
  private static <T> void registerItems(RegisterCapabilitiesEvent event, ItemCapability<T,Void> cap, Item[] items) {
    event.registerItem(cap, (stack, context) -> getCapability(stack, cap), items);
  }

  /** Interface to get a capability on a tool */
  public interface IToolCapabilityProvider {
    /**
     * Gets a capability on the given tool
     * @param stack  Stack containing the tool, changes to the tool are reflected on the stack
     * @param tool   Tool view of the stack
     * @param cap    Capability requested
     * @return Capability instance, or null if not supported
     */
    @Nullable
    <T> T getCapability(ItemStack stack, IToolStackView tool, ItemCapability<T,Void> cap);
  }
}
