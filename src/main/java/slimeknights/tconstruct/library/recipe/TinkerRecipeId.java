package slimeknights.tconstruct.library.recipe;

import slimeknights.tconstruct.library.recipe.TinkerRecipeId;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.data.loadable.ErrorFactory;
import slimeknights.mantle.data.loadable.field.ContextField;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.RecordField;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * PORT (DJ3 1.21.1): in 1.21 recipes no longer know their own ID, only {@link net.minecraft.world.item.crafting.RecipeHolder} does.
 * Tinkers' recipes use their ID extensively, so we keep the field and fill it during parsing. The ID being parsed is published here by
 * {@link slimeknights.tconstruct.mixin.RecipeManagerMixin} (JSON load) and {@link slimeknights.tconstruct.mixin.RecipeHolderMixin} (network sync).
 */
public final class TinkerRecipeId {
  private TinkerRecipeId() {}

  private static final ThreadLocal<ResourceLocation> CURRENT = new ThreadLocal<>();

  /** Field to use in place of {@code TinkerRecipeId.FIELD} in recipe loadables */
  public static final RecordField<ResourceLocation,Object> FIELD = new ContextField<>() {
    @Override
    public ResourceLocation get(TypedMap context, ErrorFactory error) {
      ResourceLocation id = context.get(ContextKey.ID);
      if (id == null) {
        id = CURRENT.get();
      }
      if (id == null) {
        throw error.create("Unable to determine recipe ID, recipe parsed outside the recipe manager or network sync");
      }
      return id;
    }
  };

  /** Gets the ID currently being parsed */
  @Nullable
  public static ResourceLocation current() {
    return CURRENT.get();
  }

  /** Sets the ID being parsed, returning the previous value */
  @Nullable
  public static ResourceLocation set(@Nullable ResourceLocation id) {
    ResourceLocation previous = CURRENT.get();
    if (id == null) {
      CURRENT.remove();
    } else {
      CURRENT.set(id);
    }
    return previous;
  }

  /** Runs the given parser with the ID set */
  public static <T> T withId(ResourceLocation id, Supplier<T> parser) {
    ResourceLocation previous = set(id);
    try {
      return parser.get();
    } finally {
      set(previous);
    }
  }
}
