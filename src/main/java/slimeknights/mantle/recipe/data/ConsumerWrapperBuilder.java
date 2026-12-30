package slimeknights.mantle.recipe.data;

import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds a {@link RecipeOutput} wrapper, which adds conditions to all recipes passed through it.
 */
@SuppressWarnings("unused")  // API
public class ConsumerWrapperBuilder {
  private final List<ResourceCondition> conditions = new ArrayList<>();

  private ConsumerWrapperBuilder() {}

  /**
   * Creates a wrapper builder
   * @return Wrapper builder
   */
  public static ConsumerWrapperBuilder wrap() {
    return new ConsumerWrapperBuilder();
  }

  /**
   * Adds a conditional to the consumer
   * @param condition Condition to add
   * @return This builder
   */
  @CanIgnoreReturnValue
  public ConsumerWrapperBuilder addCondition(ResourceCondition condition) {
    conditions.add(condition);
    return this;
  }

  /**
   * Builds the recipe output for the wrapper builder
   * @param base  Base recipe output
   * @return Built wrapper recipe output that attaches the accumulated conditions
   */
  public RecipeOutput build(RecipeOutput base) {
    if (conditions.isEmpty()) {
      return base;
    }
    return withConditions(base, conditions.toArray(ResourceCondition[]::new));
  }

  /**
   * Returns a new {@link RecipeOutput} that attaches the specified conditions to every recipe it receives.
   * Fabric's recipe provider consumes those conditions and writes them to both the recipe and its advancement JSON.
   */
  public static RecipeOutput withConditions(RecipeOutput output, ResourceCondition... conditions) {
    Preconditions.checkArgument(conditions.length > 0, "Must add at least one condition.");
    ResourceCondition[] copy = conditions.clone();
    return new RecipeOutput() {
      //? if >=1.20.3 {
      @Override
      public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
        FabricDataGenHelper.addConditions(recipe, copy);
        output.accept(id, recipe, advancement);
      }
      //?} else {
      /*@Override
      public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
        FabricDataGenHelper.addConditions(finished, copy);
        output.accept(finished);
      }
      *///?}

      @Override
      public Advancement.Builder advancement() {
        return output.advancement();
      }

      //? if >=26.3 {
      /*@Override
      public <S> net.minecraft.core.HolderGetter<S> lookup(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
        return output.lookup(key);
      }
  
      @Override
      public <S> java.util.stream.Stream<net.minecraft.core.Holder.Reference<S>> listContextElements(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
        return output.listContextElements(key);
      }
      *///?} elif >=1.21.2 {
      /*@Override
      public void includeRootAdvancement() {
        output.includeRootAdvancement();
      }
      *///?} else if >=1.21 {
      @Override
      public ResourceLocation getRecipeIdentifier(ResourceLocation recipeId) {
        return output.getRecipeIdentifier(recipeId);
      }
      //?}
    };
  }
}
