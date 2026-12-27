package slimeknights.tconstruct.library.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import slimeknights.mantle.data.loadable.Loadable;

import java.lang.reflect.Type;

/**
 * PORT (DJ3 1.21.1): no Mantle 1.20 todo {@link Loadable} era tambem um adaptador do Gson; no 1.21 nao e mais,
 * e o {@code GsonBuilder#registerTypeAdapter} rejeita o objeto. Este wrapper restaura o comportamento.
 */
public record LoadableGsonAdapter<T>(Loadable<T> loadable) implements JsonSerializer<T>, JsonDeserializer<T> {
  /** Wraps the loadable as a Gson adapter */
  public static <T> LoadableGsonAdapter<T> of(Loadable<T> loadable) {
    return new LoadableGsonAdapter<>(loadable);
  }

  @Override
  public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
    return loadable.convert(json, typeOfT.getTypeName());
  }

  @Override
  public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
    return loadable.serialize(src);
  }
}
