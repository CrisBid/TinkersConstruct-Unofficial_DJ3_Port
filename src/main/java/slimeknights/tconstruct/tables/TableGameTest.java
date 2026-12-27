package slimeknights.tconstruct.tables;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.CastingBlockEntity;
import slimeknights.tconstruct.tables.block.entity.table.TinkerStationBlockEntity;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.data.ModifierIds;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

/**
 * PORT (DJ3 1.21.1): headless checks for tool building, modifiers and part casting.
 * Only registered when the {@code neoforge.enabledGameTestNamespaces} system property includes tconstruct.
 */
@GameTestHolder(TConstruct.MOD_ID)
@PrefixGameTestTemplate(false)
public class TableGameTest {
  private static final BlockPos TABLE = new BlockPos(1, 1, 1);

  private static TinkerStationBlockEntity station(GameTestHelper helper) {
    helper.setBlock(TABLE, TinkerTables.tinkerStation.get().defaultBlockState());
    if (helper.getBlockEntity(TABLE) instanceof TinkerStationBlockEntity station) {
      return station;
    }
    throw new IllegalStateException("No tinker station block entity");
  }

  private static ItemStack part(IMaterialItem item) {
    return item.withMaterial(MaterialIds.iron);
  }

  @GameTest(template = "dj3_box")
  public static void tinkerStationBuildsPickaxe(GameTestHelper helper) {
    TinkerStationBlockEntity station = station(helper);
    FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
    station.setItem(TinkerStationBlockEntity.INPUT_SLOT, part(TinkerToolParts.pickHead.get()));
    station.setItem(TinkerStationBlockEntity.INPUT_SLOT + 1, part(TinkerToolParts.toolHandle.get()));
    station.setItem(TinkerStationBlockEntity.INPUT_SLOT + 2, part(TinkerToolParts.toolBinding.get()));
    ItemStack result = station.calcResult(player);
    TConstruct.LOG.info("[DJ3 port] Tinker station build: result {}, error {}", result.getComponentsPatch(), station.getCurrentError());
    helper.assertTrue(result.is(TinkerTools.pickaxe.get()), "Expected a pickaxe, got " + result + ", error " + station.getCurrentError());
    ToolStack tool = ToolStack.from(result);
    helper.assertTrue(tool.getMaterials().size() == 3, "Pickaxe has materials " + tool.getMaterials());
    station.onCraft(player, result, 1);
    for (int i = 0; i < 3; i++) {
      helper.assertTrue(station.getItem(TinkerStationBlockEntity.INPUT_SLOT + i).isEmpty(), "Part " + i + " was not consumed");
    }
    helper.succeed();
  }

  @GameTest(template = "dj3_box")
  public static void tinkerStationAddsDiamond(GameTestHelper helper) {
    TinkerStationBlockEntity station = station(helper);
    FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
    ItemStack pickaxe = ToolBuildHandler.createSingleMaterial(TinkerTools.pickaxe.get(), MaterialVariant.of(MaterialIds.iron, MaterialVariantId.DEFAULT_VARIANT));
    station.setItem(TinkerStationBlockEntity.TINKER_SLOT, pickaxe);
    station.setItem(TinkerStationBlockEntity.INPUT_SLOT, new ItemStack(Items.DIAMOND));
    ItemStack result = station.calcResult(player);
    TConstruct.LOG.info("[DJ3 port] Tinker station diamond: result {}, error {}", result.getComponentsPatch(), station.getCurrentError());
    helper.assertTrue(result.is(TinkerTools.pickaxe.get()), "Expected a pickaxe, got " + result + ", error " + station.getCurrentError());
    helper.assertTrue(ToolStack.from(result).getModifierLevel(ModifierIds.diamond) == 1, "Diamond modifier was not added");
    station.onCraft(player, result, 1);
    helper.assertTrue(station.getItem(TinkerStationBlockEntity.INPUT_SLOT).isEmpty(), "Diamond was not consumed");
    helper.succeed();
  }

  @GameTest(template = "dj3_box", timeoutTicks = 400)
  public static void castingTableCastsPickHead(GameTestHelper helper) {
    helper.setBlock(TABLE, TinkerSmeltery.searedTable.get().defaultBlockState());
    if (!(helper.getBlockEntity(TABLE) instanceof CastingBlockEntity table)) {
      helper.fail("No casting table block entity");
      return;
    }
    table.setItem(CastingBlockEntity.INPUT, new ItemStack(TinkerSmeltery.pickHeadCast.get()));
    IFluidHandler handler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(TABLE), Direction.UP);
    if (handler == null) {
      helper.fail("Casting table has no fluid capability");
      return;
    }
    int filled = handler.fill(new FluidStack(TinkerFluids.moltenIron.get(), 1000), FluidAction.EXECUTE);
    TConstruct.LOG.info("[DJ3 port] Casting table accepted {} mB for a pick head", filled);
    helper.assertTrue(filled > 0, "Casting table accepted no fluid");
    helper.succeedWhen(() -> {
      ItemStack output = table.getItem(CastingBlockEntity.OUTPUT);
      helper.assertTrue(output.is(TinkerToolParts.pickHead.get()), "No pick head yet: " + BuiltInRegistries.ITEM.getKey(output.getItem()));
      helper.assertTrue(MaterialIds.iron.equals(IMaterialItem.getMaterialFromStack(output).getId()), "Pick head material " + IMaterialItem.getMaterialFromStack(output));
      helper.assertTrue(table.getItem(CastingBlockEntity.INPUT).is(TinkerSmeltery.pickHeadCast.get()), "Gold cast was consumed");
    });
  }
}
