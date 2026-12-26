package slimeknights.tconstruct.library.recipe.ingredient;

import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import java.util.stream.Stream;

/**
 * Ingredient matching an item by name, which may not be registered during datagen.
 * PORT (DJ3 1.21.1): replacement for Mantle's ItemNameIngredient, removed in Mantle 1.21. Pair with an ItemExistsCondition.
 */
public record ItemNameIngredient(ResourceLocation name) implements ICustomIngredient {
  public static final RecordLoadable<ItemNameIngredient> LOADER = RecordLoadable.create(Loadables.RESOURCE_LOCATION.requiredField("item", ItemNameIngredient::name), ItemNameIngredient::new);

  /** Creates an ingredient matching any of the given names */
  public static Ingredient from(ResourceLocation... names) {
    if (names.length == 1) {
      return from(names[0]);
    }
    return CompoundIngredient.of(java.util.Arrays.stream(names).map(ItemNameIngredient::from).toArray(Ingredient[]::new));
  }

  /** Creates an ingredient for the given name */
  public static Ingredient from(ResourceLocation name) {
    return new ItemNameIngredient(name).toVanilla();
  }

  @Override
  public boolean test(ItemStack stack) {
    return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(name);
  }

  @Override
  public Stream<ItemStack> getItems() {
    return BuiltInRegistries.ITEM.getOptional(name).stream().map(ItemStack::new);
  }

  @Override
  public boolean isSimple() {
    return true;
  }

  @Override
  public IngredientType<?> getType() {
    return TinkerIngredients.ITEM_NAME.get();
  }
}
