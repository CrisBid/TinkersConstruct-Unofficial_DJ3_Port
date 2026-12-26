package slimeknights.tconstruct.world.worldgen.trees;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.block.FoliageType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * PORT (DJ3 1.21.1): AbstractTreeGrower virou a classe final {@link TreeGrower}, configurada por chaves de features.
 * Esta classe so cria (uma vez por tipo) os tree growers das arvores de slime.
 */
public final class SlimeTree {
  private SlimeTree() {}

  private static final Map<FoliageType,TreeGrower> GROWERS = new EnumMap<>(FoliageType.class);

  /** Gets the tree grower for the given foliage type */
  public static synchronized TreeGrower of(FoliageType foliageType) {
    return GROWERS.computeIfAbsent(foliageType, type -> {
      String name = TConstruct.resourceString(type.getSerializedName() + "_slime_tree");
      return switch (type) {
        case EARTH -> simple(name, TinkerStructures.earthSlimeTree);
        case SKY -> simple(name, TinkerStructures.skySlimeTree);
        // 85% tall, 15% normal
        case ENDER -> new TreeGrower(name, 0.15f, Optional.empty(), Optional.empty(), Optional.of(TinkerStructures.enderSlimeTreeTall), Optional.of(TinkerStructures.enderSlimeTree), Optional.empty(), Optional.empty());
        case BLOOD -> simple(name, TinkerStructures.bloodSlimeFungus);
        case ICHOR -> simple(name, TinkerStructures.ichorSlimeFungus);
      };
    });
  }

  private static TreeGrower simple(String name, ResourceKey<ConfiguredFeature<?,?>> tree) {
    return new TreeGrower(name, Optional.empty(), Optional.of(tree), Optional.empty());
  }
}
