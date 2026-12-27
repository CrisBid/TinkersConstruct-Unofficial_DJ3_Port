package slimeknights.tconstruct.tools;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.util.ArrayList;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): headless checks for tools: building, saving and syncing, mining and attacking.
 * Only registered when the {@code neoforge.enabledGameTestNamespaces} system property includes tconstruct.
 */
@GameTestHolder(TConstruct.MOD_ID)
@PrefixGameTestTemplate(false)
public class ToolGameTest {
  private static ItemStack ironTool(IModifiable item) {
    return ToolBuildHandler.createSingleMaterial(item, MaterialVariant.of(MaterialIds.iron, slimeknights.tconstruct.library.materials.definition.MaterialVariantId.DEFAULT_VARIANT));
  }

  private static FakePlayer player(GameTestHelper helper, ItemStack held) {
    FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
    player.setItemInHand(InteractionHand.MAIN_HAND, held);
    // fake players do not tick, so apply the held item attributes the way LivingEntity#detectEquipmentUpdates would
    held.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
      net.minecraft.world.entity.ai.attributes.AttributeInstance instance = player.getAttribute(attribute);
      if (instance != null) {
        instance.removeModifier(modifier.id());
        instance.addTransientModifier(modifier);
      }
    });
    return player;
  }

  /** Builds every modifiable item with random materials and checks it survives saving and network sync */
  @GameTest(template = "dj3_empty")
  public static void buildSaveAndSyncAllTools(GameTestHelper helper) {
    RegistryAccess access = helper.getLevel().registryAccess();
    RegistryOps<Tag> ops = access.createSerializationContext(NbtOps.INSTANCE);
    List<String> errors = new ArrayList<>();
    int checked = 0;
    for (Item item : BuiltInRegistries.ITEM) {
      if (!(item instanceof IModifiable modifiable) || !item.builtInRegistryHolder().is(TinkerTags.Items.MODIFIABLE)) {
        continue;
      }
      String name = BuiltInRegistries.ITEM.getKey(item).toString();
      try {
        for (int i = 0; i < 4; i++) {
          ItemStack stack = i == 0 ? ironTool(modifiable) : ToolBuildHandler.buildItemRandomMaterials(modifiable, helper.getLevel().random);
          if (stack.isEmpty()) {
            // tools without materials, built the same way as the creative tab
            stack = ToolStack.createTool(item, modifiable.getToolDefinition(), slimeknights.tconstruct.library.tools.nbt.MaterialNBT.EMPTY).createStack();
          }
          ToolStack tool = ToolStack.from(stack);
          if (item.builtInRegistryHolder().is(TinkerTags.Items.DURABILITY) && tool.getStats().getInt(ToolStats.DURABILITY) <= 0) {
            errors.add(name + ": no durability, materials " + tool.getMaterials());
          }
          // disk save
          Tag saved = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
          ItemStack loaded = ItemStack.CODEC.parse(ops, saved).getOrThrow();
          if (!ItemStack.isSameItemSameComponents(stack, loaded)) {
            errors.add(name + ": changed after save/load: " + stack.getComponentsPatch() + " -> " + loaded.getComponentsPatch());
          }
          // network sync
          RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
          ItemStack.STREAM_CODEC.encode(buf, stack);
          ItemStack synced = ItemStack.STREAM_CODEC.decode(buf);
          if (!ItemStack.isSameItemSameComponents(stack, synced) || buf.readableBytes() != 0) {
            errors.add(name + ": changed after network sync: " + stack.getComponentsPatch() + " -> " + synced.getComponentsPatch());
          }
          // stat and attribute paths used by the game
          stack.getMaxDamage();
          stack.getAttributeModifiers();
          stack.getDestroySpeed(Blocks.STONE.defaultBlockState());
        }
        checked++;
      } catch (Exception e) {
        TConstruct.LOG.error("[DJ3 port] Tool test failed for {}", name, e);
        errors.add(name + ": " + e);
      }
    }
    TConstruct.LOG.info("[DJ3 port] Checked {} modifiable items, {} errors", checked, errors.size());
    for (String error : errors) {
      TConstruct.LOG.error("[DJ3 port] {}", error);
    }
    if (errors.isEmpty()) {
      helper.succeed();
    } else {
      helper.fail(errors.size() + " tool errors, first: " + errors.getFirst());
    }
  }

  /** Mines a block with a tool in survival and checks it drops and takes durability */
  private static void mine(GameTestHelper helper, IModifiable tool, BlockState state, Item drop) {
    BlockPos pos = new BlockPos(0, 1, 0);
    helper.setBlock(pos, state);
    ItemStack stack = ironTool(tool);
    FakePlayer player = player(helper, stack);
    float speed = stack.getDestroySpeed(state);
    boolean correct = stack.isCorrectToolForDrops(state);
    boolean broken = player.gameMode.destroyBlock(helper.absolutePos(pos));
    ItemStack held = player.getMainHandItem();
    int damage = ToolStack.from(held).getDamage();
    TConstruct.LOG.info("[DJ3 port] Mined {} with {}: speed {}, correct tool {}, broken {}, tool damage {}", state.getBlock(), BuiltInRegistries.ITEM.getKey(tool.asItem()), speed, correct, broken, damage);
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    helper.assertBlockNotPresent(state.getBlock(), pos);
    helper.assertTrue(speed > 1, "Tool mining speed was " + speed);
    helper.assertTrue(correct, "Tool is not correct for drops");
    helper.assertTrue(damage > 0, "Tool took no damage");
    helper.assertItemEntityPresent(drop, pos, 2);
    helper.succeed();
  }

  @GameTest(template = "dj3_box")
  public static void pickaxeMinesStone(GameTestHelper helper) {
    mine(helper, TinkerTools.pickaxe.get(), Blocks.STONE.defaultBlockState(), Items.COBBLESTONE);
  }

  @GameTest(template = "dj3_box")
  public static void pickaxeMinesIronOre(GameTestHelper helper) {
    mine(helper, TinkerTools.pickaxe.get(), Blocks.IRON_ORE.defaultBlockState(), Items.RAW_IRON);
  }

  @GameTest(template = "dj3_box")
  public static void handAxeChopsLog(GameTestHelper helper) {
    mine(helper, TinkerTools.handAxe.get(), Blocks.OAK_LOG.defaultBlockState(), Items.OAK_LOG);
  }

  @GameTest(template = "dj3_box")
  public static void mattockDigsDirt(GameTestHelper helper) {
    mine(helper, TinkerTools.mattock.get(), Blocks.DIRT.defaultBlockState(), Items.DIRT);
  }

  /** Attacks a zombie with a tool and checks it took damage and the tool lost durability */
  private static void attack(GameTestHelper helper, IModifiable tool) {
    Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
    ItemStack stack = ironTool(tool);
    FakePlayer player = player(helper, stack);
    player.moveTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 0.5)));
    float before = zombie.getHealth();
    // fully charged attack, a fresh player has an empty cooldown bar
    boolean hit = ToolAttackUtil.attackEntity(ToolStack.from(stack), player, InteractionHand.MAIN_HAND, zombie, ToolAttackUtil.NO_COOLDOWN, false);
    float after = zombie.getHealth();
    int damage = ToolStack.from(player.getMainHandItem()).getDamage();
    TConstruct.LOG.info("[DJ3 port] Attacked zombie with {}: attack damage attribute {}, tool stat {}, hit {}, health {} -> {}, tool damage {}", BuiltInRegistries.ITEM.getKey(tool.asItem()),
      player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), ToolStack.from(stack).getStats().get(ToolStats.ATTACK_DAMAGE), hit, before, after, damage);
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    helper.assertTrue(hit, "Attack did not hit");
    helper.assertTrue(before - after > 4, "Zombie took only " + (before - after) + " damage");
    helper.assertTrue(damage > 0, "Tool took no damage");
    helper.succeed();
  }

  @GameTest(template = "dj3_box")
  public static void swordAttacks(GameTestHelper helper) {
    attack(helper, TinkerTools.sword.get());
  }

  @GameTest(template = "dj3_box")
  public static void cleaverAttacks(GameTestHelper helper) {
    attack(helper, TinkerTools.cleaver.get());
  }
}
