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
