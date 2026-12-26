package slimeknights.tconstruct.library.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import slimeknights.mantle.data.codec.JsonMapCodec;

/**
 * PORT (DJ3 1.21.1): recipe serializer written against JSON and buffers like the 1.20 serializers, wrapped into the 1.21 codec pair.
 * Used for Tinkers' extensions of vanilla crafting recipes, which mix vanilla codecs with custom fields.
 */
public abstract class JsonRecipeSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
  private final MapCodec<T> codec = new JsonMapCodec<>() {
    @Override
    protected T deserialize(JsonObject json, DynamicOps<?> ops) {
      return fromJson(json, jsonOps(ops));
    }

    @Override
    protected JsonObject serialize(T object, DynamicOps<?> ops) {
      return toJson(object, jsonOps(ops));
    }

    @Override
    protected String codecError() {
      return JsonRecipeSerializer.this.toString();
    }
  };
  private final StreamCodec<RegistryFriendlyByteBuf,T> streamCodec = StreamCodec.of((buffer, recipe) -> toNetwork(buffer, recipe), this::fromNetwork);

  /** Parses the recipe from JSON */
  protected abstract T fromJson(JsonObject json, DynamicOps<JsonElement> ops);

  /** Writes the recipe to JSON */
  protected abstract JsonObject toJson(T recipe, DynamicOps<JsonElement> ops);

  /** Reads the recipe from the network */
  protected abstract T fromNetwork(RegistryFriendlyByteBuf buffer);

  /** Writes the recipe to the network */
  protected abstract void toNetwork(RegistryFriendlyByteBuf buffer, T recipe);

  @Override
  public MapCodec<T> codec() {
    return codec;
  }

  @Override
  public StreamCodec<RegistryFriendlyByteBuf,T> streamCodec() {
    return streamCodec;
  }


  /* Helpers */

  /** Gets JSON ops keeping the registry access of the given ops */
  public static DynamicOps<JsonElement> jsonOps(DynamicOps<?> ops) {
    if (ops instanceof RegistryOps<?> registryOps) {
      return registryOps.withParent(JsonOps.INSTANCE);
    }
    return JsonOps.INSTANCE;
  }

  /** Parses an object using the given serializer's map codec */
  public static <R> R parse(MapCodec<R> codec, JsonObject json, DynamicOps<JsonElement> ops) {
    return codec.codec().parse(ops, json).getOrThrow(JsonParseException::new);
  }

  /** Encodes an object using the given serializer's map codec */
  public static <R> JsonObject encode(MapCodec<R> codec, R value, DynamicOps<JsonElement> ops) {
    return codec.codec().encodeStart(ops, value).getOrThrow(IllegalStateException::new).getAsJsonObject();
  }
}
