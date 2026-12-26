package slimeknights.tconstruct.library.data.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.data.recipes.RecipeOutput;

/**
 * Recipe output adding data to the result of crafting recipes.
 * PORT (DJ3 1.21.1): NBT is now a data component patch, applied directly to the result stack of the recipe.
 */
public final class CraftingNBTWrapper {
  private CraftingNBTWrapper() {}

  /** Wraps the given output to add components to the result */
  public static RecipeOutput wrap(RecipeOutput base, DataComponentPatch components) {
    return new MappingRecipeOutput(base, (id, recipe) -> {
      // vanilla crafting recipes return their actual result stack, so modifying it updates the recipe
      recipe.getResultItem(RegistryAccess.EMPTY).applyComponents(components);
      return recipe;
    });
  }
}
