package slimeknights.tconstruct.library.recipe.material;

import net.minecraft.data.recipes.RecipeOutput;
import slimeknights.tconstruct.library.data.recipe.MappingRecipeOutput;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.tables.TinkerTables;

import java.util.ArrayList;
import java.util.List;

/**
 * Recipe output converting vanilla shaped and shapeless recipes into materials recipes.
 * PORT (DJ3 1.21.1): converts the recipe itself through {@link MappingRecipeOutput} instead of wrapping the 1.20 FinishedRecipe.
 */
public class MaterialsConsumerBuilder {
  private final String parts;
  private final int partCount;
  private final List<MaterialVariantId> materials = new ArrayList<>();

  private MaterialsConsumerBuilder(String parts, int partCount) {
    this.parts = parts;
    this.partCount = partCount;
  }

  /** Creates a builder for a shaped recipe, parts are key symbols */
  public static MaterialsConsumerBuilder shaped(String parts) {
    if (parts.isEmpty()) {
      throw new IllegalArgumentException("Parts may not be empty");
    }
    return new MaterialsConsumerBuilder(parts, 0);
  }

  /** Creates a builder for a shapeless recipe, parts are the first N ingredients */
  public static MaterialsConsumerBuilder shapeless(int parts) {
    if (parts <= 0) {
      throw new IllegalArgumentException("Parts must be greater than 0");
    }
    return new MaterialsConsumerBuilder("", parts);
  }

  /** Adds an extra material to the result */
  public MaterialsConsumerBuilder material(MaterialVariantId material) {
    materials.add(material);
    return this;
  }

  /** Builds the output wrapper */
  public RecipeOutput build(RecipeOutput consumer) {
    return new MappingRecipeOutput(consumer, (id, recipe) -> MappingRecipeOutput.convert(id, recipe,
      partCount > 0 ? TinkerTables.shapelessMaterialsRecipeSerializer.get() : TinkerTables.shapedMaterialsRecipeSerializer.get(),
      json -> {
        if (!materials.isEmpty()) {
          json.add(ShapedMaterialsRecipe.Serializer.MATERIAL_FIELD.key(), ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS.serialize(materials));
        }
        if (!parts.isEmpty()) {
          json.addProperty("parts", parts);
        } else {
          json.addProperty("parts", partCount);
        }
      }));
  }
}
