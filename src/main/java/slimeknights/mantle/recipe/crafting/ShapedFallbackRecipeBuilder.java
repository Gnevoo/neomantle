package slimeknights.mantle.recipe.crafting;

import lombok.RequiredArgsConstructor;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Builder for a shaped recipe with fallbacks */
@SuppressWarnings("unused")
@RequiredArgsConstructor(staticName = "fallback")
public class ShapedFallbackRecipeBuilder {
  private final ShapedRecipeBuilder base;
  private final List<ResourceLocation> alternatives = new ArrayList<>();

  /**
   * Adds a single alternative to this recipe. Any matching alternative causes this recipe to fail
   * @param location  Alternative
   * @return  Builder instance
   */
  public ShapedFallbackRecipeBuilder addAlternative(ResourceLocation location) {
    this.alternatives.add(location);
    return this;
  }

  /**
   * Adds a list of alternatives to this recipe. Any matching alternative causes this recipe to fail
   * @param locations  Alternative list
   * @return  Builder instance
   */
  public ShapedFallbackRecipeBuilder addAlternatives(Collection<ResourceLocation> locations) {
    this.alternatives.addAll(locations);
    return this;
  }

  /**
   * Builds the recipe using the output as the name
   * @param output  Recipe output
   */
  public void build(RecipeOutput output) {
    base.save(new Output(output, alternatives));
  }

  /**
   * Builds the recipe using the given ID
   * @param output  Recipe output
   * @param id      Recipe ID
   */
  public void build(RecipeOutput output, ResourceLocation id) {
    base.save(new Output(output, alternatives), /*? if >=1.21.2 {*//*slimeknights.mantle.util.RegistryCompat.recipe(id)*//*?} else {*/id/*?}*/);
  }

  /** Recipe output wrapper that re-emits the built shaped recipe wrapped in a {@link ShapedFallbackRecipe} */
  private record Output(RecipeOutput parent, List<ResourceLocation> alternatives) implements RecipeOutput {
    //? if >=1.20.3 {
    @Override
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
      ShapedRecipe shaped = (ShapedRecipe) recipe;
      ShapedFallbackRecipe fallback = new ShapedFallbackRecipe(shaped.getGroup(), shaped.category(), shaped.pattern, shaped.result/*? if >=26.1 {*//*.create()*//*?}*/, shaped.showNotification(), alternatives);
      parent.accept(id, fallback, advancement);
    }
    //?} elif >=1.20.2 {
    /*@Override
    public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
      parent.accept(new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          com.google.gson.JsonArray array = new com.google.gson.JsonArray();
          for (ResourceLocation alt : alternatives) {
            array.add(alt.toString());
          }
          json.add("alternatives", array);
        }

        @Override
        public ResourceLocation id() {
          return finished.id();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> type() {
          return slimeknights.mantle.recipe.MantleRecipes.CRAFTING_SHAPED_FALLBACK.get();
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
      parent.accept(new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          com.google.gson.JsonArray array = new com.google.gson.JsonArray();
          for (ResourceLocation alt : alternatives) {
            array.add(alt.toString());
          }
          json.add("alternatives", array);
        }

        @Override
        public ResourceLocation getId() {
          return finished.getId();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
          return slimeknights.mantle.recipe.MantleRecipes.CRAFTING_SHAPED_FALLBACK.get();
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
      return parent.advancement();
    }

    //? if >=26.3 {
    /*@Override
    public <S> net.minecraft.core.HolderGetter<S> lookup(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
      return parent.lookup(key);
    }

    @Override
    public <S> java.util.stream.Stream<net.minecraft.core.Holder.Reference<S>> listContextElements(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
      return parent.listContextElements(key);
    }
    *///?} elif >=1.21.2 {
    /*@Override
    public void includeRootAdvancement() {
      parent.includeRootAdvancement();
    }
    *///?} else if >=1.21 {
    @Override
    public ResourceLocation getRecipeIdentifier(ResourceLocation recipeId) {
      return parent.getRecipeIdentifier(recipeId);
    }
    //?}
  }
}
