package slimeknights.tconstruct.library.recipe;

import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.recipe.input.SingleItemInput;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 replaced its ISingleStackContainer with {@link SingleItemInput} (commit bb339ef4).
 * This keeps the {@link #getStack()} name used all over Tinkers.
 */
public interface ISingleStackContainer extends SingleItemInput {
  /** Gets the contained stack */
  ItemStack getStack();

  @Override
  default ItemStack getItem() {
    return getStack();
  }
}
