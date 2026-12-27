package slimeknights.tconstruct.library.recipe.fuel;

import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.recipe.input.NoItemInput;

/**
 * Inventory containing just a single fluid
 */
public interface IFluidContainer extends NoItemInput {
  /** PORT (DJ3 1.21.1): Mantle's NoItemInput reports empty, which makes RecipeManager#getRecipeFor skip fluid only inputs */
  @Override
  default boolean isEmpty() {
    return false;
  }

  /**
   * Gets the fluid contained in this inventory
   * @return  Contained fluid
   */
  Fluid getFluid();
}
