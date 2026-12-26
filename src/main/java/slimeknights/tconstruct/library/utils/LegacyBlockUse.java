package slimeknights.tconstruct.library.utils;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;

/**
 * PORT (DJ3 1.21.1): {@code Block#use} was split into {@code useItemOn} and {@code useWithoutItem}. Tinkers blocks keep their 1.20 logic in
 * {@code useLegacy}, called from {@code useItemOn} for every hand. A pass skips the default block interaction (which would call the logic again)
 * and lets the item be used, same as a pass from {@code use} in 1.20.
 */
public final class LegacyBlockUse {
  private LegacyBlockUse() {}

  /** Converts a 1.20 use result into an item interaction result */
  public static ItemInteractionResult toItemResult(InteractionResult result) {
    return switch (result) {
      case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
      case CONSUME -> ItemInteractionResult.CONSUME;
      case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
      case FAIL -> ItemInteractionResult.FAIL;
      case PASS -> ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    };
  }
}
