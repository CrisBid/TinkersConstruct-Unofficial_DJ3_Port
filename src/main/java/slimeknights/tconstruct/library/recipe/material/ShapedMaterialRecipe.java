package slimeknights.tconstruct.library.recipe.material;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.JsonRecipeSerializer;
import slimeknights.tconstruct.library.recipe.TinkerRecipeId;
import slimeknights.tconstruct.library.recipe.ingredient.MaterialValueIngredient;
import slimeknights.tconstruct.library.recipe.ingredient.TinkerIngredients;
import slimeknights.tconstruct.tables.TinkerTables;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Shaped recipe with a number of {@link MaterialValueIngredient} to set the material of the result.
 * @deprecated use {@link ShapedMaterialsRecipe}
 */
@Deprecated
public class ShapedMaterialRecipe extends ShapedRecipe {
  /** Cached material ingredient */
  private MaterialValueIngredient material;
  private final List<MaterialVariantId> extraMaterials;
  /** ID for error logging, null if unknown */
  @Nullable
  private final ResourceLocation id;

  public ShapedMaterialRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, List<MaterialVariantId> extraMaterials) {
    super(group, category, pattern, result, showNotification);
    this.extraMaterials = extraMaterials;
    this.id = TinkerRecipeId.current();
  }

  public ShapedMaterialRecipe(ShapedRecipe recipe, List<MaterialVariantId> extraMaterials) {
    this(recipe.getGroup(), recipe.category(), recipe.pattern, recipe.result, recipe.showNotification(), extraMaterials);
  }

  /** Gets the material ingredient for this recipe */
  @Nullable
  public MaterialValueIngredient getMaterial() {
    if (material == null) {
      // assume all material ingredients match the same stat type
      for (Ingredient ingredient : getIngredients()) {
        // collect all ingredients that match
        MaterialValueIngredient materialValue = TinkerIngredients.getCustom(ingredient, MaterialValueIngredient.class);
        if (materialValue != null) {
          if (material == null) {
            material = materialValue;
          } else {
            // ensure the stat type matches, and expand the range
            material = material.merge(materialValue);
          }
        }
      }
      // if we found no materials, that is also an issue
      if (material == null) {
        TConstruct.LOG.error("No material ingredient found for material shaped recipe {}, this indicates a broken recipe", id);
      }
    }
    return material;
  }

  /** Finds the material in the inventory */
  @Nullable
  private MaterialVariantId findMaterial(CraftingInput inventory) {
    MaterialValueIngredient material = getMaterial();
    if (material == null) {
      return null;
    }
    // ensure same material in all slots
    MaterialVariantId firstMaterial = null;
    for (int i = 0; i < inventory.size(); i++) {
      ItemStack stack = inventory.getItem(i);
      if (!stack.isEmpty()) {
        // ignore anything that does not meet our requirements
        MaterialVariantId matchedMaterial = material.getMaterial(stack);
        if (matchedMaterial != null) {
          // first match is set
          if (firstMaterial == null) {
            firstMaterial = matchedMaterial;
          } else if (!firstMaterial.matchesVariant(matchedMaterial)) {
            // if same material but different variants, just discard the variant
            if (firstMaterial.getId().equals(matchedMaterial.getId())) {
              firstMaterial = firstMaterial.getId();
            } else {
              // if different materials, no match
              return null;
            }
          }
        }
      }
    }
    return firstMaterial;
  }

  @Override
  public boolean matches(CraftingInput inventory, Level level) {
    if (!super.matches(inventory, level)) {
      return false;
    }
    // must have a material to match, no mixing
    return findMaterial(inventory) != null;
  }

  /** Sets the material on the given stack */
  public void setMaterial(ItemStack stack, MaterialVariantId material) {
    ShapedMaterialsRecipe.setMaterial(stack, material, extraMaterials);
  }

  @Override
  public ItemStack assemble(CraftingInput inventory, HolderLookup.Provider registryAccess) {
    ItemStack stack = super.assemble(inventory, registryAccess);
    MaterialVariantId material = findMaterial(inventory);
    if (material != null) {
      setMaterial(stack, material);
    }
    return stack;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return TinkerTables.shapedMaterialRecipeSerializer.get();
  }

  public static class Serializer extends JsonRecipeSerializer<ShapedMaterialRecipe> {
    static final Loadable<List<MaterialVariantId>> EXTRA_MATERIALS = ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS;
    static final LoadableField<List<MaterialVariantId>,ShapedMaterialRecipe> MATERIAL_FIELD = EXTRA_MATERIALS.defaultField("extra_materials", List.of(), r -> r.extraMaterials);

    @Override
    protected ShapedMaterialRecipe fromJson(JsonObject json, DynamicOps<JsonElement> ops) {
      ShapedMaterialRecipe recipe = new ShapedMaterialRecipe(parse(ShapedRecipe.Serializer.CODEC, json, ops), MATERIAL_FIELD.get(json));
      // ensure the material is valid, since we have all the needed information to check
      if (recipe.getMaterial() == null) {
        throw new JsonSyntaxException("Invalid material ingredients for shaped material recipe " + recipe.id);
      }
      return recipe;
    }

    @Override
    protected JsonObject toJson(ShapedMaterialRecipe recipe, DynamicOps<JsonElement> ops) {
      JsonObject json = encode(ShapedRecipe.Serializer.CODEC, recipe, ops);
      MATERIAL_FIELD.serializeInto(recipe, json);
      return json;
    }

    @Override
    protected ShapedMaterialRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
      ShapedRecipe recipe = ShapedRecipe.Serializer.STREAM_CODEC.decode(buffer);
      return new ShapedMaterialRecipe(recipe, MATERIAL_FIELD.decode(buffer));
    }

    @Override
    protected void toNetwork(RegistryFriendlyByteBuf buffer, ShapedMaterialRecipe recipe) {
      ShapedRecipe.Serializer.STREAM_CODEC.encode(buffer, recipe);
      MATERIAL_FIELD.encode(buffer, recipe);
    }
  }
}
