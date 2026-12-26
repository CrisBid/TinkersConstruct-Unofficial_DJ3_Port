package slimeknights.tconstruct.library.client.model;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import slimeknights.tconstruct.TConstruct;

/**
 * PORT (DJ3 1.21.1): IUnbakedGeometry#bake no longer receives the model location, this recovers one from the
 * baking context's model name for logging and nested contexts.
 */
public final class ModelLocationHelper {
  private static final ResourceLocation UNKNOWN = TConstruct.getResource("unknown_model");
  private ModelLocationHelper() {}

  /** Gets a location for the model being baked */
  public static ResourceLocation location(IGeometryBakingContext context) {
    String name = context.getModelName();
    if (name == null) {
      return UNKNOWN;
    }
    ResourceLocation location = ResourceLocation.tryParse(name.replace('#', '/'));
    return location == null ? UNKNOWN : location;
  }
}
