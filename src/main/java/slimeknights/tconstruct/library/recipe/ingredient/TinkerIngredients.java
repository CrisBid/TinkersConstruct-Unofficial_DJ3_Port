package slimeknights.tconstruct.library.recipe.ingredient;

import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.recipe.ingredient.IngredientHelper;
import slimeknights.tconstruct.TConstruct;


/**
 * PORT (DJ3 1.21.1): custom ingredients are registered {@link IngredientType}s in 1.21 instead of {@code CraftingHelper.register} serializers.
 */
public final class TinkerIngredients {
  private TinkerIngredients() {}

  private static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, TConstruct.MOD_ID);

  public static final DeferredHolder<IngredientType<?>,IngredientType<NoContainerIngredient>> NO_CONTAINER = INGREDIENT_TYPES.register("no_container", () -> IngredientHelper.itemType(NoContainerIngredient.LOADER));
  public static final DeferredHolder<IngredientType<?>,IngredientType<BlockTagIngredient>> BLOCK_TAG = INGREDIENT_TYPES.register("block_tag", () -> IngredientHelper.itemType(BlockTagIngredient.LOADER));
  public static final DeferredHolder<IngredientType<?>,IngredientType<InstrumentIngredient>> INSTRUMENT = INGREDIENT_TYPES.register("instrument", () -> IngredientHelper.itemType(InstrumentIngredient.LOADER));
  public static final DeferredHolder<IngredientType<?>,IngredientType<MaterialIngredient>> MATERIAL = INGREDIENT_TYPES.register("material", () -> IngredientHelper.itemType(MaterialIngredient.LOADER));
  public static final DeferredHolder<IngredientType<?>,IngredientType<MaterialValueIngredient>> MATERIAL_VALUE = INGREDIENT_TYPES.register("material_value", () -> IngredientHelper.itemType(MaterialValueIngredient.LOADER));
  public static final DeferredHolder<IngredientType<?>,IngredientType<ToolHookIngredient>> TOOL_HOOK = INGREDIENT_TYPES.register("tool_hook", () -> IngredientHelper.itemType(ToolHookIngredient.LOADER));
  public static final DeferredHolder<IngredientType<?>,IngredientType<ItemNameIngredient>> ITEM_NAME = INGREDIENT_TYPES.register("item_name", () -> IngredientHelper.itemType(ItemNameIngredient.LOADER));

  /** Registers the ingredient types */
  public static void register(IEventBus bus) {
    INGREDIENT_TYPES.register(bus);
  }

  /** Field for the nested ingredient in {@link NestedIngredient} */
  static <T extends NestedIngredient> LoadableField<Ingredient,T> nestedField() {
    return Loadables.ITEM_INGREDIENT_NONEMPTY.requiredField("match", i -> i.nested);
  }

  /** Gets the custom ingredient of the given type inside an ingredient, or null if it is not that type */
  @SuppressWarnings("unchecked")
  public static <T extends ICustomIngredient> T getCustom(Ingredient ingredient, Class<T> clazz) {
    ICustomIngredient custom = ingredient.getCustomIngredient();
    return clazz.isInstance(custom) ? (T) custom : null;
  }

}
