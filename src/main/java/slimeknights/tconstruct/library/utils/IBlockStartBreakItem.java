package slimeknights.tconstruct.library.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * PORT (DJ3 1.21.1): NeoForge 21.1 removed {@code IItemExtension#onBlockStartBreak}. This interface restores it through
 * {@link slimeknights.tconstruct.mixin.ServerPlayerGameModeMixin}, called at the same point as Forge 1.20: after the break event passed.
 */
public interface IBlockStartBreakItem {
  /**
   * Called before a block is broken by the player holding this item in the main hand.
   * @return true to prevent vanilla from breaking the block, as the item handled it.
   */
  boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player);
}
