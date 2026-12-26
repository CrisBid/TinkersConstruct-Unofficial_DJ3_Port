package slimeknights.tconstruct.plugin.jei.util;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): formato antigo (JEI 15) de extensao de crafting, uma instancia por receita.
 * O JEI 19 usa uma extensao sem estado que recebe o {@code RecipeHolder}; {@link CraftingExtensionAdapter} faz a ponte.
 */
public interface LegacyCraftingExtension {
  /** Width of the recipe, 0 or less for shapeless */
  default int getWidth() {
    return 0;
  }

  /** Height of the recipe, 0 or less for shapeless */
  default int getHeight() {
    return 0;
  }

  /** Called by the adapter with the recipe holder ID */
  default void setRecipeId(ResourceLocation id) {}

  /** Sets the recipe in the layout */
  void setRecipe(IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses);

  /** Called when the displayed ingredients change */
  default void onDisplayedIngredientsUpdate(List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {}

  /** Adds extra widgets such as text and tooltips */
  default void createRecipeExtras(IRecipeExtrasBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {}
}
