package slimeknights.tconstruct.plugin.jei.util;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Function;

/**
 * PORT (DJ3 1.21.1): adapta extensoes por receita ({@link LegacyCraftingExtension}) para a API do JEI 19.
 * Cada receita ganha sua extensao na primeira consulta, guardada num cache fraco.
 */
public class CraftingExtensionAdapter<R extends CraftingRecipe> implements ICraftingCategoryExtension<R> {
  /** Marker for recipes the factory rejected */
  private static final LegacyCraftingExtension INVALID = (builder, helper, focuses) -> {};

  private final Function<R, ? extends LegacyCraftingExtension> factory;
  private final Map<RecipeHolder<R>, LegacyCraftingExtension> cache = Collections.synchronizedMap(new WeakHashMap<>());

  public CraftingExtensionAdapter(Function<R, ? extends LegacyCraftingExtension> factory) {
    this.factory = factory;
  }

  /** Gets the extension for the given recipe, or null if the factory rejected it */
  @Nullable
  private LegacyCraftingExtension get(RecipeHolder<R> holder) {
    LegacyCraftingExtension extension = cache.computeIfAbsent(holder, h -> {
      LegacyCraftingExtension created = factory.apply(h.value());
      if (created == null) {
        return INVALID;
      }
      created.setRecipeId(h.id());
      return created;
    });
    return extension == INVALID ? null : extension;
  }

  @Override
  public boolean isHandled(RecipeHolder<R> holder) {
    return get(holder) != null;
  }

  @Override
  public int getWidth(RecipeHolder<R> holder) {
    LegacyCraftingExtension extension = get(holder);
    return extension != null ? extension.getWidth() : 0;
  }

  @Override
  public int getHeight(RecipeHolder<R> holder) {
    LegacyCraftingExtension extension = get(holder);
    return extension != null ? extension.getHeight() : 0;
  }

  @Override
  public Optional<ResourceLocation> getRegistryName(RecipeHolder<R> holder) {
    return Optional.of(holder.id());
  }

  @Override
  public void setRecipe(RecipeHolder<R> holder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
    LegacyCraftingExtension extension = get(holder);
    if (extension != null) {
      extension.setRecipe(builder, craftingGridHelper, focuses);
    }
  }

  @Override
  public void createRecipeExtras(RecipeHolder<R> holder, IRecipeExtrasBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
    LegacyCraftingExtension extension = get(holder);
    if (extension != null) {
      extension.createRecipeExtras(builder, craftingGridHelper, focuses);
    }
  }

  @Override
  public void onDisplayedIngredientsUpdate(RecipeHolder<R> holder, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {
    LegacyCraftingExtension extension = get(holder);
    if (extension != null) {
      extension.onDisplayedIngredientsUpdate(recipeSlots, focuses);
    }
  }
}
