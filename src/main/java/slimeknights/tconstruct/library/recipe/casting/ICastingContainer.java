package slimeknights.tconstruct.library.recipe.casting;

import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.material.Fluid;
import slimeknights.tconstruct.library.recipe.ISingleStackContainer;

import javax.annotation.Nullable;

/**
 * Inventory containing a single item and a fluid
 */
public interface ICastingContainer extends ISingleStackContainer {
  /**
   * Gets the contained fluid in this inventory
   * @return  Contained fluid
   */
  Fluid getFluid();

  /**
   * PORT (DJ3 1.21.1): RecipeManager#getRecipeFor skips inputs where {@code isEmpty()} is true, and the default only checks items.
   * Casting without a cast (basins, bucket-less tables) has no item but still has a fluid, so it is never empty.
   */
  @Override
  default boolean isEmpty() {
    return false;
  }

  /**
   * Gets the NBT for the contained fluid
   * @return  Fluid's NBT
   */
  /** PORT (DJ3 1.21.1): fluid NBT became data components */
  default DataComponentPatch getFluidComponents() {
    return DataComponentPatch.EMPTY;
  }

  /** Gets the potion contained in the fluid, if any */
  @Nullable
  default String getFluidPotionId() {
    // patch entries are null when unset and empty when removed
    java.util.Optional<? extends PotionContents> entry = getFluidComponents().get(DataComponents.POTION_CONTENTS);
    if (entry == null || entry.isEmpty()) {
      return null;
    }
    PotionContents contents = entry.get();
    return contents.potion().flatMap(holder -> holder.unwrapKey()).map(key -> key.location().toString()).orElse(null);
  }
}
