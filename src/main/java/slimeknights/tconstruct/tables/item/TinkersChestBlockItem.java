package slimeknights.tconstruct.tables.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import slimeknights.tconstruct.tables.block.entity.chest.TinkersChestBlockEntity;

/**
 * Dyeable chest block.
 * PORT (DJ3 1.21.1): {@code DyeableLeatherItem} is gone, the color is the {@link DataComponents#DYED_COLOR} component.
 * The block entity reads it through implicit components, and the item needs the {@code minecraft:dyeable} tag for the dye recipe.
 */
public class TinkersChestBlockItem extends BlockItem {
  public TinkersChestBlockItem(Block blockIn, Properties builder) {
    super(blockIn, builder);
  }

  /** Gets the color of the given chest stack */
  public static int getColor(ItemStack stack) {
    DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
    return dyed != null ? dyed.rgb() : TinkersChestBlockEntity.DEFAULT_COLOR;
  }

  /** Sets the color of the given chest stack */
  public static ItemStack setColor(ItemStack stack, int color) {
    stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
    return stack;
  }
}
