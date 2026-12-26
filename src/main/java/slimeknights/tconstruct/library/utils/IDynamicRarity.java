package slimeknights.tconstruct.library.utils;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * PORT (DJ3 1.21.1): {@code Item#getRarity(ItemStack)} was removed in 1.21, rarity became the {@code RARITY} data component.
 * Items implementing this interface compute their rarity from the stack, applied by {@link slimeknights.tconstruct.mixin.ItemStackMixin}.
 * As in 1.20, the returned rarity replaces the vanilla value entirely, including the enchantment upgrade.
 */
public interface IDynamicRarity {
  /** Gets the rarity for the given stack */
  Rarity getRarity(ItemStack stack);
}
