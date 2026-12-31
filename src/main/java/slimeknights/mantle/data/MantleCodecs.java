package slimeknights.mantle.data;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;

import java.util.List;

/** This class contains codecs for various vanilla things that we need to use in codecs. */
public class MantleCodecs {
  /** Codec for loot pool entries */
  public static final Codec<LootPoolEntryContainer> LOOT_ENTRY = LootPoolEntries.CODEC;
  /** Codec for loot functions */
  public static final Codec<LootItemFunction[]> LOOT_FUNCTIONS = LootItemFunctions.ROOT_CODEC.listOf()
    .xmap(list -> list.toArray(new LootItemFunction[0]), List::of);
  /** Merges several loot functions into one */
  public static java.util.function.BiFunction<net.minecraft.world.item.ItemStack, net.minecraft.world.level.storage.loot.LootContext, net.minecraft.world.item.ItemStack> compose(LootItemFunction[] functions) {
    //? if >=26.3 {
    /*return (stack, context) -> {
      for (LootItemFunction function : functions) {
        stack = function.apply(stack, context);
      }
      return stack;
    };
    *///?}
    //? if >=1.20.2 <26.3
    return LootItemFunctions.compose(List.of(functions));
    //? if <1.20.2
    /*return LootItemFunctions.compose(functions);*/
  }

  /** Codec for ingredients, including custom ingredient types */
  //? if >=1.20.2 {
  public static final Codec<Ingredient> INGREDIENT = /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.IngredientHelper.CODEC*//*?} else {*/Ingredient.CODEC/*?}*/;
  //?} else {
  /*public static final Codec<Ingredient> INGREDIENT = ingredientCodec(true);
  public static final Codec<Ingredient> INGREDIENT_NONEMPTY = ingredientCodec(false);

  private static Codec<Ingredient> ingredientCodec(boolean allowEmpty) {
    return net.minecraft.util.ExtraCodecs.JSON.comapFlatMap(json -> {
      try {
        /^? if <1.20 {^//^if (allowEmpty && json.isJsonArray() && json.getAsJsonArray().size() == 0) {
          return com.mojang.serialization.DataResult.success(Ingredient.EMPTY);
        }
        return com.mojang.serialization.DataResult.success(Ingredient.fromJson(json));^/
        /^?} else {^/return com.mojang.serialization.DataResult.success(Ingredient.fromJson(json, allowEmpty));
        /^?}^/
      } catch (RuntimeException e) {
        return com.mojang.serialization.DataResult.error(e::getMessage);
      }
    }, Ingredient::toJson);
  }
  *///?}
}
