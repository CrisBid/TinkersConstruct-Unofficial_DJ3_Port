package slimeknights.tconstruct.library.recipe.ingredient;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.TConstruct;

import java.util.stream.Stream;

/** Ingredient matching the items of all blocks in a block tag. PORT (DJ3 1.21.1): now an {@link ICustomIngredient} */
public record BlockTagIngredient(TagKey<Block> tag) implements ICustomIngredient {
  public static final ResourceLocation ID = TConstruct.getResource("block_tag");
  public static final RecordLoadable<BlockTagIngredient> LOADER = RecordLoadable.create(Loadables.BLOCK_TAG.requiredField("tag", BlockTagIngredient::tag), BlockTagIngredient::new);

  /** Creates an ingredient for the given tag */
  public static Ingredient of(TagKey<Block> tag) {
    return new BlockTagIngredient(tag).toVanilla();
  }

  @Override
  public boolean test(ItemStack stack) {
    return !stack.isEmpty() && stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem && blockItem.getBlock().builtInRegistryHolder().is(tag);
  }

  @Override
  public Stream<ItemStack> getItems() {
    return RegistryHelper.getTagValueStream(BuiltInRegistries.BLOCK, tag).map(Block::asItem).filter(item -> item != Items.AIR).distinct().map(ItemStack::new);
  }

  @Override
  public boolean isSimple() {
    return true;
  }

  @Override
  public IngredientType<?> getType() {
    return TinkerIngredients.BLOCK_TAG.get();
  }
}
