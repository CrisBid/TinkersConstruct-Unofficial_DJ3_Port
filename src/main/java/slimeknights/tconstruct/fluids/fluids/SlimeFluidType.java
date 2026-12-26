package slimeknights.tconstruct.fluids.fluids;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.fluids.FluidType;
import slimeknights.tconstruct.common.TinkerTags;

/**
 * Fluid Type that does not affect slimes.
 * PORT (DJ3 1.21.1): Mantle's {@code TextureFluidType} is gone, client textures are registered in {@link slimeknights.tconstruct.fluids.FluidClientEvents}.
 * The inverted variant is likewise handled there.
 */
public class SlimeFluidType extends FluidType {
  public SlimeFluidType(Properties properties) {
    super(properties);
  }

  @Override
  public boolean canDrownIn(LivingEntity entity) {
    return !entity.getType().is(TinkerTags.EntityTypes.SLIMES);
  }
}
