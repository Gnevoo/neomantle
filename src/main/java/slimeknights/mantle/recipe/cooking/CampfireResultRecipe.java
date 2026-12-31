package slimeknights.mantle.recipe.cooking;

import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.MantleRecipes;
import slimeknights.mantle.recipe.helper.ItemOutput;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;

/** Extension of {@link CampfireCookingRecipe} to support {@link ItemOutput} */
@Getter
public class CampfireResultRecipe extends CampfireCookingRecipe implements CookingResultRecipe {
  public static LoadableField<Integer, AbstractCookingRecipe> COOKING_TIME_FIELD = IntLoadable.FROM_ONE.defaultField("cooking_time", 600, true, AbstractCookingRecipe::getCookingTime);
  public static final RecordLoadable<CampfireResultRecipe> LOADABLE = RecordLoadable.create(
    //? if <1.20.2 {
    /*slimeknights.mantle.data.loadable.field.ContextKey.ID.requiredField(),
    *///?}
    LoadableRecipeSerializer.RECIPE_GROUP, CookingResultRecipe.CATEGORY_FIELD,
    IngredientLoadable.DISALLOW_EMPTY.requiredField("ingredient", r -> r./*? if >=1.21.2 {*//*input()*//*?} else {*/ingredient/*?}*/),
    RESULT_FIELD, EXPERIENCE_FIELD, COOKING_TIME_FIELD,
    CampfireResultRecipe::new);

  private final ItemOutput result;
  //? if >=1.20.2 {
  public CampfireResultRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemOutput result, float experience, int cookingTime) {
    //? if >=26.1 {
    /*super(new net.minecraft.world.item.crafting.Recipe.CommonInfo(true), new CookingBookInfo(category, group), ingredient, CookingResultRecipe.vanillaResult(result), experience, cookingTime);
    *///?} else
    super(group, category, ingredient, ItemStack.EMPTY, experience, cookingTime);
    this.result = result;
  }
  //?} else {
  /*public CampfireResultRecipe(net.minecraft.resources.ResourceLocation id, String group, CookingBookCategory category, Ingredient ingredient, ItemOutput result, float experience, int cookingTime) {
    super(id, group, category, ingredient, ItemStack.EMPTY, experience, cookingTime);
    this.result = result;
  }

  public CampfireResultRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemOutput result, float experience, int cookingTime) {
    this(new net.minecraft.resources.ResourceLocation("mantle", "unknown"), group, category, ingredient, result, experience, cookingTime);
  }
  *///?}

  @Override
  public RecipeSerializer<?> getSerializer() {
    return MantleRecipes.CAMPFIRE.get();
  }

  //? if <1.19.4 {
  /*@Override
  public ItemStack getResultItem() {
    return result.get();
  }

  @Override
  public ItemStack assemble(SingleRecipeInput input) {
    return result.copy();
  }

  *///?}
  //? if >=1.19.4 <1.21.2
  @Override
  public ItemStack getResultItem(/*? if >=1.20.5 {*/HolderLookup.Provider/*?} else {*//*net.minecraft.core.RegistryAccess*//*?}*/ registries) {
    return result.get();
  }

  /*? if >=1.19.4 {*/@Override/*?}*/
  //? if >=26.1 {
  /*public ItemStack assemble(SingleRecipeInput input) {
  *///?} else if >=1.20.5 {
  public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
  //?} else {
  /*public ItemStack assemble(SingleRecipeInput input, net.minecraft.core.RegistryAccess registries) {
  *///?}
    return result.copy();
  }

  //? if >=26.1 {
  /*@Override
  public java.util.List<net.minecraft.world.item.crafting.display.RecipeDisplay> display() {
    return CookingResultRecipe.display(this, result, furnaceIcon());
  }
  *///?}
}
