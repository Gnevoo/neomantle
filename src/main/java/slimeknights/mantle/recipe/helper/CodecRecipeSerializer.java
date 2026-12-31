package slimeknights.mantle.recipe.helper;

//? if >=26.1 {
/*import com.google.common.collect.MapMaker;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.Map;

/^* Recipe serializer with its own logic. Minecraft made its serializers a record in 26.1, so ours create one instead of extending it. ^/
public interface CodecRecipeSerializer<T extends Recipe<?>> {
  /^* Codec to read the recipe from data packs ^/
  MapCodec<T> codec();

  /^* Codec to send the recipe to clients ^/
  StreamCodec<RegistryFriendlyByteBuf,T> streamCodec();

  /^* Gets the serializer to register, always the same for each instance ^/
  @SuppressWarnings("unchecked")
  default RecipeSerializer<T> toSerializer() {
    return (RecipeSerializer<T>) Cache.SERIALIZERS.computeIfAbsent(this, s -> new RecipeSerializer<>((MapCodec<T>) s.codec(), (StreamCodec<RegistryFriendlyByteBuf,T>) s.streamCodec()));
  }

  /^* Serializers created so far ^/
  class Cache {
    private static final Map<CodecRecipeSerializer<?>,RecipeSerializer<?>> SERIALIZERS = new MapMaker().weakKeys().makeMap();

    private Cache() {}
  }
}
*///?}
