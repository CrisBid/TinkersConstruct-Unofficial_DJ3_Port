package slimeknights.tconstruct.library.materials.stats;

import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.materials.IMaterialUser;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.utils.IdParser;
import slimeknights.tconstruct.library.utils.ResourceId;

import javax.annotation.Nullable;

/**
 * This is just a copy of ResourceLocation for type safety.
 */
public class MaterialStatsId extends ResourceId implements IMaterialUser {
  public static final IdParser<MaterialStatsId> PARSER = new IdParser<>(MaterialStatsId::new, "Material Stat Type");
  /** PORT (DJ3 1.21.1): Gson adapter defaulting to the tconstruct namespace, replaces Mantle's generic ResourceLocationSerializer */
  public static final GsonAdapter GSON_ADAPTER = new GsonAdapter();

  public MaterialStatsId(String text) {
    super(text);
  }

  public MaterialStatsId(String namespaceIn, String pathIn) {
    super(namespaceIn, pathIn);
  }

  public MaterialStatsId(ResourceLocation location) {
    super(location);
  }

  private MaterialStatsId(String namespace, String path, @Nullable Dummy pDummy) {
    super(namespace, path, pDummy);
  }

  /** Checks if the given material can be used */
  @Override
  public boolean canUseMaterial(MaterialId material) {
    return MaterialRegistry.getInstance().getMaterialStats(material.getId(), this).isPresent();
  }


  /** {@return Material Stats ID, or null if invalid} */
  @Nullable
  public static MaterialStatsId tryParse(String string) {
    return tryParse(string, (namespace, path) -> new MaterialStatsId(namespace, path, null));
  }

  /** {@return Material Stats ID, or null if invalid} */
  @Nullable
  public static MaterialStatsId tryBuild(String namespace, String path) {
    return tryBuild(namespace, path, (n, p) -> new MaterialStatsId(namespace, path, null));
  }

  /** Gson adapter for stat IDs */
  public static class GsonAdapter implements com.google.gson.JsonSerializer<MaterialStatsId>, com.google.gson.JsonDeserializer<MaterialStatsId> {
    private static final slimeknights.mantle.data.gson.ResourceLocationSerializer DELEGATE = new slimeknights.mantle.data.gson.ResourceLocationSerializer(slimeknights.tconstruct.TConstruct.MOD_ID);
    private GsonAdapter() {}

    @Override
    public com.google.gson.JsonElement serialize(MaterialStatsId id, java.lang.reflect.Type type, com.google.gson.JsonSerializationContext context) {
      return new com.google.gson.JsonPrimitive(id.toString());
    }

    @Override
    public MaterialStatsId deserialize(com.google.gson.JsonElement element, java.lang.reflect.Type type, com.google.gson.JsonDeserializationContext context) {
      return new MaterialStatsId(DELEGATE.deserialize(element, type, context));
    }
  }
}
