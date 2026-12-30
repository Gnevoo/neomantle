package slimeknights.mantle.recipe.crafting;

import lombok.RequiredArgsConstructor;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;

import javax.annotation.Nullable;

@SuppressWarnings("unused")
@RequiredArgsConstructor(staticName = "fromShaped")
public class ShapedRetexturedRecipeBuilder {
  private final ShapedRecipeBuilder parent;
  private Ingredient texture = null;
  private boolean matchAll = false;

  /**
   * Sets the texture source to the given ingredient
   * @param texture Ingredient to use for texture
   * @return Builder instance
   */
  public ShapedRetexturedRecipeBuilder setSource(Ingredient texture) {
    this.texture = texture;
    return this;
  }

  /**
   * Sets the texture source to the given tag
   * @param tag Tag to use for texture
   * @return Builder instance
   */
  public ShapedRetexturedRecipeBuilder setSource(TagKey<Item> tag) {
    return setSource(Ingredient.of(tag));
  }

  /**
   * Sets the match first property on the recipe.
   * If set, the recipe uses the first ingredient match for the texture. If unset, all items that match the ingredient must be the same or no texture is applied
   * @return Builder instance
   */
  public ShapedRetexturedRecipeBuilder setMatchAll() {
    this.matchAll = true;
    return this;
  }

  /**
   * Builds the recipe with the default name using the given output
   * @param output Recipe output
   */
  public void build(RecipeOutput output) {
    this.validate();
    parent.save(new Output(output));
  }

  /**
   * Builds the recipe using the given output
   * @param output   Recipe output
   * @param location Recipe location
   */
  public void build(RecipeOutput output, ResourceLocation location) {
    this.validate();
    parent.save(new Output(output), /*? if >=1.21.2 {*//*slimeknights.mantle.util.RegistryCompat.recipe(location)*//*?} else {*/location/*?}*/);
  }

  /**
   * Ensures this recipe can be built
   * @throws IllegalStateException If the recipe cannot be built
   */
  private void validate() {
    if (texture == null) {
      throw new IllegalStateException("No texture defined for texture recipe");
    }
  }

  /** Recipe output wrapper that re-emits the built shaped recipe wrapped in a {@link ShapedRetexturedRecipe} */
  private class Output implements RecipeOutput {
    private final RecipeOutput wrapped;

    private Output(RecipeOutput wrapped) {
      this.wrapped = wrapped;
    }

    //? if >=1.20.3 {
    @Override
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
      ShapedRecipe shaped = (ShapedRecipe) recipe;
      ShapedRetexturedRecipe retextured = new ShapedRetexturedRecipe(shaped.getGroup(), shaped.category(), shaped.pattern, shaped.result/*? if >=26.1 {*//*.create()*//*?}*/, shaped.showNotification(), texture, matchAll);
      wrapped.accept(id, retextured, advancement);
    }
    //?} elif >=1.20.2 {
    /*@Override
    public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
      wrapped.accept(new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          json.add("texture", texture.toJson(true));
          if (matchAll) {
            json.addProperty("match_all", true);
          }
        }

        @Override
        public ResourceLocation id() {
          return finished.id();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> type() {
          return slimeknights.mantle.recipe.MantleRecipes.CRAFTING_SHAPED_RETEXTURED.get();
        }

        @Nullable
        @Override
        public AdvancementHolder advancement() {
          return finished.advancement();
        }
      });
    }
    *///?} else {
    /*@Override
    public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
      wrapped.accept(new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          json.add("texture", texture.toJson());
          if (matchAll) {
            json.addProperty("match_all", true);
          }
        }

        @Override
        public ResourceLocation getId() {
          return finished.getId();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
          return slimeknights.mantle.recipe.MantleRecipes.CRAFTING_SHAPED_RETEXTURED.get();
        }

        @Nullable
        @Override
        public com.google.gson.JsonObject serializeAdvancement() {
          return finished.serializeAdvancement();
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() {
          return finished.getAdvancementId();
        }
      });
    }
    *///?}

    @Override
    public Advancement.Builder advancement() {
      return wrapped.advancement();
    }

    //? if >=26.3 {
    /*@Override
    public <S> net.minecraft.core.HolderGetter<S> lookup(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
      return wrapped.lookup(key);
    }

    @Override
    public <S> java.util.stream.Stream<net.minecraft.core.Holder.Reference<S>> listContextElements(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
      return wrapped.listContextElements(key);
    }
    *///?} elif >=1.21.2 {
    /*@Override
    public void includeRootAdvancement() {
      wrapped.includeRootAdvancement();
    }
    *///?} else if >=1.21 {
    @Override
    public ResourceLocation getRecipeIdentifier(ResourceLocation recipeId) {
      return wrapped.getRecipeIdentifier(recipeId);
    }
    //?}
  }
}
