package slimeknights.tconstruct.library.data.recipe;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.conditions.ICondition;
import slimeknights.tconstruct.library.recipe.JsonRecipeSerializer;
import slimeknights.tconstruct.library.recipe.TinkerRecipeId;

import javax.annotation.Nullable;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * PORT (DJ3 1.21.1): replaces the 1.20 {@code FinishedRecipe} wrappers. Transforms each recipe before passing it to the wrapped output.
 */
public record MappingRecipeOutput(RecipeOutput base, BiFunction<ResourceLocation,Recipe<?>,Recipe<?>> mapper) implements RecipeOutput {
  @Override
  public Advancement.Builder advancement() {
    return base.advancement();
  }

  @Override
  public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
    base.accept(id, mapper.apply(id, recipe), advancement, conditions);
  }

  /**
   * Converts a recipe into another serializer by round tripping through JSON, allowing the JSON to be modified in between.
   * Used to extend vanilla recipes built by vanilla builders, whose internals are not accessible.
   */
  @SuppressWarnings("unchecked")
  public static Recipe<?> convert(ResourceLocation id, Recipe<?> original, RecipeSerializer<?> target, Consumer<JsonObject> patch) {
    MapCodec<Recipe<?>> originalCodec = (MapCodec<Recipe<?>>) original.getSerializer().codec();
    JsonObject json = JsonRecipeSerializer.encode(originalCodec, original, slimeknights.tconstruct.library.data.DatagenContext.ops());
    patch.accept(json);
    MapCodec<? extends Recipe<?>> targetCodec = target.codec();
    return TinkerRecipeId.withId(id, () -> JsonRecipeSerializer.parse(targetCodec, json, slimeknights.tconstruct.library.data.DatagenContext.ops()));
  }
}
