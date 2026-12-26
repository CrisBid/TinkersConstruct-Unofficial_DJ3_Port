package slimeknights.tconstruct.library.data.recipe;

import net.minecraft.data.recipes.RecipeOutput;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.ArrayList;
import java.util.List;

/** PORT (DJ3 1.21.1): replacement for Mantle's ConsumerWrapperBuilder, only conditions are supported as {@link RecipeOutput#withConditions(ICondition...)} handles them */
public class ConsumerWrapperBuilder {
  private final List<ICondition> conditions = new ArrayList<>();

  private ConsumerWrapperBuilder() {}

  /** Creates a new wrapper */
  public static ConsumerWrapperBuilder wrap() {
    return new ConsumerWrapperBuilder();
  }

  /** Adds a condition */
  public ConsumerWrapperBuilder addCondition(ICondition condition) {
    conditions.add(condition);
    return this;
  }

  /** Builds the wrapped output */
  public RecipeOutput build(RecipeOutput output) {
    return conditions.isEmpty() ? output : output.withConditions(conditions.toArray(new ICondition[0]));
  }
}
