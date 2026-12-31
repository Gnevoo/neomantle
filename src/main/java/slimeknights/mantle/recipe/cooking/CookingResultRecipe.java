package slimeknights.mantle.recipe.cooking;

import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.primitive.EnumLoadable;
import slimeknights.mantle.data.loadable.primitive.FloatLoadable;
import slimeknights.mantle.recipe.helper.ItemOutput;

/** Simplifies the serializers for result recipes */
public interface CookingResultRecipe {
  LoadableField<CookingBookCategory, AbstractCookingRecipe> CATEGORY_FIELD = new EnumLoadable<>(CookingBookCategory.class).defaultField("category", CookingBookCategory.MISC, true, /*? if <1.19.3 {*//*recipe -> CookingBookCategory.MISC*//*?} else {*/AbstractCookingRecipe::category/*?}*/);
  LoadableField<Float, AbstractCookingRecipe> EXPERIENCE_FIELD = FloatLoadable.FROM_ZERO.defaultField("experience",0f, AbstractCookingRecipe::getExperience);
  LoadableField<ItemOutput,CookingResultRecipe> RESULT_FIELD = ItemOutput.Loadable.REQUIRED_STACK.requiredField("result", CookingResultRecipe::getResult);

  /** Gets the recipe result */
  ItemOutput getResult();

  //? if >=26.1 {
  /*/^* Result for the constructor of Minecraft, which cannot be empty nor have a tag. It is not used, as our recipes override everything that reads it ^/
  static net.minecraft.world.item.ItemStackTemplate vanillaResult(ItemOutput result) {
    if (result.getTag() == null && !result.get().isEmpty()) {
      return net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(result.get());
    }
    return new net.minecraft.world.item.ItemStackTemplate(net.minecraft.world.item.Items.BARRIER);
  }

  /^* Same as in Minecraft, with the result of the recipe ^/
  static java.util.List<net.minecraft.world.item.crafting.display.RecipeDisplay> display(AbstractCookingRecipe recipe, ItemOutput result, net.minecraft.world.item.Item icon) {
    net.minecraft.world.item.ItemStack stack = result.get();
    return java.util.List.of(new net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay(
      recipe.input().display(), net.minecraft.world.item.crafting.display.SlotDisplay.AnyFuel.INSTANCE,
      stack.isEmpty() ? net.minecraft.world.item.crafting.display.SlotDisplay.Empty.INSTANCE : new net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay(net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(stack)),
      new net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay(icon), recipe.cookingTime(), recipe.experience()));
  }
  *///?}
}
