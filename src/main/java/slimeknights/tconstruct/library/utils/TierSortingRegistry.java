package slimeknights.tconstruct.library.utils;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): replacement for Forge's {@code TierSortingRegistry}, which NeoForge 1.21 removed.
 * Vanilla 1.21 tiers define harvestability through {@link Tier#getIncorrectBlocksForDrops()}, but Tinkers still needs tier names
 * for JSON and NBT plus an ordering for stat merging. Vanilla tiers are registered in the old Forge order; other mods' tiers can be
 * added with {@link #registerTier(Tier, ResourceLocation)} and are sorted after the vanilla ones in registration order.
 */
public final class TierSortingRegistry {
  private TierSortingRegistry() {}

  private static final BiMap<ResourceLocation, Tier> TIERS = HashBiMap.create();
  private static final List<Tier> SORTED = new ArrayList<>();

  static {
    registerTier(Tiers.WOOD, ResourceLocation.withDefaultNamespace("wood"));
    registerTier(Tiers.GOLD, ResourceLocation.withDefaultNamespace("gold"));
    registerTier(Tiers.STONE, ResourceLocation.withDefaultNamespace("stone"));
    registerTier(Tiers.IRON, ResourceLocation.withDefaultNamespace("iron"));
    registerTier(Tiers.DIAMOND, ResourceLocation.withDefaultNamespace("diamond"));
    registerTier(Tiers.NETHERITE, ResourceLocation.withDefaultNamespace("netherite"));
  }

  /** Registers a tier at the end of the sorted list */
  public static synchronized void registerTier(Tier tier, ResourceLocation name) {
    if (TIERS.containsKey(name) || TIERS.containsValue(tier)) {
      throw new IllegalArgumentException("Duplicate tier registration " + name);
    }
    TIERS.put(name, tier);
    SORTED.add(tier);
  }

  /** Gets a tier by name */
  @Nullable
  public static Tier byName(ResourceLocation name) {
    return TIERS.get(name);
  }

  /** Gets the name of a tier */
  @Nullable
  public static ResourceLocation getName(Tier tier) {
    return TIERS.inverse().get(tier);
  }

  /** Gets all tiers from weakest to strongest */
  public static List<Tier> getSortedTiers() {
    return Collections.unmodifiableList(SORTED);
  }

  /** Checks if the tier can harvest the given block, using the 1.21 incorrect for drops tag */
  public static boolean isCorrectTierForDrops(Tier tier, BlockState state) {
    return !state.is(tier.getIncorrectBlocksForDrops());
  }
}
