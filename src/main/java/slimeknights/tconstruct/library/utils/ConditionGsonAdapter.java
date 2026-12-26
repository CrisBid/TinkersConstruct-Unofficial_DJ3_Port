package slimeknights.tconstruct.library.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.serialization.JsonOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import slimeknights.mantle.util.JsonHelper;

import java.lang.reflect.Type;

/** PORT (DJ3 1.21.1): replaces Mantle's removed {@code ConditionSerializer}, conditions are codec based in 1.21 */
public enum ConditionGsonAdapter implements JsonSerializer<ICondition>, JsonDeserializer<ICondition> {
  INSTANCE;

  @Override
  public ICondition deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
    return JsonHelper.parse(ICondition.CODEC, json);
  }

  @Override
  public JsonElement serialize(ICondition condition, Type type, JsonSerializationContext context) {
    return ICondition.CODEC.encodeStart(JsonOps.INSTANCE, condition).getOrThrow(JsonParseException::new);
  }
}
