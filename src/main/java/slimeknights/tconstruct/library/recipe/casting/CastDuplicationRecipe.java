package slimeknights.tconstruct.library.recipe.casting;

import slimeknights.mantle.data.loadable.Loadables;
import net.minecraft.core.HolderLookup;
import slimeknights.tconstruct.library.recipe.TinkerRecipeId;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.recipe.IMultiRecipe;
import slimeknights.mantle.recipe.helper.ItemOutput;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.tconstruct.library.recipe.TypeAwareRecipeSerializer;
import slimeknights.tconstruct.library.recipe.ingredient.FluidIngredient;

import java.util.List;

/** Recipe which duplicates the input cast using a fluid */
public class CastDuplicationRecipe extends ItemCastingRecipe implements IMultiRecipe<IDisplayableCastingRecipe> {
  public static final RecordLoadable<CastDuplicationRecipe> LOADER = RecordLoadable.create(
    TypeAwareRecipeSerializer.TYPED_SERIALIZER, TinkerRecipeId.FIELD,
    LoadableRecipeSerializer.RECIPE_GROUP,
    Loadables.ITEM_INGREDIENT_NONEMPTY.requiredField("cast", CastDuplicationRecipe::getCast),
    FLUID_FIELD, COOLING_TIME_FIELD,
    CastDuplicationRecipe::new);

  public CastDuplicationRecipe(TypeAwareRecipeSerializer<?> serializer, ResourceLocation id, String group, Ingredient cast, FluidIngredient fluid, int coolingTime) {
    super(serializer, id, group, cast, fluid, ItemOutput.EMPTY, coolingTime, false, false);
  }

  @Override
  public ItemStack assemble(ICastingContainer inv, HolderLookup.Provider access) {
    return inv.getStack().copy();
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider access) {
    ItemStack[] items = getCast().getItems();
    return items.length == 0 ? ItemStack.EMPTY : items[0];
  }

  /* JEI */
  private List<IDisplayableCastingRecipe> displayRecipes = null;

  @Override
  public List<IDisplayableCastingRecipe> getRecipes(RegistryAccess access) {
    if (displayRecipes == null) {
      List<ItemStack> casts = List.of(getCast().getItems());
      displayRecipes = List.of(DisplayCastingRecipe.from(this)
        .casts(casts).results(casts).linkCastToOutput()
        .fluids(fluid.getFluids())
        .coolingTime(coolingTime)
        .build());
    }
    return displayRecipes;
  }
}
