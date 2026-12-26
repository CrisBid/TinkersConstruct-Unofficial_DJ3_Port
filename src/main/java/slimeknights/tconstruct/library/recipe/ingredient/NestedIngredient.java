package slimeknights.tconstruct.library.recipe.ingredient;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;

import java.util.Arrays;
import java.util.stream.Stream;

/** Ingredient which wraps another ingredient. PORT (DJ3 1.21.1): now an {@link ICustomIngredient} */
public abstract class NestedIngredient implements ICustomIngredient {
  protected final Ingredient nested;

  protected NestedIngredient(Ingredient nested) {
    this.nested = nested;
  }

  /** Gets the nested ingredient */
  public Ingredient getNested() {
    return nested;
  }

  @Override
  public boolean test(ItemStack stack) {
    return nested.test(stack);
  }

  @Override
  public Stream<ItemStack> getItems() {
    return Arrays.stream(nested.getItems());
  }

  @Override
  public boolean isSimple() {
    return nested.isSimple();
  }
}
