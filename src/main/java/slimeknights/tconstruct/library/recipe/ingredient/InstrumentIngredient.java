package slimeknights.tconstruct.library.recipe.ingredient;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.json.TinkerLoadables;

import javax.annotation.Nullable;
import java.util.stream.Stream;

/**
 * Ingredient matching an instrument item (goat horn) with a specific instrument, or any instrument outside a tag.
 * PORT (DJ3 1.21.1): now an {@link ICustomIngredient}, and the instrument comes from {@link DataComponents#INSTRUMENT} instead of NBT.
 */
public record InstrumentIngredient(Item item, @Nullable ResourceKey<Instrument> instrument, @Nullable TagKey<Instrument> ignore) implements ICustomIngredient {
  public static final ResourceLocation ID = TConstruct.getResource("instrument");
  public static final RecordLoadable<InstrumentIngredient> LOADER = RecordLoadable.create(
    Loadables.ITEM.requiredField("item", InstrumentIngredient::item),
    Loadables.resourceKey(Registries.INSTRUMENT).nullableField("instrument", InstrumentIngredient::instrument),
    TinkerLoadables.INSTRUMENT_TAGS.nullableField("ignore", InstrumentIngredient::ignore),
    InstrumentIngredient::new);

  /** Creates an ingredient matching the given instrument */
  public static Ingredient of(ItemLike item, ResourceKey<Instrument> instrument) {
    return new InstrumentIngredient(item.asItem(), instrument, null).toVanilla();
  }

  /** Creates an ingredient matching any instrument not in the given tag */
  public static Ingredient of(ItemLike item, TagKey<Instrument> ignore) {
    return new InstrumentIngredient(item.asItem(), null, ignore).toVanilla();
  }

  @Override
  public boolean test(ItemStack stack) {
    if (!stack.is(item)) {
      return false;
    }
    Holder<Instrument> holder = stack.get(DataComponents.INSTRUMENT);
    if (holder != null) {
      // if we just want the instrument to match, can just compare by key
      if (this.instrument != null) {
        return holder.is(this.instrument);
      }
      // must not be in the tag
      return ignore == null || !holder.is(ignore);
    }
    // if no instrument, its fine as long as we don't have a specific instrument
    return this.instrument == null;
  }

  @Override
  public Stream<ItemStack> getItems() {
    ItemStack stack = new ItemStack(item);
    if (instrument != null) {
      BuiltInRegistries.INSTRUMENT.getHolder(instrument).ifPresent(holder -> stack.set(DataComponents.INSTRUMENT, holder));
    }
    return Stream.of(stack);
  }

  @Override
  public boolean isSimple() {
    return false;
  }

  @Override
  public IngredientType<?> getType() {
    return TinkerIngredients.INSTRUMENT.get();
  }
}
