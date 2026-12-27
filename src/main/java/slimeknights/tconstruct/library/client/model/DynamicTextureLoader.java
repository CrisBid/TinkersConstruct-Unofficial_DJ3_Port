package slimeknights.tconstruct.library.client.model;

import lombok.extern.log4j.Log4j2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import slimeknights.mantle.data.listener.ResourceValidator;
import slimeknights.tconstruct.common.config.Config;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Logic to handle dynamic texture scans. Really just logging missing textures at this point.
 * @deprecated No longer used upon the removal of {@link slimeknights.tconstruct.library.client.modifiers.ModifierModelManager} in favor of the vanilla system.
 */
@Deprecated
@Log4j2
public class DynamicTextureLoader extends ResourceValidator {
  /** Instance to register with the loader */
  private static final DynamicTextureLoader INSTANCE = new DynamicTextureLoader();

  /**
   * PORT (DJ3 1.21.1): in Mantle 1.21 {@link ResourceValidator#onReloadSafe} only clears the list, and this listener runs
   * after models bake, so the list was always empty and the validator fell back to the logging path for every missing
   * modifier texture (e.g. the "broken" variants). The list is now read on demand from the client resource manager
   * while baking and dropped when the reload finishes.
   */
  @Nullable
  private static volatile Set<ResourceLocation> itemTextures = null;

  /** Textures under textures/item, loaded on demand */
  private static Set<ResourceLocation> getItemTextures() {
    Set<ResourceLocation> textures = itemTextures;
    if (textures == null) {
      synchronized (DynamicTextureLoader.class) {
        textures = itemTextures;
        if (textures == null) {
          textures = Minecraft.getInstance().getResourceManager()
            .listResources("textures/item", loc -> loc.getPath().endsWith(".png")).keySet().stream()
            .map(loc -> loc.withPath(loc.getPath().substring("textures/".length(), loc.getPath().length() - ".png".length())))
            .collect(java.util.stream.Collectors.toUnmodifiableSet());
          itemTextures = textures;
        }
      }
    }
    return textures;
  }

  private DynamicTextureLoader() {
    super("textures/item", "textures", ".png");
  }

  @Override
  public void onReloadSafe(ResourceManager manager) {
    // PORT (DJ3 1.21.1): the list is loaded on demand in getItemTextures
  }

  @Override
  public CompletableFuture<Void> reload(PreparationBarrier stage, ResourceManager resourceManager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
    return super.reload(stage, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor).thenRunAsync(() -> {
      clear();
      itemTextures = null;
    });
  }

  /** Registers this manager */
  public static void init(RegisterClientReloadListenersEvent event) {
    event.registerReloadListener(INSTANCE);
  }

  /**
   * Gets a consumer to add textures to the given collection
   *
   * @param spriteGetter        Function mapping material names to sprites
   * @param logMissingTextures  If true, log textures that were not found
   * @return  Texture consumer
   */
  public static Predicate<Material> getTextureValidator(Function<Material,TextureAtlasSprite> spriteGetter, boolean logMissingTextures) {
    if (logMissingTextures) {
      // this logs due to the vanilla sprite getter logging
      return mat -> !MissingTextureAtlasSprite.getLocation().equals(spriteGetter.apply(mat).contents().name());
    } else {
      return mat -> {
        // to suppress logging, need to load from our own list. We just load it for `textures/item` on the block atlas
        if (InventoryMenu.BLOCK_ATLAS.equals(mat.atlasLocation())) {
          ResourceLocation texture = mat.texture();
          if (texture.getPath().startsWith("item/")) {
            return getItemTextures().contains(texture);
          }
        }
        // failed preconditions? can't stop logging even if the boolean says to
        return !MissingTextureAtlasSprite.getLocation().equals(spriteGetter.apply(mat).contents().name());
      };
    }
  }
}
