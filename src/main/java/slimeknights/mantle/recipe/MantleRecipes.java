package slimeknights.mantle.recipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import slimeknights.mantle.registration.RegistryEntry;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.recipe.cooking.BlastingResultRecipe;
import slimeknights.mantle.recipe.cooking.CampfireResultRecipe;
import slimeknights.mantle.recipe.cooking.SmeltingResultRecipe;
import slimeknights.mantle.recipe.cooking.SmokingResultRecipe;
import slimeknights.mantle.recipe.crafting.ShapedFallbackRecipe;
import slimeknights.mantle.recipe.crafting.ShapedRetexturedRecipe;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;

/** Handles any custom recipes added by Mantle */
public class MantleRecipes {
  private static final SynchronizedDeferredRegister<RecipeSerializer<?>> RECIPES = SynchronizedDeferredRegister.create(Registries.RECIPE_SERIALIZER, Mantle.modId);

  private MantleRecipes() {}

  /** Loads the class, so the serializers are queued for registration */
  public static void init() {}


  // crafting
  public static final RegistryEntry<RecipeSerializer<?>, /*? if >=26.1 {*//*RecipeSerializer<ShapedFallbackRecipe>*//*?} else {*/ShapedFallbackRecipe.Serializer/*?}*/> CRAFTING_SHAPED_FALLBACK = RECIPES.register("crafting_shaped_fallback", /*? if >=26.1 {*//*() -> new ShapedFallbackRecipe.Serializer().toSerializer()*//*?} else {*/ShapedFallbackRecipe.Serializer::new/*?}*/);
  public static final RegistryEntry<RecipeSerializer<?>, /*? if >=26.1 {*//*RecipeSerializer<ShapedRetexturedRecipe>*//*?} else {*/ShapedRetexturedRecipe.Serializer/*?}*/> CRAFTING_SHAPED_RETEXTURED = RECIPES.register("crafting_shaped_retextured", /*? if >=26.1 {*//*() -> new ShapedRetexturedRecipe.Serializer().toSerializer()*//*?} else {*/ShapedRetexturedRecipe.Serializer::new/*?}*/);
  // cooking
  public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<SmeltingResultRecipe>> SMELTING = RECIPES.register("smelting", () -> LoadableRecipeSerializer.of(SmeltingResultRecipe.LOADABLE));
  public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<BlastingResultRecipe>> BLASTING = RECIPES.register("blasting", () -> LoadableRecipeSerializer.of(BlastingResultRecipe.LOADABLE));
  public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<SmokingResultRecipe>> SMOKING = RECIPES.register("smoking", () -> LoadableRecipeSerializer.of(SmokingResultRecipe.LOADABLE));
  public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<CampfireResultRecipe>> CAMPFIRE = RECIPES.register("campfire", () -> LoadableRecipeSerializer.of(CampfireResultRecipe.LOADABLE));
}
