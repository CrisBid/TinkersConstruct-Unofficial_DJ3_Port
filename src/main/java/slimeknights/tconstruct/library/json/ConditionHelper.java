package slimeknights.tconstruct.library.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.neoforged.neoforge.common.conditions.AndCondition;
import net.neoforged.neoforge.common.conditions.OrCondition;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.Collection;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): helpers replacing Forge's varargs {@code OrCondition}/{@code AndCondition} constructors and {@code CraftingHelper.serialize}.
 * NeoForge conditions are records taking lists and are serialized through {@link ICondition#CODEC}.
 */
public final class ConditionHelper {
  private ConditionHelper() {}

  /** Creates an or condition */
  public static ICondition or(ICondition... conditions) {
    return new OrCondition(List.of(conditions));
  }

  /** Creates an or condition */
  public static ICondition or(Collection<? extends ICondition> conditions) {
    return new OrCondition(List.copyOf(conditions));
  }

  /** Creates an and condition */
  public static ICondition and(ICondition... conditions) {
    return new AndCondition(List.of(conditions));
  }

  /** Creates an and condition */
  public static ICondition and(Collection<? extends ICondition> conditions) {
    return new AndCondition(List.copyOf(conditions));
  }

  /** Serializes a single condition */
  public static JsonElement serialize(ICondition condition) {
    return ICondition.CODEC.encodeStart(JsonOps.INSTANCE, condition).getOrThrow();
  }

  /** Serializes a list of conditions */
  public static JsonArray serialize(ICondition... conditions) {
    JsonArray array = new JsonArray();
    for (ICondition condition : conditions) {
      array.add(serialize(condition));
    }
    return array;
  }

  /** Serializes a list of conditions */
  public static JsonArray serialize(Collection<? extends ICondition> conditions) {
    return serialize(conditions.toArray(new ICondition[0]));
  }
}
