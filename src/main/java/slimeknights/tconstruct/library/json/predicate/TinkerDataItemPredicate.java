package slimeknights.tconstruct.library.json.predicate;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.utils.TinkerItemData;

/**
 * PORT (DJ3 1.21.1): replacement for 1.20's {@code ItemPredicate.Builder#hasNbt}. This port stores the old item NBT in the
 * {@code tconstruct:data} component, so match a partial compound against it the same way 1.20 did.
 */
public record TinkerDataItemPredicate(CompoundTag tag) implements ItemSubPredicate {
  public static final ResourceLocation ID = TConstruct.getResource("data");
  public static final ItemSubPredicate.Type<TinkerDataItemPredicate> TYPE = new ItemSubPredicate.Type<>(
    CompoundTag.CODEC.xmap(TinkerDataItemPredicate::new, TinkerDataItemPredicate::tag));

  /** Adds this predicate to the given builder */
  public static ItemPredicate.Builder withData(ItemPredicate.Builder builder, CompoundTag tag) {
    return builder.withSubPredicate(TYPE, new TinkerDataItemPredicate(tag));
  }

  @Override
  public boolean matches(ItemStack stack) {
    return NbtUtils.compareNbt(tag, TinkerItemData.getTagOrEmpty(stack), true);
  }
}
