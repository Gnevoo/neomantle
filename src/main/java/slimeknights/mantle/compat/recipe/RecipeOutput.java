package slimeknights.mantle.compat.recipe;

//? if <1.20.3 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.advancements.Advancement;
*///?}
//? if >=1.20.2 <1.20.3 {
/*import net.minecraft.advancements.AdvancementHolder;
*///?}
//? if <1.20.3 {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

// 1.20.3+ RecipeOutput compatibility interface bridging to FinishedRecipe.
*///?}
//? if >=1.20.2 <1.20.3 {
/*public interface RecipeOutput extends net.minecraft.data.recipes.RecipeOutput {
  default void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
    accept(toFinished(id, recipe, advancement));
  }

  static RecipeOutput of(net.minecraft.data.recipes.RecipeOutput delegate) {
    if (delegate instanceof RecipeOutput compat) {
      return compat;
    }
    return new RecipeOutput() {
      @Override
      public void accept(FinishedRecipe finishedRecipe) {
        delegate.accept(finishedRecipe);
      }

      @Override
      public Advancement.Builder advancement() {
        return delegate.advancement();
      }
    };
  }

  @SuppressWarnings("unchecked")
  static FinishedRecipe toFinished(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
    RecipeSerializer<Recipe<?>> serializer = (RecipeSerializer<Recipe<?>>) recipe.getSerializer();
    FinishedRecipe finished = new FinishedRecipe() {
      @Override
      public void serializeRecipeData(JsonObject json) {
        JsonElement encoded = serializer.codec().encodeStart(JsonOps.INSTANCE, recipe)
          .getOrThrow(false, msg -> { throw new IllegalStateException("Failed to serialize recipe " + id + ": " + msg); });
        if (encoded.isJsonObject()) {
          for (Map.Entry<String, JsonElement> entry : encoded.getAsJsonObject().entrySet()) {
            if (!"type".equals(entry.getKey())) {
              json.add(entry.getKey(), entry.getValue());
            }
          }
        }
      }

      @Override
      public ResourceLocation id() {
        return id;
      }

      @Override
      public RecipeSerializer<?> type() {
        return serializer;
      }

      @Nullable
      @Override
      public AdvancementHolder advancement() {
        return advancement;
      }
    };
    ConditionJsonProvider[] conditions = FabricDataGenHelper.consumeConditions(recipe);
    if (conditions != null) {
      FabricDataGenHelper.addConditions(finished, conditions);
    }
    return finished;
  }
}
*///?} elif <1.20.2 {
/*public interface RecipeOutput extends Consumer<FinishedRecipe> {
  default Advancement.Builder advancement() {
    return Advancement.Builder./^? if <1.20 {^//^advancement^//^?} else {^/recipeAdvancement/^?}^/();
  }

  default void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
    accept(toFinished(id, recipe, advancement));
  }

  static RecipeOutput of(Consumer<FinishedRecipe> delegate) {
    if (delegate instanceof RecipeOutput compat) {
      return compat;
    }
    return delegate::accept;
  }

  @SuppressWarnings("unchecked")
  static FinishedRecipe toFinished(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
    RecipeSerializer<?> serializer = recipe.getSerializer();
    FinishedRecipe finished = new FinishedRecipe() {
      @Override
      public void serializeRecipeData(JsonObject json) {
        if (serializer instanceof CodecRecipeSerializer<?> codecSerializer) {
          Codec<Recipe<?>> codec = (Codec<Recipe<?>>) codecSerializer.codec();
          JsonElement encoded = codec.encodeStart(JsonOps.INSTANCE, recipe)
            .getOrThrow(false, msg -> { throw new IllegalStateException("Failed to serialize recipe " + id + ": " + msg); });
          if (encoded.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : encoded.getAsJsonObject().entrySet()) {
              if (!"type".equals(entry.getKey())) {
                json.add(entry.getKey(), entry.getValue());
              }
            }
          }
        } else if (recipe instanceof AbstractCookingRecipe cooking) {
          if (!cooking.getGroup().isEmpty()) {
            json.addProperty("group", cooking.getGroup());
          }
          //? if >=1.19.3
          /^json.addProperty("category", cooking.category().getSerializedName());^/
          json.add("ingredient", cooking.getIngredients().get(0).toJson());
          json.addProperty("result", BuiltInRegistries.ITEM.getKey(cooking.getResultItem(/^? if >=1.19.4 {^/null/^?}^/).getItem()).toString());
          json.addProperty("experience", cooking.getExperience());
          json.addProperty("cookingtime", cooking.getCookingTime());
        } else {
          throw new UnsupportedOperationException("Cannot serialize recipe " + id + " with serializer " + serializer);
        }
      }

      @Override
      public ResourceLocation getId() {
        return id;
      }

      @Override
      public RecipeSerializer<?> getType() {
        return serializer;
      }

      @Nullable
      @Override
      public JsonObject serializeAdvancement() {
        return advancement == null ? null : advancement.serializeToJson();
      }

      @Nullable
      @Override
      public ResourceLocation getAdvancementId() {
        return advancement == null ? null : advancement.id();
      }
    };
    ConditionJsonProvider[] conditions = FabricDataGenHelper.consumeConditions(recipe);
    if (conditions != null) {
      FabricDataGenHelper.addConditions(finished, conditions);
    }
    return finished;
  }
}
*///?}
