package slimeknights.tconstruct.library.recipe;

import slimeknights.tconstruct.library.recipe.TypeAwareRecipeSerializer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import slimeknights.mantle.data.loadable.field.RecordField;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.mantle.util.typed.TypedMapBuilder;

import java.util.function.Supplier;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 removed its TypeAwareRecipeSerializer (commit 69c6b4bd). Tinkers relies on it in dozens of recipes
 * that share a class between several recipe types (casting basin/table, etc), so it lives here now.
 */
public interface TypeAwareRecipeSerializer<T extends Recipe<?>> extends RecipeSerializer<T> {
  /** Field to fetch the serializer in a recipe loadable, replacing Mantle's former {@code TypeAwareRecipeSerializer.TYPED_SERIALIZER} */
  RecordField<TypeAwareRecipeSerializer<?>,Object> TYPED_SERIALIZER = LoadableRecipeSerializer.SERIALIZER.mappedField((serializer, error) -> {
    if (serializer instanceof TypeAwareRecipeSerializer<?> typed) {
      return typed;
    }
    throw error.create("Recipe serializer " + serializer + " is not type aware");
  });

  /** Gets the type of this recipe */
  RecipeType<?> getType();

  /** Creates a type aware serializer from a loadable */
  static <T extends R, R extends Recipe<?>> TypeAwareRecipeSerializer<T> of(RecordLoadable<T> loadable, Supplier<? extends RecipeType<R>> type) {
    return new Impl<>(loadable, type);
  }

  /** Implementation */
  class Impl<T extends Recipe<?>> extends LoadableRecipeSerializer<T> implements TypeAwareRecipeSerializer<T> {
    private final Supplier<? extends RecipeType<?>> type;

    protected Impl(RecordLoadable<T> loadable, Supplier<? extends RecipeType<?>> type) {
      super(loadable);
      this.type = type;
    }

    @Override
    public void accept(TypedMapBuilder builder) {
      super.accept(builder);
      builder.put(TYPE, type.get());
    }

    @Override
    public RecipeType<?> getType() {
      return type.get();
    }
  }
}
