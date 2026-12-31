package slimeknights.mantle.compat.recipe;

//? if <1.20.2 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;
import java.util.Optional;

// 1.20.2+ RecipeHolder compatibility record for <1.20.2.
public record RecipeHolder<T extends Recipe<?>>(ResourceLocation id, T value) {
  public static <T extends Recipe<?>> RecipeHolder<T> of(T recipe) {
    return new RecipeHolder<>(recipe.getId(), recipe);
  }

  @SuppressWarnings("unchecked")
  public static Optional<RecipeHolder<?>> byKey(RecipeManager manager, ResourceLocation id) {
    return manager.byKey(id).map(r -> new RecipeHolder<>(r.getId(), r));
  }

  public static <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getAllRecipesFor(RecipeManager manager, RecipeType<T> type) {
    return manager.getAllRecipesFor(type).stream().map(RecipeHolder::of).toList();
  }
}
*///?}
