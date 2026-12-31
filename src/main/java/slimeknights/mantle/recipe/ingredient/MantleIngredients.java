package slimeknights.mantle.recipe.ingredient;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import slimeknights.mantle.recipe.data.ItemNameIngredient;
import slimeknights.mantle.recipe.data.NBTNameIngredient;

/** Registers Mantle's custom ingredient serializers */
@SuppressWarnings("unused")
public class MantleIngredients {
  private MantleIngredients() {}

  /** Registers the custom ingredient serializers with Fabric's ingredient registry */
  public static void init() {
    CustomIngredientSerializer.register(PotionIngredient.SERIALIZER);
    CustomIngredientSerializer.register(PotionDisplayIngredient.SERIALIZER);
    CustomIngredientSerializer.register(FluidContainerIngredient.SERIALIZER);
    //? if >=1.21.2
    /*CustomIngredientSerializer.register(slimeknights.mantle.recipe.helper.IngredientHelper.Empty.SERIALIZER);*/
    // datagen-only ingredients, registered so their codec can serialize during data generation
    CustomIngredientSerializer.register(ItemNameIngredient.SERIALIZER);
    CustomIngredientSerializer.register(NBTNameIngredient.SERIALIZER);
  }
}
