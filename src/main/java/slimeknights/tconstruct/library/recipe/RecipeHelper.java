package slimeknights.tconstruct.library.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import slimeknights.tconstruct.TConstruct;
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

  /** Gets a list of all recipes from the given holders, expanding multi recipes. Intended for use in recipe display such as JEI */
  public static <C> List<C> getJEIRecipes(RegistryAccess access, Stream<? extends RecipeHolder<?>> recipes, Class<C> clazz) {
    return recipes
      .sorted((r1, r2) -> {
        // if one is multi, and the other not, the multi recipe is larger
        boolean m1 = r1.value() instanceof IMultiRecipe<?>;
        boolean m2 = r2.value() instanceof IMultiRecipe<?>;
        if (m1 && !m2) return 1;
        if (!m1 && m2) return -1;
        // fall back to recipe ID
        return r1.id().compareTo(r2.id());
      })
      .flatMap(holder -> {
        // if its a multi recipe, extract child recipes and stream those
        if (holder.value() instanceof IMultiRecipe<?> multi) {
          try {
            return multi.getRecipes(access).stream().map(r -> (Object) r);
          } catch (Exception e) {
            TConstruct.LOG.error("Failed to fetch JEI recipes for multi recipe {} ({})", holder.id(), holder.value(), e);
            return Stream.empty();
          }
        }
        return Stream.of((Object) holder.value());
      })
      .filter(clazz::isInstance)
      .map(clazz::cast)
      // PORT (DJ3 1.21.1): callers add to the list (e.g. JEI default entity melting), Stream.toList is immutable
      .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
  }

  /** Gets a list of all recipes from the manager, expanding multi recipes. Intended for use in recipe display such as JEI */
  public static <I extends RecipeInput, T extends Recipe<I>, C> List<C> getJEIRecipes(RegistryAccess access, RecipeManager manager, RecipeType<T> type, Class<C> clazz) {
    return getJEIRecipes(access, manager.getAllRecipesFor(type).stream(), clazz);
  }
}
