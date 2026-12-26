package slimeknights.tconstruct.library.utils;

import net.minecraft.world.item.ArmorItem;

/**
 * PORT (DJ3 1.21.1): 1.21 added {@link ArmorItem.Type#BODY} for animal armor. Tinkers only ever handled the four player slots,
 * so use this instead of {@code slimeknights.tconstruct.library.utils.ArmorTypes.values()} to avoid registering and iterating body armor.
 */
public final class ArmorTypes {
  private ArmorTypes() {}

  private static final ArmorItem.Type[] PLAYER = { ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS };

  /** Player armor types, in the same order as 1.20's enum */
  public static ArmorItem.Type[] values() {
    return PLAYER.clone();
  }
}
