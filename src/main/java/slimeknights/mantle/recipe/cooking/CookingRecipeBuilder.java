package slimeknights.mantle.recipe.cooking;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.mojang.datafixers.util.Function6;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.recipe.data.AbstractRecipeBuilder;
import slimeknights.mantle.recipe.helper.ItemOutput;

/**
 * Builder for {@link SmeltingResultRecipe}, {@link BlastingResultRecipe}, {@link SmokingResultRecipe}, and {@link CampfireResultRecipe}.
 * Can also be used as a single builder for {@link SmeltingRecipe}, {@link BlastingRecipe}, {@link SmokingRecipe}, and {@link CampfireCookingRecipe} to share fields.
 */
@SuppressWarnings("unused")
@CanIgnoreReturnValue
public class CookingRecipeBuilder<T extends CookingRecipeBuilder<T>> extends AbstractRecipeBuilder<T> {
  protected final ItemOutput result;
  protected float experience = 1.0f;
  protected int cookingTime = 200;
  protected Ingredient ingredient = Ingredient.EMPTY;
  protected CookingBookCategory category = CookingBookCategory.MISC;
  protected CookingType type = CookingType.SMELTING;
  protected boolean forceItemOutput = false;

  protected CookingRecipeBuilder(ItemOutput result) {
    this.result = result;
    // automatically set the category based on the result item, as long as it's not a tag
    // based off how furnace recipes set categories
    if (result.getTag() == null) {
      Item item = result.get().getItem();
      if (item.components().has(DataComponents.FOOD)) {
        category = CookingBookCategory.FOOD;
      } else if (item instanceof BlockItem) {
        category = CookingBookCategory.BLOCKS;
      }
    }
  }

  /** Creates a new builder instance */
  public static CookingRecipeBuilder<?> builder(ItemOutput result) {
    return new CookingRecipeBuilder<>(result);
  }

  /** Creates a new builder instance */
  public static CookingRecipeBuilder<?> builder(ItemLike output, int amount) {
    return builder(ItemOutput.fromItem(output, amount));
  }

  /** Creates a new builder instance */
  public static CookingRecipeBuilder<?> builder(ItemLike output) {
    return builder(output, 1);
  }

  /** Creates a new builder instance for a tag with the given size */
  public static CookingRecipeBuilder<?> builder(TagKey<Item> result, int amount) {
    return builder(ItemOutput.fromTag(result, amount));
  }

  /** Creates a new builder instance for a tag with size of 1 */
  public static CookingRecipeBuilder<?> builder(TagKey<Item> result) {
    return builder(result, 1);
  }


  /**
   * Sets the type of {@link #save(RecipeOutput, ResourceLocation)} for conditional recipe wrappers.
   * Note you can also just directly use {@link #saveSmelting(RecipeOutput, ResourceLocation)}, {@link #saveBlasting(RecipeOutput, ResourceLocation)},
   * {@link #saveSmoking(RecipeOutput, ResourceLocation)}, and {@link #saveCampfire(RecipeOutput, ResourceLocation)} directly.
   */
  public T type(CookingType type) {
    this.type = type;
    return self();
  }

  /** Sets the recipe book category for this recipe. */
  public T category(CookingBookCategory category) {
    this.category = category;
    return self();
  }

  /** Sets the input ingredient */
  public T requires(Ingredient ingredient) {
    this.ingredient = ingredient;
    return self();
  }

  /** Sets the input ingredient */
  public T requires(ItemLike item) {
    return requires(Ingredient.of(item));
  }

  /** Sets the input ingredient */
  public T requires(TagKey<Item> tag) {
    return requires(Ingredient.of(tag));
  }

  /** Sets the XP gain from this recipe */
  public T experience(float experience) {
    this.experience = experience;
    return self();
  }

  /** Sets the cooking time for this recipe relative to smelting. Note its halved for {@link CookingType#BLASTING} and {@link CookingType#SMOKING} and tripled for {@link CookingType#CAMPFIRE} */
  public T cookingTime(int cookingTime) {
    this.cookingTime = cookingTime;
    return self();
  }

  /** Forces the recipe to serialize using the Mantle serializers with {@link ItemOutput} even if it could serialize as {@link ItemStack}. */
  public T forceItemOutput() {
    this.forceItemOutput = true;
    return self();
  }


  /** Helper to save a recipe */
  protected T save(RecipeOutput output, ResourceLocation id, CookingType cookingType) {
    if (ingredient == Ingredient.EMPTY) {
      throw new IllegalStateException("Ingredient must be set");
    }
    output.accept(/*? if >=1.21.2 {*//*slimeknights.mantle.util.RegistryCompat.recipe(id)*//*?} else {*/id/*?}*/, cookingType.create(/*? if <1.20.2 {*//*id, *//*?}*/group, category, ingredient, result, experience, cookingTime, forceItemOutput), buildOptionalAdvancement(id, "cooking"));
    return self();
  }

  /** Saves the smelting recipe */
  public T saveSmelting(RecipeOutput output, ResourceLocation id) {
    return save(output, id, CookingType.SMELTING);
  }

  /** Saves the blasting recipe */
  public T saveBlasting(RecipeOutput output, ResourceLocation id) {
    return save(output, id, CookingType.BLASTING);
  }

  /** Saves the smoking recipe */
  public T saveSmoking(RecipeOutput output, ResourceLocation id) {
    return save(output, id, CookingType.SMOKING);
  }

  /** Saves the campfire recipe */
  public T saveCampfire(RecipeOutput output, ResourceLocation id) {
    return save(output, id, CookingType.CAMPFIRE);
  }

  @Override
  public void save(RecipeOutput output) {
    save(output, Loadables.ITEM.getKey(result.get().getItem()));
  }

  @Override
  public void save(RecipeOutput output, ResourceLocation id) {
    save(output, id, type);
  }

  /** Helper to change the cooking type in {@link #save(RecipeOutput, ResourceLocation)} for conditional recipe wrappers */
  @RequiredArgsConstructor
  public enum CookingType {
    SMELTING(/*? if >=26.1 || <1.19.3 {*//*vanilla(SmeltingRecipe::new)*//*?} else {*/SmeltingRecipe::new/*?}*/, SmeltingResultRecipe::new),
    BLASTING(/*? if >=26.1 || <1.19.3 {*//*vanilla(BlastingRecipe::new)*//*?} else {*/BlastingRecipe::new/*?}*/, BlastingResultRecipe::new),
    SMOKING(/*? if >=26.1 || <1.19.3 {*//*vanilla(SmokingRecipe::new)*//*?} else {*/SmokingRecipe::new/*?}*/, SmokingResultRecipe::new),
    CAMPFIRE(/*? if >=26.1 || <1.19.3 {*//*vanilla(CampfireCookingRecipe::new)*//*?} else {*/CampfireCookingRecipe::new/*?}*/, CampfireResultRecipe::new);

    //? if >=1.20.2 {
    private final Function6<String,CookingBookCategory,Ingredient,ItemStack,Float,Integer,Recipe<?>> vanillaConstructor;
    private final Function6<String,CookingBookCategory,Ingredient,ItemOutput,Float,Integer,Recipe<?>> mantleConstructor;
    //?} else {
    /*private final com.mojang.datafixers.util.Function7<ResourceLocation,String,CookingBookCategory,Ingredient,ItemStack,Float,Integer,Recipe<?>> vanillaConstructor;
    private final com.mojang.datafixers.util.Function7<ResourceLocation,String,CookingBookCategory,Ingredient,ItemOutput,Float,Integer,Recipe<?>> mantleConstructor;
    *///?}

    //? if >=26.1 {
    /*/^* Adapts the constructor of Minecraft, that groups some of the arguments ^/
    private static <T extends net.minecraft.world.item.crafting.AbstractCookingRecipe> Function6<String,CookingBookCategory,Ingredient,ItemStack,Float,Integer,Recipe<?>> vanilla(net.minecraft.world.item.crafting.AbstractCookingRecipe.Factory<T> factory) {
      return (group, category, ingredient, result, experience, time) -> factory.create(
        new Recipe.CommonInfo(true), new net.minecraft.world.item.crafting.AbstractCookingRecipe.CookingBookInfo(category, group),
        ingredient, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(result), experience, time);
    }
    *///?}

    //? if <1.19.3 {
    /*// Adapts the constructor of Minecraft, which has no category
    private static <T extends net.minecraft.world.item.crafting.AbstractCookingRecipe> com.mojang.datafixers.util.Function7<ResourceLocation,String,CookingBookCategory,Ingredient,ItemStack,Float,Integer,Recipe<?>> vanilla(net.minecraft.world.item.crafting.SimpleCookingSerializer.CookieBaker<T> factory) {
      return (id, group, category, ingredient, result, experience, time) -> factory.create(id, group, ingredient, result, experience, time);
    }
    *///?}

    /** Gets the cook time for the given serializer */
    public int getTime(int cookingTime) {
      if (this == CAMPFIRE) {
        return cookingTime * 3;
      }
      if (this == SMELTING) {
        return cookingTime;
      }
      // smoking and blasting
      return cookingTime / 2;
    }

    /** Creates a recipe of this type */
    //? if >=1.20.2 {
    public Recipe<?> create(String group, CookingBookCategory category, Ingredient ingredient, ItemOutput result, float experience, int cookingTime, boolean forceItemOutput) {
      // use vanilla constructor if possible, the 1.21 vanilla recipes serialize themselves through their own codec
      if (!forceItemOutput && result.getTag() == null) {
        return vanillaConstructor.apply(group, category, ingredient, result.get(), experience, getTime(cookingTime));
      }
      // use mantle if required
      return mantleConstructor.apply(group, category, ingredient, result, experience, getTime(cookingTime));
    }
    //?} else {
    /*public Recipe<?> create(ResourceLocation id, String group, CookingBookCategory category, Ingredient ingredient, ItemOutput result, float experience, int cookingTime, boolean forceItemOutput) {
      if (!forceItemOutput && result.getTag() == null) {
        return vanillaConstructor.apply(id, group, category, ingredient, result.get(), experience, getTime(cookingTime));
      }
      return mantleConstructor.apply(id, group, category, ingredient, result, experience, getTime(cookingTime));
    }
    *///?}
  }
}
