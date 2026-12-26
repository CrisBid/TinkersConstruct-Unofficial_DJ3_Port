package slimeknights.tconstruct.library.utils;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * PORT (DJ3 1.21.1): replacements for the {@link FriendlyByteBuf} item, ingredient and fluid helpers removed in 1.21.
 * Their stream codecs need a {@link RegistryFriendlyByteBuf}; every play packet and every Mantle loadable receives one,
 * so the existing {@link FriendlyByteBuf} signatures are kept and the buffer is cast.
 */
public final class BufferHelper {
  private BufferHelper() {}

  /** Casts the buffer to a registry buffer, failing clearly if a plain buffer slipped through */
  public static RegistryFriendlyByteBuf registry(FriendlyByteBuf buffer) {
    if (buffer instanceof RegistryFriendlyByteBuf registry) {
      return registry;
    }
    throw new IllegalArgumentException("Expected a registry friendly buffer, got " + buffer.getClass());
  }

  /** Replacement for {@code FriendlyByteBuf#readItem()} */
  public static ItemStack readItem(FriendlyByteBuf buffer) {
    return ItemStack.OPTIONAL_STREAM_CODEC.decode(registry(buffer));
  }

  /** Replacement for {@code FriendlyByteBuf#writeItem(ItemStack)} */
  public static void writeItem(FriendlyByteBuf buffer, ItemStack stack) {
    ItemStack.OPTIONAL_STREAM_CODEC.encode(registry(buffer), stack);
  }

  /** Replacement for {@code Ingredient.fromNetwork(FriendlyByteBuf)} */
  public static Ingredient readIngredient(FriendlyByteBuf buffer) {
    return Ingredient.CONTENTS_STREAM_CODEC.decode(registry(buffer));
  }

  /** Replacement for {@code Ingredient#toNetwork(FriendlyByteBuf)} */
  public static void writeIngredient(FriendlyByteBuf buffer, Ingredient ingredient) {
    Ingredient.CONTENTS_STREAM_CODEC.encode(registry(buffer), ingredient);
  }

  /** Replacement for {@code FriendlyByteBuf#readFluidStack()} */
  public static FluidStack readFluid(FriendlyByteBuf buffer) {
    return FluidStack.OPTIONAL_STREAM_CODEC.decode(registry(buffer));
  }

  /** Replacement for {@code FriendlyByteBuf#writeFluidStack(FluidStack)} / {@code FluidStack#writeToPacket} */
  public static void writeFluid(FriendlyByteBuf buffer, FluidStack fluid) {
    FluidStack.OPTIONAL_STREAM_CODEC.encode(registry(buffer), fluid);
  }
}
