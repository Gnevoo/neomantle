package slimeknights.mantle.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * Extension of {@link Recipe} to set some methods that always set.
 * @param <C>  Inventory type
 */
public interface ICommonRecipe<C extends RecipeInput> extends Recipe<C> {
  //? if <1.19.4 {
  /*default ItemStack assemble(C inv, net.minecraft.core.RegistryAccess access) {
    return getResultItem(access).copy();
  }

  @Override
  default ItemStack assemble(C inv) {
    return assemble(inv, (net.minecraft.core.RegistryAccess) null);
  }

  ItemStack getResultItem(net.minecraft.core.RegistryAccess access);

  @Override
  default ItemStack getResultItem() {
    return getResultItem((net.minecraft.core.RegistryAccess) null);
  }
  *///?} else {
  /*? if <26.1 {*/@Override/*?}*/
  default ItemStack assemble(C inv, /*? if >=1.20.5 {*/HolderLookup.Provider/*?} else {*//*net.minecraft.core.RegistryAccess*//*?}*/ access) {
    return getResultItem(access).copy();
  }
  //?}

  //? if >=1.21.2 {
  /*/^* Result to show, Minecraft does not have it since 1.21.2 ^/
  default ItemStack getResultItem(HolderLookup.Provider access) {
    return ItemStack.EMPTY;
  }

  /^* Ingredients to show, Minecraft does not have them since 1.21.2 ^/
  default net.minecraft.core.NonNullList<net.minecraft.world.item.crafting.Ingredient> getIngredients() {
    return net.minecraft.core.NonNullList.create();
  }

  @Override
  default net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
    return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
  }

  @Override
  default net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
    return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
  }

  @Override
  default boolean showNotification() {
    return false;
  }
  *///?} else {
  /** @deprecated Means nothing outside of crafting tables */
  @Deprecated
  @Override
  default boolean canCraftInDimensions(int width, int height) {
    return true;
  }
  //?}

  /**
   * Returns true to hide this recipe from the recipe book. Needed until Forge has proper recipe book support.
   * @return  True
   */
  @Override
  default boolean isSpecial() {
    return true;
  }

  //? if >=26.1 {
  /*@Override
  default ItemStack assemble(C inv) {
    return assemble(inv, slimeknights.mantle.util.RegistryCompat.registryAccess());
  }

  /^* Group to show, empty as our recipes are not in the recipe book ^/
  default String getGroup() {
    return "";
  }

  @Override
  default String group() {
    return getGroup();
  }
  *///?}
}
