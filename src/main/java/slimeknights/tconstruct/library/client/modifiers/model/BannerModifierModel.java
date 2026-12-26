package slimeknights.tconstruct.library.client.modifiers.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BannerPattern;
import slimeknights.mantle.client.model.util.MantleItemLayerModel;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.ItemLayerPixels;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IModDataView;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.modules.cosmetic.BannerModule;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Modifier model that renders all banner patterns on a tool */
public record BannerModifierModel(@Nullable ResourceLocation smallPrefix, @Nullable ResourceLocation largePrefix) implements ModifierModel {
  public static final RecordLoadable<BannerModifierModel> LOADER = RecordLoadable.create(
    Loadables.RESOURCE_LOCATION.nullableField("prefix", BannerModifierModel::smallPrefix),
    Loadables.RESOURCE_LOCATION.nullableField("prefix_large", BannerModifierModel::largePrefix),
    BannerModifierModel::new);

  @Override
  public RecordLoadable<? extends ModifierModel> getLoader() {
    return LOADER;
  }

  @Override
  public void validate(Function<Material, TextureAtlasSprite> spriteGetter) {
    // since these are dynamically loaded, condition based on the config option
    if (Config.CLIENT.logMissingModifierTextures.get()) {
      // PORT (DJ3 1.21.1): banner patterns are a datapack registry, so only validate when a level is loaded
      net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
      if (level == null) {
        return;
      }
      for (BannerPattern bannerPattern : level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BANNER_PATTERN)) {
        String suffix = MaterialRenderInfo.getSuffix(bannerPattern.assetId());
        if (smallPrefix != null) {
          spriteGetter.apply(ModifierModel.blockAtlas(smallPrefix.withSuffix(suffix)));
        }
        if (largePrefix != null) {
          spriteGetter.apply(ModifierModel.blockAtlas(largePrefix.withSuffix(suffix)));
        }
      }
    }
  }

  @Override
  public Object getCacheKey(IToolStackView tool, ModifierEntry modifier) {
    return tool.getPersistentData().getInt(BannerModule.cacheKey(modifier.getId()));
  }

  @Override
  public void addQuads(IToolStackView tool, ModifierEntry modifier, Function<Material, TextureAtlasSprite> spriteGetter, Transformation transforms, boolean isLarge, int startTintIndex, Consumer<Collection<BakedQuad>> quadConsumer, @Nullable ItemLayerPixels pixels) {
    ResourceLocation prefix = isLarge ? largePrefix : smallPrefix;
    if (prefix != null) {
      IModDataView modData = tool.getPersistentData();
      ResourceLocation key = BannerModule.patternKey(modifier.getId());
      if (modData.contains(key, CompoundTag.TAG_LIST)) {
        ListTag list = modData.getList(key, ListTag.TAG_COMPOUND);
        List<BakedQuad> quads = new ArrayList<>(list.size());
        // iterate all patterns
        for (int i = 0; i < list.size(); i++) {
          // patterns are stored as short strings for some reason, for consistency we also store as hashes
          // map that back to the pattern
          CompoundTag tag = list.getCompound(i);
          Holder<BannerPattern> pattern = getPattern(tag.getString(BannerModule.KEY_PATTERN));
          int color = tag.getInt(BannerModule.KEY_COLOR);
          if (pattern != null) {
            // why must holders be such a pain?
            // PORT (DJ3 1.21.1): textures are keyed by the pattern asset ID
            {
              TextureAtlasSprite sprite = spriteGetter.apply(ModifierModel.blockAtlas(prefix.withSuffix(MaterialRenderInfo.getSuffix(pattern.value().assetId()))));
              // skip if sprite is missing - deals with modded patterns that we haven't made textures for
              if (!MissingTextureAtlasSprite.getLocation().equals(sprite.contents().name())) {
                quads.add(MantleItemLayerModel.getQuadForGui(color, -1, sprite, transforms, 0));
              }
            }
          }
        }
        if (!quads.isEmpty()) {
          quadConsumer.accept(quads);
        }
      }
    }
  }

  /** PORT (DJ3 1.21.1): banner patterns are stored by registry ID, look them up in the client level's registry */
  @Nullable
  private static Holder<BannerPattern> getPattern(String id) {
    net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (level == null || location == null) {
      return null;
    }
    return level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BANNER_PATTERN).getHolder(location).orElse(null);
  }
}
