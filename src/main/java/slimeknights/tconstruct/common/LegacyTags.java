package slimeknights.tconstruct.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * PORT (DJ3 1.21.1): common tags from Forge 1.20 with no NeoForge 1.21 equivalent. Filled by Tinkers' own tag provider.
 */
public final class LegacyTags {
  private LegacyTags() {}

  /** Forge's {@code forge:dusts/prismarine}, which held prismarine shards */
  public static final TagKey<Item> DUSTS_PRISMARINE = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/prismarine"));
  /** Forge's {@code forge:storage_blocks/quartz}, which held quartz blocks */
  public static final TagKey<Item> STORAGE_BLOCKS_QUARTZ = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/quartz"));
  /** Forge's {@code forge:storage_blocks/amethyst}, which held amethyst blocks; NeoForge 1.21 has no equivalent but the amethyst block casting outputs it */
  public static final TagKey<Item> STORAGE_BLOCKS_AMETHYST = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/amethyst"));
}
