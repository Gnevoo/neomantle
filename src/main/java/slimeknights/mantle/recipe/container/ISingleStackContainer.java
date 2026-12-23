package slimeknights.mantle.recipe.container;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;


/**
 * {@link Recipe} extension for an inventory wrapper containing a single item. Primarily used for furnace like recipes.
 */
public interface ISingleStackContainer extends RecipeInput {
  /**
   * Gets the relevant item in this inventory
   * @return  Contained item
   */
  ItemStack getStack();

  /* Multistack methods, redundant now */

  /** @deprecated use {{@link #getStack()}} */
  @Deprecated
  @Override
  default ItemStack getItem(int index) {
    return index == 0 ? getStack() : ItemStack.EMPTY;
  }

  @Override
  default boolean isEmpty() {
    return getStack().isEmpty();
  }

  /** @deprecated always 1, not useful */
  @Deprecated
  @Override
  default int size() {
    return 1;
  }
}
