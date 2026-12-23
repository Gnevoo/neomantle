package slimeknights.mantle.data.loadable.common;

import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.MinecraftTest;
import slimeknights.mantle.data.loadable.field.LoadableField;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IngredientLoadableTest extends MinecraftTest {
  private static final LoadableField<Ingredient,Ingredient> FIELD = IngredientLoadable.ALLOW_EMPTY.defaultField("input", Ingredient.EMPTY, Function.identity());

  private static JsonObject serialize(Ingredient ingredient) {
    JsonObject json = new JsonObject();
    FIELD.serialize(ingredient, json);
    return json;
  }

  @Test
  void emptyDefault_isSkipped() {
    assertFalse(serialize(Ingredient.EMPTY).has("input"));
  }

  @Test
  void vanillaIngredient_isSerialized() {
    assertTrue(serialize(Ingredient.of(Items.STICK)).has("input"));
  }

  /** Custom ingredients have no vanilla values, so vanilla says they are equal to the empty ingredient */
  @Test
  void customIngredient_isNotMistakenForEmpty() {
    Ingredient custom = DefaultCustomIngredients.any(Ingredient.of(Items.STICK), Ingredient.of(Items.STONE));
    assertTrue(serialize(custom).has("input"));
  }
}
