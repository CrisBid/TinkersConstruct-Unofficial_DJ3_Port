package slimeknights.tconstruct.world.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DeadBushBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.neoforged.neoforge.common.util.TriState;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SlimeDirtBlock extends Block {

  public SlimeDirtBlock(Properties properties) {
    super(properties);
  }

  /**
   * PORT (DJ3 1.21.1): PlantType/IPlantable sumiram da NeoForge. Aproximacao do comportamento da 1.20:
   * sustenta as plantas de slime (que checam o solo no proprio mayPlaceOn) e as plantas "de planicie" (arbustos comuns),
   * mas nao cultivos, fungos, nether wart, arbustos secos ou vitorias-regias.
   */
  @Override
  public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction facing, BlockState plant) {
    Block block = plant.getBlock();
    if (block instanceof BushBlock && !(block instanceof CropBlock || block instanceof StemBlock || block instanceof NetherWartBlock
                                        || block instanceof MushroomBlock || block instanceof DeadBushBlock || block instanceof WaterlilyBlock)) {
      return TriState.TRUE;
    }
    return TriState.DEFAULT;
  }
}
