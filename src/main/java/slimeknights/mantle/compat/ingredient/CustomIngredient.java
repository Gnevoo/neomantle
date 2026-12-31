package slimeknights.mantle.compat.ingredient;

//? if <1.19 {
/*import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

// Ingredient with its own rules, which the Fabric API has since 1.19
public interface CustomIngredient {
  boolean test(ItemStack stack);

  List<ItemStack> getMatchingStacks();

  boolean requiresTesting();

  CustomIngredientSerializer<?> getSerializer();

  default Ingredient toVanilla() {
    return new VanillaIngredient(this);
  }
}
*///?}
