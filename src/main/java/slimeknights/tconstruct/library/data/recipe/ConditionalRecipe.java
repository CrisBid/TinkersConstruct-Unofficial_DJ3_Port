package slimeknights.tconstruct.library.data.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TrueCondition;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * PORT (DJ3 1.21.1): replacement for Forge's ConditionalRecipe, removed in NeoForge 1.21.
 * NeoForge has no "first matching alternative" recipe file, so each alternative is saved as its own recipe whose conditions
 * are its own condition plus the negation of all previous conditions. The first alternative keeps the requested ID, later
 * alternatives get the suffix {@code _alt<index>}.
 */
public class ConditionalRecipe {
  private final List<ICondition> conditions = new ArrayList<>();
  private final List<Consumer<RecipeOutput>> recipes = new ArrayList<>();

  private ConditionalRecipe() {}

  /** Creates a new builder */
  public static ConditionalRecipe builder() {
    return new ConditionalRecipe();
  }

  /** Sets the condition for the next recipe */
  public ConditionalRecipe addCondition(ICondition condition) {
    if (conditions.size() != recipes.size()) {
      throw new IllegalStateException("Must add a recipe after each condition");
    }
    conditions.add(condition);
    return this;
  }

  /** Adds a recipe for the last condition */
  public ConditionalRecipe addRecipe(Consumer<RecipeOutput> recipe) {
    if (conditions.size() != recipes.size() + 1) {
      throw new IllegalStateException("Must add a condition before each recipe");
    }
    recipes.add(recipe);
    return this;
  }

  /** Kept for API compatibility, advancements are passed through from each recipe */
  public ConditionalRecipe generateAdvancement() {
    return this;
  }

  /** Saves all alternatives */
  public void build(RecipeOutput output, ResourceLocation id) {
    if (recipes.isEmpty() || conditions.size() != recipes.size()) {
      throw new IllegalStateException("Invalid conditional recipe " + id + ", need matching conditions and recipes");
    }
    List<ICondition> previous = new ArrayList<>();
    for (int i = 0; i < recipes.size(); i++) {
      ICondition condition = conditions.get(i);
      List<ICondition> combined = new ArrayList<>();
      for (ICondition old : previous) {
        combined.add(new NotCondition(old));
      }
      if (condition != TrueCondition.INSTANCE) {
        combined.add(condition);
      }
      ResourceLocation recipeId = i == 0 ? id : id.withSuffix("_alt" + i);
      ICondition[] array = combined.toArray(new ICondition[0]);
      recipes.get(i).accept(new Redirect(output, recipeId, array));
      previous.add(condition);
      // nothing after an always true condition can load
      if (condition == TrueCondition.INSTANCE) {
        break;
      }
    }
  }

  /** Output redirecting the recipe to the given ID with extra conditions */
  private record Redirect(RecipeOutput parent, ResourceLocation id, ICondition[] extra) implements RecipeOutput {
    @Override
    public Advancement.Builder advancement() {
      return parent.advancement();
    }

    @Override
    public void accept(ResourceLocation ignored, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
      ICondition[] all = Arrays.copyOf(extra, extra.length + conditions.length);
      System.arraycopy(conditions, 0, all, extra.length, conditions.length);
      // conditions in a recipe file are all required, so no need to wrap in an and condition
      parent.accept(id, recipe, null, all);
    }
  }
}
