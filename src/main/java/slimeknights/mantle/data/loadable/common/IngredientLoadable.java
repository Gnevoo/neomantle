package slimeknights.mantle.data.loadable.common;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.field.DefaultingField;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.function.Function;

/** Loadable for ingredients, accepting custom ingredients through the vanilla ingredient codec */
public enum IngredientLoadable implements Loadable<Ingredient> {
  ALLOW_EMPTY,
  DISALLOW_EMPTY;

  @Override
  public Ingredient convert(JsonElement element, String key, TypedMap context) {
    //? if >=1.20.5 {
    return /*? if >=1.21.2 {*//*Ingredient.CODEC*//*?} else {*/(this == ALLOW_EMPTY ? Ingredient.CODEC : Ingredient.CODEC_NONEMPTY)/*?}*/
      .parse(JsonOps.INSTANCE, /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.IngredientHelper.fixJson(element)*//*?} else {*/element/*?}*/)
      .getOrThrow(JsonSyntaxException::new);
    //?} elif >=1.20.2 {
    /*return net.minecraft.Util.getOrThrow((this == ALLOW_EMPTY ? Ingredient.CODEC : Ingredient.CODEC_NONEMPTY)
      .parse(JsonOps.INSTANCE, element), JsonSyntaxException::new);
    *///?} elif <1.20 {
    /*if (this == ALLOW_EMPTY && element.isJsonArray() && element.getAsJsonArray().size() == 0) {
      return Ingredient.EMPTY;
    }
    return Ingredient.fromJson(element);
    *///?} else {
    /*return Ingredient.fromJson(element, this == ALLOW_EMPTY);
    *///?}
  }

  @Override
  public JsonElement serialize(Ingredient object) {
    if (/*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.IngredientHelper.isEmpty(object)*//*?} else {*/object.isEmpty()/*?}*/ && this == DISALLOW_EMPTY) {
      throw new IllegalArgumentException("Ingredient cannot be empty");
    }
    //? if >=1.20.5 {
    return Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, object).getOrThrow(JsonSyntaxException::new);
    //?} elif >=1.20.2 {
    /*return net.minecraft.Util.getOrThrow(Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, object), JsonSyntaxException::new);
    *///?} else {
    /*return object.toJson();
    *///?}
  }

  @Override
  public Ingredient decode(FriendlyByteBuf buffer, TypedMap context) {
    return Ingredient.CONTENTS_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
  }

  @Override
  public void encode(FriendlyByteBuf buffer, Ingredient object) {
    Ingredient.CONTENTS_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buffer, object);
  }

  /**
   * Custom ingredients have no vanilla values, which makes {@link Ingredient#equals(Object)} consider them equal to {@link Ingredient#EMPTY}.
   * Compare by identity instead so a custom ingredient is never skipped as if it was the default.
   */
  @Override
  public <P> LoadableField<Ingredient,P> defaultField(String key, Ingredient defaultValue, boolean serializeDefault, Function<P,Ingredient> getter) {
    return new DefaultingField<>(this, key, defaultValue, serializeDefault ? null : (a, b) -> a == b, getter);
  }
}
