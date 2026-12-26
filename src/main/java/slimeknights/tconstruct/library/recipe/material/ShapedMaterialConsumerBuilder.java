package slimeknights.tconstruct.library.recipe.material;

import net.minecraft.data.recipes.RecipeOutput;
import slimeknights.tconstruct.library.data.recipe.MappingRecipeOutput;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.tables.TinkerTables;

import java.util.ArrayList;
import java.util.List;

/**
 * Recipe output converting vanilla shaped recipes into {@link ShapedMaterialRecipe}.
 * @deprecated use {@link MaterialsConsumerBuilder}
 */
@Deprecated
public class ShapedMaterialConsumerBuilder {
  private final List<MaterialVariantId> materials = new ArrayList<>();

  private ShapedMaterialConsumerBuilder() {}

  /** Creates a new builder */
  public static ShapedMaterialConsumerBuilder wrap() {
    return new ShapedMaterialConsumerBuilder();
  }

  /** Adds an extra material to the result */
  public ShapedMaterialConsumerBuilder material(MaterialVariantId material) {
    materials.add(material);
    return this;
  }

  /** Builds the output wrapper */
  public RecipeOutput build(RecipeOutput consumer) {
    return new MappingRecipeOutput(consumer, (id, recipe) -> MappingRecipeOutput.convert(id, recipe, TinkerTables.shapedMaterialRecipeSerializer.get(), json -> {
      if (!materials.isEmpty()) {
        json.add(ShapedMaterialRecipe.Serializer.MATERIAL_FIELD.key(), ShapedMaterialRecipe.Serializer.EXTRA_MATERIALS.serialize(materials));
      }
    }));
  }
}
