package slimeknights.tconstruct.library.recipe;

import net.minecraft.core.RegistryAccess;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 replaced IMultiRecipe with MultiNamedRecipe/MultiRecipeHolder (commit 9e692eeb), which pass the parent ID in.
 * Tinkers' nested recipes already carry their own IDs (see {@link TinkerRecipeId}), so the old contract is kept here for display (JEI, book).
 * @param <T>  Recipe type for the return
 */
public interface IMultiRecipe<T> {
  /**
   * Gets a list of recipes for display in JEI.
   * @param access  Registry access instance
   * @return  List of recipes
   */
  List<T> getRecipes(RegistryAccess access);
}
