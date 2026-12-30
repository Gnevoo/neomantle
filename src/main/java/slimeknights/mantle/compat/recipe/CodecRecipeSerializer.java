package slimeknights.mantle.compat.recipe;

//? if <1.20.2 {
/*import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

// Marker for <1.20.2 RecipeSerializers that expose a Codec for datagen serialization.
public interface CodecRecipeSerializer<T extends Recipe<?>> extends RecipeSerializer<T> {
  Codec<T> codec();
}
*///?}
