package slimeknights.tconstruct.library.recipe.material;

import net.minecraft.core.HolderLookup;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.DynamicOps;
import lombok.Getter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import slimeknights.tconstruct.library.recipe.JsonRecipeSerializer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.tables.TinkerTables;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Shapeless recipe with a number of {@link slimeknights.tconstruct.library.recipe.ingredient.MaterialIngredient} and
 * {@link slimeknights.tconstruct.library.recipe.ingredient.MaterialValueIngredient} to set the materials of the result.
 */
public class ShapelessMaterialsRecipe extends ShapelessRecipe implements MaterialsCraftingTableRecipe {
  /** Number of parts to match */
  @Getter
  private final int partCount;
  /** List of additional materials to add beyond the parts */
  @Getter
  private final List<MaterialVariantId> extraMaterials;

  public ShapelessMaterialsRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients, int partCount, List<MaterialVariantId> extraMaterials) {
    super(group, category, result, ingredients);
    this.partCount = partCount;
    this.extraMaterials = extraMaterials;
  }

  public ShapelessMaterialsRecipe(ShapelessRecipe recipe, int partCount, List<MaterialVariantId> extraMaterials) {
    this(recipe.getGroup(), recipe.category(), recipe.result, recipe.getIngredients(), partCount, extraMaterials);
  }

  @Override
  public List<Ingredient> getParts() {
    return getIngredients();
  }

  /** Sets the material for the given stack */
  @Override
  public void setMaterial(ItemStack stack, MaterialVariantId material) {
    ShapedMaterialsRecipe.setMaterial(stack, material, extraMaterials);
  }

  @Override
  public ItemStack assemble(CraftingInput inventory, HolderLookup.Provider registryAccess) {
    return ShapedMaterialsRecipe.assemble(super.assemble(inventory, registryAccess), inventory, getIngredients(), partCount, false, extraMaterials);
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return TinkerTables.shapelessMaterialsRecipeSerializer.get();
  }

  public static class Serializer extends JsonRecipeSerializer<ShapelessMaterialsRecipe> {
    static final Loadable<List<MaterialVariantId>> EXTRA_MATERIALS = ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS;
    static final LoadableField<List<MaterialVariantId>,ShapelessMaterialsRecipe> MATERIAL_FIELD = EXTRA_MATERIALS.defaultField("extra_materials", List.of(), r -> r.extraMaterials);

    @SuppressWarnings("unchecked")
    private static com.mojang.serialization.MapCodec<ShapelessRecipe> vanillaCodec() {
      return (com.mojang.serialization.MapCodec<ShapelessRecipe>) RecipeSerializer.SHAPELESS_RECIPE.codec();
    }

    @Override
    protected ShapelessMaterialsRecipe fromJson(JsonObject json, DynamicOps<JsonElement> ops) {
      ShapelessRecipe vanilla = parse(vanillaCodec(), json, ops);
      int parts = json.has("parts") ? json.get("parts").getAsInt() : 0;
      if (parts < 1 || parts > vanilla.getIngredients().size()) {
        throw new JsonSyntaxException("Parts must be between 1 and the number of ingredients " + vanilla.getIngredients().size());
      }
      return new ShapelessMaterialsRecipe(vanilla, parts, MATERIAL_FIELD.get(json));
    }

    @Override
    protected JsonObject toJson(ShapelessMaterialsRecipe recipe, DynamicOps<JsonElement> ops) {
      JsonObject json = encode(vanillaCodec(), recipe, ops);
      json.addProperty("parts", recipe.partCount);
      MATERIAL_FIELD.serializeInto(recipe, json);
      return json;
    }

    @Override
    protected ShapelessMaterialsRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
      ShapelessRecipe recipe = RecipeSerializer.SHAPELESS_RECIPE.streamCodec().decode(buffer);
      return new ShapelessMaterialsRecipe(recipe, buffer.readByte(), MATERIAL_FIELD.decode(buffer));
    }

    @Override
    protected void toNetwork(RegistryFriendlyByteBuf buffer, ShapelessMaterialsRecipe recipe) {
      RecipeSerializer.SHAPELESS_RECIPE.streamCodec().encode(buffer, recipe);
      buffer.writeByte(recipe.partCount);
      MATERIAL_FIELD.encode(buffer, recipe);
    }
  }
}
