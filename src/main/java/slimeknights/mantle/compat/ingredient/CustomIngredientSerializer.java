package slimeknights.mantle.compat.ingredient;

//? if <1.19 {
/*import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

// Reads and writes custom ingredients
public interface CustomIngredientSerializer<T extends CustomIngredient> {
  static void register(CustomIngredientSerializer<?> serializer) {
    if (VanillaIngredient.SERIALIZERS.putIfAbsent(serializer.getIdentifier(), serializer) != null) {
      throw new IllegalArgumentException("Ingredient type " + serializer.getIdentifier() + " already registered");
    }
  }

  @Nullable
  static CustomIngredientSerializer<?> get(ResourceLocation identifier) {
    return VanillaIngredient.SERIALIZERS.get(identifier);
  }

  ResourceLocation getIdentifier();

  T read(JsonObject json);

  void write(JsonObject json, T ingredient);

  T read(FriendlyByteBuf buffer);

  void write(FriendlyByteBuf buffer, T ingredient);
}
*///?}
