package slimeknights.tconstruct.library.json.predicate.tool;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.data.codec.LoadableCodec;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags.Items;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * Item predicate for matching Tinker tools using {@link ToolStackPredicate}.
 * PORT (DJ3 1.21.1): {@link ItemPredicate} is a final record in 1.21, custom item checks are {@link ItemSubPredicate}s registered by type.
 * The JSON is now {@code "predicates": {"tconstruct:tool_stack": <predicate>}} inside the item predicate.
 */
public record ToolStackItemPredicate(IJsonPredicate<IToolStackView> predicate) implements ItemSubPredicate {
  public static final ResourceLocation ID = TConstruct.getResource("tool_stack");
  public static final ItemSubPredicate.Type<ToolStackItemPredicate> TYPE = new ItemSubPredicate.Type<>(
    new LoadableCodec<>(ToolStackPredicate.LOADER).xmap(ToolStackItemPredicate::new, ToolStackItemPredicate::predicate));

  /** Creates an item predicate matching the given tool predicate */
  public static ItemPredicate ofTool(IJsonPredicate<IToolStackView> predicate) {
    return ItemPredicate.Builder.item().withSubPredicate(TYPE, new ToolStackItemPredicate(predicate)).build();
  }

  /** PORT (DJ3 1.21.1): builder form, for vanilla predicates that now take builders (e.g. equipment) */
  public static ItemPredicate.Builder toolBuilder(IJsonPredicate<IToolStackView> predicate) {
    return ItemPredicate.Builder.item().withSubPredicate(TYPE, new ToolStackItemPredicate(predicate));
  }

  /** Creates an item predicate matching the given tool context predicate */
  public static ItemPredicate ofContext(IJsonPredicate<IToolContext> predicate) {
    return ofTool(ToolStackPredicate.context(predicate));
  }

  @Override
  public boolean matches(ItemStack stack) {
    // tag check is important to prevent accidentally modifying the NBT of non-tools
    return stack.is(Items.MODIFIABLE) && predicate.matches(ToolStack.from(stack));
  }
}
