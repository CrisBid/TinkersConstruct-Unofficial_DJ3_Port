package slimeknights.tconstruct.library.recipe;

import slimeknights.mantle.data.loadable.CompositeLoadable;
import slimeknights.mantle.data.loadable.common.CodecStreamable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.helper.ItemOutput;

/**
 * PORT (DJ3 1.21.1): the required item output loadables sync using {@code ItemStack.STREAM_CODEC}, which throws on empty stacks in 1.21.
 * A tag output whose tag is empty resolves to an empty stack, which in 1.20 synced fine but now disconnects every player while sending recipes.
 * These keep the JSON requirements but sync with the optional stream codec, restoring the 1.20 behavior.
 */
public final class ItemOutputLoadables {
  private ItemOutputLoadables() {}

  private static final CodecStreamable<ItemOutput> OPTIONAL_NETWORK = new CodecStreamable<>(ItemOutput.OPTIONAL_STREAM_CODEC);

  /** Non-empty item of size 1 in JSON, may be empty on the network */
  public static final RecordLoadable<ItemOutput> REQUIRED_ITEM = CompositeLoadable.of(ItemOutput.Loadable.REQUIRED_ITEM, OPTIONAL_NETWORK);
  /** Non-empty stack in JSON, may be empty on the network */
  public static final RecordLoadable<ItemOutput> REQUIRED_STACK = CompositeLoadable.of(ItemOutput.Loadable.REQUIRED_STACK, OPTIONAL_NETWORK);
}
