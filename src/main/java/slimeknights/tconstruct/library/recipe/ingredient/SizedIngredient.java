package slimeknights.tconstruct.library.recipe.ingredient;

import lombok.Getter;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * Ingredient that requires a stack size.
 * PORT (DJ3 1.21.1): port of Mantle 1.20's {@code slimeknights.mantle.recipe.ingredient.SizedIngredient}, removed in Mantle 1.21 in favor of NeoForge's record.
 * Kept as the JSON format ("amount_needed" next to the ingredient) and API are used throughout Tinkers.
 */
public class SizedIngredient implements Predicate<ItemStack> {
  /** Empty sized ingredient, matching only empty stacks */
  public static final SizedIngredient EMPTY = new SizedIngredient(Ingredient.EMPTY, 0);
  /** Loadable instance */
  public static final RecordLoadable<SizedIngredient> LOADABLE = RecordLoadable.create(
    Loadables.ITEM_INGREDIENT_NONEMPTY.tryDirectField("ingredient", SizedIngredient::getIngredient, "amount_needed"),
    IntLoadable.FROM_ONE.defaultField("amount_needed", 1, SizedIngredient::getAmountNeeded),
    SizedIngredient::new);

  /** Ingredient to compare the stack against */
  @Getter
  private final Ingredient ingredient;
  /** Minimum count required */
  @Getter
  private final int amountNeeded;
  /** Cached list of matching stacks */
  private List<ItemStack> matchingStacks;

  protected SizedIngredient(Ingredient ingredient, int amountNeeded) {
    this.ingredient = ingredient;
    this.amountNeeded = amountNeeded;
  }

  /** Creates a sized ingredient */
  public static SizedIngredient of(Ingredient ingredient, int amountNeeded) {
    return new SizedIngredient(ingredient, amountNeeded);
  }

  /** Creates a sized ingredient with a size of 1 */
  public static SizedIngredient of(Ingredient ingredient) {
    return of(ingredient, 1);
  }

  /** Creates a sized ingredient matching the given items */
  public static SizedIngredient fromItems(int amountNeeded, ItemLike... items) {
    return of(Ingredient.of(items), amountNeeded);
  }

  /** Creates a sized ingredient matching the given items */
  public static SizedIngredient fromItems(ItemLike... items) {
    return fromItems(1, items);
  }

  /** Creates a sized ingredient matching the given tag */
  public static SizedIngredient fromTag(TagKey<Item> tag, int amountNeeded) {
    return of(Ingredient.of(tag), amountNeeded);
  }

  /** Creates a sized ingredient matching the given tag */
  public static SizedIngredient fromTag(TagKey<Item> tag) {
    return fromTag(tag, 1);
  }

  @Override
  public boolean test(ItemStack stack) {
    return stack.getCount() >= amountNeeded && ingredient.test(stack);
  }

  /** Checks if the ingredient is empty */
  public boolean isEmpty() {
    return ingredient.isEmpty();
  }

  /** Gets a list of matching stacks for display, sized to the amount needed */
  public List<ItemStack> getMatchingStacks() {
    if (matchingStacks == null) {
      matchingStacks = Arrays.stream(ingredient.getItems()).map(stack -> stack.getCount() != amountNeeded ? stack.copyWithCount(amountNeeded) : stack).toList();
    }
    return matchingStacks;
  }
}
