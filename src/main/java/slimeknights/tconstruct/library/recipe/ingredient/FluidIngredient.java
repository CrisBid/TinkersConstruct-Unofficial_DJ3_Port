package slimeknights.tconstruct.library.recipe.ingredient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.registration.object.FluidObject;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.ArrayList;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): Mantle 1.21 removed its sized fluid ingredient in favor of NeoForge's FluidIngredient/SizedFluidIngredient (commit 63de3d72).
 * Tinkers' melting, casting, alloying and fuel recipes are built around the old one (amount per matched fluid), so this is a port of
 * Mantle 1.20's {@code slimeknights.mantle.recipe.ingredient.FluidIngredient}, keeping the same JSON and network format.
 */
public abstract class FluidIngredient {
  /** Empty fluid ingredient, matching only empty fluids */
  public static final FluidIngredient EMPTY = new FluidMatch(Fluids.EMPTY, 0);

  /* Constructors */

  /** Creates a new ingredient using the given fluid and amount */
  public static FluidIngredient of(Fluid fluid, int amount) {
    if (fluid == Fluids.EMPTY || amount <= 0) {
      return EMPTY;
    }
    return new FluidMatch(fluid, amount);
  }

  /** Creates a new ingredient using the given fluidstack */
  public static FluidIngredient of(FluidStack stack) {
    return of(stack.getFluid(), stack.getAmount());
  }

  /** Creates a new ingredient from the given fluid object, preferring its common tag (same as Mantle 1.20's {@code FluidObject#ingredient(int)}) */
  public static FluidIngredient of(FluidObject<?> fluid, int amount) {
    TagKey<Fluid> tag = fluid.getCommonTag();
    if (tag != null) {
      return of(tag, amount);
    }
    return of(fluid.get(), amount);
  }

  /** Creates a new fluid ingredient from the given tag */
  public static FluidIngredient of(TagKey<Fluid> fluid, int amount) {
    return new TagMatch(fluid, amount);
  }

  /** Creates a new compound ingredient from the given list of ingredients */
  public static FluidIngredient of(FluidIngredient... ingredients) {
    return of(List.of(ingredients));
  }

  /** Creates a new compound ingredient from the given list of ingredients */
  public static FluidIngredient of(List<FluidIngredient> ingredients) {
    if (ingredients.size() == 1) {
      return ingredients.get(0);
    }
    return new Compound(ingredients);
  }

  /** Cached list of display fluids */
  private List<FluidStack> displayFluids;

  /** Checks if the given fluid matches this ingredient. Note that this does not check the amount */
  public abstract boolean test(Fluid fluid);

  /** Gets the amount of the given fluid needed for the recipe */
  public abstract int getAmount(Fluid fluid);

  /** Checks if the given fluid stack matches this ingredient, including the amount */
  public boolean test(FluidStack stack) {
    Fluid fluid = stack.getFluid();
    return stack.getAmount() >= getAmount(fluid) && test(stack.getFluid());
  }

  /** Gets a list of fluid stacks contained in this ingredient for display, filtering out flowing fluids */
  public List<FluidStack> getFluids() {
    if (displayFluids == null) {
      displayFluids = getAllFluids().stream().filter(stack -> {
        Fluid fluid = stack.getFluid();
        return fluid.isSource(fluid.defaultFluidState());
      }).toList();
    }
    return displayFluids;
  }

  /** Gets a list of all fluids matched by this ingredient */
  protected abstract List<FluidStack> getAllFluids();

  /** Serializes this ingredient to JSON */
  protected abstract JsonElement serializeJson();

  /** Serializes this ingredient to JSON */
  public JsonElement serialize() {
    return serializeJson();
  }


  /* Loadable */

  /** Loadable for a fluid ingredient, same format as Mantle 1.20 */
  public static final Loadable<FluidIngredient> LOADABLE = new Loadable<>() {
    @Override
    public FluidIngredient convert(JsonElement element, String key, TypedMap context) {
      if (element.isJsonArray()) {
        JsonArray array = element.getAsJsonArray();
        if (array.size() < 2) {
          throw new JsonSyntaxException("Expected " + key + " to have at least 2 elements");
        }
        List<FluidIngredient> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
          list.add(convertObject(array.get(i), key + '[' + i + ']', context));
        }
        return new Compound(list);
      }
      return convertObject(element, key, context);
    }

    private FluidIngredient convertObject(JsonElement element, String key, TypedMap context) {
      if (!element.isJsonObject()) {
        throw new JsonSyntaxException("Expected " + key + " to be a JSON object");
      }
      JsonObject json = element.getAsJsonObject();
      int amount = json.has("amount") ? json.get("amount").getAsInt() : 0;
      if (amount < 1) {
        throw new JsonSyntaxException("Fluid ingredient " + key + " must have an amount of at least 1");
      }
      if (json.has("tag")) {
        return new TagMatch(Loadables.FLUID_TAG.convert(json.get("tag"), "tag", context), amount);
      }
      String fluidKey = json.has("fluid") ? "fluid" : "name";
      if (!json.has(fluidKey)) {
        throw new JsonSyntaxException("Fluid ingredient " + key + " must set either 'fluid' or 'tag'");
      }
      return new FluidMatch(Loadables.FLUID.convert(json.get(fluidKey), fluidKey, context), amount);
    }

    @Override
    public JsonElement serialize(FluidIngredient object, TypedMap context) {
      return object.serializeJson();
    }

    @Override
    public FluidIngredient decode(RegistryFriendlyByteBuf buffer, TypedMap context) {
      int size = buffer.readVarInt();
      // PORT (DJ3 1.21.1): keep the EMPTY instance, recipes such as solid melting fuels compare against it by reference
      if (size == 0) {
        return EMPTY;
      }
      List<FluidIngredient> list = new ArrayList<>(size);
      for (int i = 0; i < size; i++) {
        list.add(FluidIngredient.of(FluidStack.OPTIONAL_STREAM_CODEC.decode(buffer)));
      }
      return size == 1 ? list.get(0) : new Compound(list);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, FluidIngredient value, TypedMap context) {
      List<FluidStack> fluids = value.getAllFluids();
      buffer.writeVarInt(fluids.size());
      for (FluidStack fluid : fluids) {
        FluidStack.OPTIONAL_STREAM_CODEC.encode(buffer, fluid);
      }
    }
  };


  /* Implementations */

  /** Fluid ingredient that matches a single fluid */
  private static class FluidMatch extends FluidIngredient {
    private final Fluid fluid;
    private final int amount;

    private FluidMatch(Fluid fluid, int amount) {
      this.fluid = fluid;
      this.amount = amount;
    }

    @Override
    public boolean test(Fluid fluid) {
      return fluid == this.fluid;
    }

    @Override
    public int getAmount(Fluid fluid) {
      return amount;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      if (fluid == Fluids.EMPTY) {
        return List.of();
      }
      return List.of(new FluidStack(fluid, amount));
    }

    @Override
    protected JsonElement serializeJson() {
      JsonObject json = new JsonObject();
      json.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
      json.addProperty("amount", amount);
      return json;
    }
  }

  /**
   * PORT (DJ3 1.21.1): substitui o FluidNameIngredient do Mantle 1.20 (removido).
   * So para datagen: referencia um fluido de outro mod pelo ID sem precisar dele registrado.
   */
  public static FluidIngredient ofName(ResourceLocation fluid, int amount) {
    return new NameMatch(fluid, amount);
  }

  /** Datagen only ingredient matching a fluid by name */
  private static class NameMatch extends FluidIngredient {
    private final ResourceLocation name;
    private final int amount;

    private NameMatch(ResourceLocation name, int amount) {
      this.name = name;
      this.amount = amount;
    }

    @Override
    public boolean test(Fluid fluid) {
      return name.equals(BuiltInRegistries.FLUID.getKey(fluid));
    }

    @Override
    public int getAmount(Fluid fluid) {
      return amount;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      return BuiltInRegistries.FLUID.getOptional(name).map(fluid -> List.of(new FluidStack(fluid, amount))).orElse(List.of());
    }

    @Override
    protected JsonElement serializeJson() {
      JsonObject json = new JsonObject();
      json.addProperty("fluid", name.toString());
      json.addProperty("amount", amount);
      return json;
    }
  }

  /** Fluid ingredient that matches a tag */
  private static class TagMatch extends FluidIngredient {
    private final TagKey<Fluid> tag;
    private final int amount;

    private TagMatch(TagKey<Fluid> tag, int amount) {
      this.tag = tag;
      this.amount = amount;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean test(Fluid fluid) {
      return fluid.is(tag);
    }

    @Override
    public int getAmount(Fluid fluid) {
      return amount;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      return RegistryHelper.getTagValueStream(BuiltInRegistries.FLUID, tag).map(fluid -> new FluidStack(fluid, amount)).toList();
    }

    @Override
    protected JsonElement serializeJson() {
      JsonObject json = new JsonObject();
      json.addProperty("tag", tag.location().toString());
      json.addProperty("amount", amount);
      return json;
    }
  }

  /** Fluid ingredient that matches any of a list of ingredients */
  private static class Compound extends FluidIngredient {
    private final List<FluidIngredient> ingredients;

    private Compound(List<FluidIngredient> ingredients) {
      this.ingredients = ingredients;
    }

    @Override
    public boolean test(Fluid fluid) {
      for (FluidIngredient ingredient : ingredients) {
        if (ingredient.test(fluid)) {
          return true;
        }
      }
      return false;
    }

    @Override
    public boolean test(FluidStack stack) {
      for (FluidIngredient ingredient : ingredients) {
        if (ingredient.test(stack)) {
          return true;
        }
      }
      return false;
    }

    @Override
    public int getAmount(Fluid fluid) {
      for (FluidIngredient ingredient : ingredients) {
        if (ingredient.test(fluid)) {
          return ingredient.getAmount(fluid);
        }
      }
      return 0;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      return ingredients.stream().flatMap(ingredient -> ingredient.getAllFluids().stream()).toList();
    }

    @Override
    protected JsonElement serializeJson() {
      JsonArray array = new JsonArray();
      for (FluidIngredient ingredient : ingredients) {
        array.add(ingredient.serializeJson());
      }
      return array;
    }
  }
}
