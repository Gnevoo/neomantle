package slimeknights.mantle.compat.recipe;

//? if <1.20.5 {
/*import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;

// Before 1.20.5 the results of crafting recipes only had an item and a count. This lets them have an "nbt" field, written as text
public final class RecipeResults {
  public static final String NBT_KEY = "nbt";

  private RecipeResults() {}

  // Sets the tag of a result from its text
  public static ItemStack setNbt(ItemStack stack, String nbt) {
    try {
      stack.setTag(TagParser.parseTag(nbt));
      return stack;
    } catch (CommandSyntaxException e) {
      throw new com.google.gson.JsonParseException("Invalid NBT of the recipe result: " + e.getMessage(), e);
    }
  }

  // Adds the field to a codec that writes an object
  public static Codec<ItemStack> withNbt(Codec<ItemStack> original) {
    return Codec.of(new Encoder<>() {
      @Override
      public <T> DataResult<T> encode(ItemStack stack, DynamicOps<T> ops, T prefix) {
        DataResult<T> result = original.encode(stack, ops, prefix);
        return stack.getTag() == null ? result : result.flatMap(map -> ops.mergeToMap(map, ops.createString(NBT_KEY), ops.createString(stack.getTag().toString())));
      }
    }, new Decoder<>() {
      @Override
      public <T> DataResult<Pair<ItemStack,T>> decode(DynamicOps<T> ops, T input) {
        return original.decode(ops, input).flatMap(pair -> {
          String nbt = ops.get(input, NBT_KEY).flatMap(ops::getStringValue).result().orElse(null);
          if (nbt == null) {
            return DataResult.success(pair);
          }
          try {
            return DataResult.success(Pair.of(setNbt(pair.getFirst(), nbt), pair.getSecond()));
          } catch (com.google.gson.JsonParseException e) {
            return DataResult.error(e::getMessage);
          }
        });
      }
    });
  }
}
*///?}
