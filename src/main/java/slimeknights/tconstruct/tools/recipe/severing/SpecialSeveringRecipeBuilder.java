package slimeknights.tconstruct.tools.recipe.severing;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.recipe.data.AbstractRecipeBuilder;
import slimeknights.tconstruct.library.recipe.modifiers.severing.SeveringRecipe;

/**
 * Builder for severing recipes that have only the base chance and looting bonus as fields.
 * PORT (DJ3 1.21.1): receitas de datagen agora sao objetos de receita reais, entao o builder recebe a fabrica da receita.
 */
@Setter
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "recipe")
public class SpecialSeveringRecipeBuilder extends AbstractRecipeBuilder<SpecialSeveringRecipeBuilder> {
  private final Factory factory;
  private float baseChance = 0.05f;
  private float lootingBonus = 0.01f;

  /** Doubles the drop chances for this rare mob */
  public SpecialSeveringRecipeBuilder rareMob() {
    baseChance = 0.1f;
    lootingBonus = 0.02f;
    return this;
  }

  @Override
  public void save(RecipeOutput consumer) {
    throw new UnsupportedOperationException("PORT (DJ3 1.21.1): use save(consumer, id)");
  }

  @Override
  public void save(RecipeOutput consumer, ResourceLocation id) {
    consumer.accept(id, factory.create(id, baseChance, lootingBonus), null);
  }

  /** Recipe constructor */
  @FunctionalInterface
  public interface Factory {
    SeveringRecipe create(ResourceLocation id, float baseChance, float lootingBonus);
  }
}
