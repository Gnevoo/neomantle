package slimeknights.mantle.compat.recipe;

//? if <1.20.3 {
/*import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

// 1.20.3+ ShapedRecipePattern compatibility wrapper for <1.20.3.
public final class ShapedRecipePattern {
  private static final int MAX_SIZE = 3;

  public static final MapCodec<ShapedRecipePattern> MAP_CODEC = Data.MAP_CODEC.flatXmap(
    ShapedRecipePattern::unpack,
    pattern -> pattern.data.map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Cannot encode unpacked recipe"))
  );

*///?}
//? if >=1.20.2 <1.20.3 {
/*  public static final Codec<ItemStack> ITEM_WITH_COUNT_CODEC = net.minecraft.world.item.crafting.CraftingRecipeCodecs.ITEMSTACK_OBJECT_CODEC;
*///?} elif <1.20.2 {
/*  public static final Codec<ItemStack> ITEM_WITH_COUNT_CODEC = RecipeResults.withNbt(RecordCodecBuilder.create(instance -> instance.group(
    BuiltInRegistries.ITEM.byNameCodec().comapFlatMap(
      item -> item == Items.AIR ? DataResult.error(() -> "Crafting result must not be minecraft:air") : DataResult.success(item),
      Function.identity()
    ).fieldOf("item").forGetter(ItemStack::getItem),
    ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
  ).apply(instance, ItemStack::new)));
*///?}
//? if <1.20.3 {
/*
  private final int width;
  private final int height;
  private final NonNullList<Ingredient> ingredients;
  private final Optional<Data> data;

  public ShapedRecipePattern(int width, int height, NonNullList<Ingredient> ingredients, Optional<Data> data) {
    this.width = width;
    this.height = height;
    this.ingredients = ingredients;
    this.data = data;
  }

  public static ShapedRecipePattern of(Map<Character, Ingredient> key, String... pattern) {
    return of(key, List.of(pattern));
  }

  public static ShapedRecipePattern of(Map<Character, Ingredient> key, List<String> pattern) {
    return unpack(new Data(key, pattern)).getOrThrow(false, IllegalArgumentException::new);
  }

  public static ShapedRecipePattern fromShaped(ShapedRecipe recipe) {
    return new ShapedRecipePattern(recipe.getWidth(), recipe.getHeight(), recipe.getIngredients(), Optional.empty());
  }

  public static DataResult<ShapedRecipePattern> unpack(Data data) {
    String[] rows = shrink(data.pattern);
    if (rows.length == 0) {
      return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
    }
    int width = rows[0].length();
    int height = rows.length;
    NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
    Set<Character> unused = Sets.newHashSet(data.key.keySet());

    for (int y = 0; y < rows.length; y++) {
      String row = rows[y];
      for (int x = 0; x < row.length(); x++) {
        char c = row.charAt(x);
        Ingredient ingredient = c == ' ' ? Ingredient.EMPTY : data.key.get(c);
        if (ingredient == null) {
          return DataResult.error(() -> "Pattern references symbol '" + c + "' but it's not defined in the key");
        }
        unused.remove(c);
        ingredients.set(x + width * y, ingredient);
      }
    }

    if (!unused.isEmpty()) {
      return DataResult.error(() -> "Key defines symbols that aren't used in pattern: " + unused);
    }
    return DataResult.success(new ShapedRecipePattern(width, height, ingredients, Optional.of(data)));
  }

  private static String[] shrink(List<String> list) {
    int left = Integer.MAX_VALUE;
    int right = 0;
    int top = 0;
    int bottom = 0;

    for (int i = 0; i < list.size(); i++) {
      String row = list.get(i);
      left = Math.min(left, firstNonSpace(row));
      int last = lastNonSpace(row);
      right = Math.max(right, last);
      if (last < 0) {
        if (top == i) {
          top++;
        }
        bottom++;
      } else {
        bottom = 0;
      }
    }

    if (list.size() == bottom) {
      return new String[0];
    }
    String[] result = new String[list.size() - bottom - top];
    for (int i = 0; i < result.length; i++) {
      result[i] = list.get(i + top).substring(left, right + 1);
    }
    return result;
  }

  private static int firstNonSpace(String s) {
    int i = 0;
    while (i < s.length() && s.charAt(i) == ' ') {
      i++;
    }
    return i;
  }

  private static int lastNonSpace(String s) {
    int i = s.length() - 1;
    while (i >= 0 && s.charAt(i) == ' ') {
      i--;
    }
    return i;
  }

  public boolean matches(CraftingContainer container) {
    for (int x = 0; x <= container.getWidth() - this.width; x++) {
      for (int y = 0; y <= container.getHeight() - this.height; y++) {
        if (this.matches(container, x, y, true) || this.matches(container, x, y, false)) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean matches(CraftingContainer container, int startX, int startY, boolean mirrored) {
    for (int x = 0; x < container.getWidth(); x++) {
      for (int y = 0; y < container.getHeight(); y++) {
        int relX = x - startX;
        int relY = y - startY;
        Ingredient ingredient = Ingredient.EMPTY;
        if (relX >= 0 && relY >= 0 && relX < this.width && relY < this.height) {
          if (mirrored) {
            ingredient = this.ingredients.get(this.width - relX - 1 + relY * this.width);
          } else {
            ingredient = this.ingredients.get(relX + relY * this.width);
          }
        }
        if (!ingredient.test(container.getItem(x + y * container.getWidth()))) {
          return false;
        }
      }
    }
    return true;
  }

  public int width() {
    return this.width;
  }

  public int height() {
    return this.height;
  }

  public NonNullList<Ingredient> ingredients() {
    return this.ingredients;
  }

  public void toNetwork(FriendlyByteBuf buffer) {
    buffer.writeVarInt(this.width);
    buffer.writeVarInt(this.height);
    for (Ingredient ingredient : this.ingredients) {
      ingredient.toNetwork(buffer);
    }
  }

  public static ShapedRecipePattern fromNetwork(FriendlyByteBuf buffer) {
    int width = buffer.readVarInt();
    int height = buffer.readVarInt();
    NonNullList<Ingredient> list = NonNullList.withSize(width * height, Ingredient.EMPTY);
    for (int i = 0; i < list.size(); i++) {
      list.set(i, Ingredient.fromNetwork(buffer));
    }
    return new ShapedRecipePattern(width, height, list, Optional.empty());
  }

  public record Data(Map<Character, Ingredient> key, List<String> pattern) {
    private static final Codec<List<String>> PATTERN_CODEC = Codec.STRING.listOf().comapFlatMap(list -> {
      if (list.size() > MAX_SIZE) {
        return DataResult.error(() -> "Invalid pattern: too many rows, " + MAX_SIZE + " is maximum");
      }
      if (list.isEmpty()) {
        return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
      }
      int width = list.get(0).length();
      for (String row : list) {
        if (row.length() > MAX_SIZE) {
          return DataResult.error(() -> "Invalid pattern: too many columns, " + MAX_SIZE + " is maximum");
        }
        if (width != row.length()) {
          return DataResult.error(() -> "Invalid pattern: each row must be the same width");
        }
      }
      return DataResult.success(list);
    }, Function.identity());

    private static final Codec<Character> SYMBOL_CODEC = Codec.STRING.comapFlatMap(s -> {
      if (s.length() != 1) {
        return DataResult.error(() -> "Invalid key entry: '" + s + "' is an invalid symbol (must be 1 character only).");
      }
      return " ".equals(s) ? DataResult.error(() -> "Invalid key entry: ' ' is a reserved symbol.") : DataResult.success(s.charAt(0));
    }, String::valueOf);

    public static final MapCodec<Data> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
*///?}
//? if >=1.20.2 <1.20.3 {
/*      Codec.unboundedMap(SYMBOL_CODEC, Ingredient.CODEC_NONEMPTY).fieldOf("key").forGetter(Data::key),
*///?} elif <1.20.2 {
/*      Codec.unboundedMap(SYMBOL_CODEC, slimeknights.mantle.data.MantleCodecs.INGREDIENT_NONEMPTY).fieldOf("key").forGetter(Data::key),
*///?}
//? if <1.20.3 {
/*      PATTERN_CODEC.fieldOf("pattern").forGetter(Data::pattern)
    ).apply(instance, Data::new));
  }
}
*///?}
