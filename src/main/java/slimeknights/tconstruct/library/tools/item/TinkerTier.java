package slimeknights.tconstruct.library.tools.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import slimeknights.tconstruct.TConstruct;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Dummy tier implementation to allow Tinkers' Construct to make modifiable items extend TieredItem, for piglin compat */
public enum TinkerTier implements Tier {
  INSTANCE;

  @Override
  public int getUses() {
    return 0;
  }

  @Override
  public float getSpeed() {
    return 0;
  }

  @Override
  public float getAttackDamageBonus() {
    return 0;
  }

  /** PORT (DJ3 1.21.1): tiers define harvestability by tag now. Tinkers handles harvesting itself, so this tag is left empty */
  public static final TagKey<Block> INCORRECT_FOR_DROPS = TagKey.create(Registries.BLOCK, TConstruct.getResource("incorrect_for_tinker_tier"));

  @Override
  public TagKey<Block> getIncorrectBlocksForDrops() {
    return INCORRECT_FOR_DROPS;
  }

  @Override
  public int getEnchantmentValue() {
    return 0;
  }

  @Override
  public Ingredient getRepairIngredient() {
    return Ingredient.EMPTY;
  }
}
