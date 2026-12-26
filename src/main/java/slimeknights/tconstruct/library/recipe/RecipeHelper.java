package slimeknights.tconstruct.library.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;
import java.util.Optional;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 removed its RecipeHelper (commit 9e692eeb). These are the helpers Tinkers uses, adapted to {@link RecipeHolder}.
 */
public final class RecipeHelper {
  private RecipeHelper() {}

  /** Gets a recipe by name, filtered by class */
  public static <C> Optional<C> getRecipe(RecipeManager manager, ResourceLocation name, Class<C> clazz) {
    return manager.byKey(name).map(RecipeHolder::value).filter(clazz::isInstance).map(clazz::cast);
  }

  /** Gets all recipes of a type, filtered by class */
  public static <I extends RecipeInput, T extends Recipe<I>, C> List<C> getRecipes(RecipeManager manager, RecipeType<T> type, Class<C> clazz) {
    return manager.getAllRecipesFor(type).stream().map(RecipeHolder::value).filter(clazz::isInstance).map(clazz::cast).toList();
  }
}
