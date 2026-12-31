package slimeknights.mantle.recipe.helper;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

/** Simple implementation of a recipe serializer with no properties. */
public record SimpleRecipeSerializer<T extends Recipe<?>>(Supplier<T> constructor) implements /*? if >=26.1 {*//*CodecRecipeSerializer<T>*//*?} elif >=1.20.2 {*/RecipeSerializer<T>/*?} else {*//*slimeknights.mantle.compat.recipe.CodecRecipeSerializer<T>*//*?}*/ {
  //? if <1.20.2 {
  /*private static final ThreadLocal<net.minecraft.resources.ResourceLocation> LOADING = new ThreadLocal<>();

  private T create(net.minecraft.resources.ResourceLocation id) {
    LOADING.set(id);
    try {
      return constructor.get();
    } finally {
      LOADING.remove();
    }
  }
  *///?}

  /** Gets the ID for the recipe that the constructor is creating. Before 1.20.2 recipes had to know the name of their file, later the default is enough */
  public static net.minecraft.resources.ResourceLocation id(net.minecraft.resources.ResourceLocation defaultId) {
    //? if <1.20.2 {
    /*net.minecraft.resources.ResourceLocation id = LOADING.get();
    return id == null ? defaultId : id;
    *///?} else {
    return defaultId;
    //?}
  }

  //? if >=1.20.5 {
  @Override
  public MapCodec<T> codec() {
    return MapCodec.unit(constructor);
  }

  @Override
  public StreamCodec<RegistryFriendlyByteBuf,T> streamCodec() {
    // no data to sync; build a fresh instance on decode. Must NOT use StreamCodec.unit(constructor.get()),
    // as that captures a single instance and asserts identity equality on encode, which fails because the
    // map codec (MapCodec.unit(constructor)) decodes a distinct instance per datapack load.
    return StreamCodec.of((buf, value) -> {}, buf -> RecipeHelper.decodeFromNetwork(constructor));
  }
  //?} elif >=1.20.2 {
  /*@Override
  public com.mojang.serialization.Codec<T> codec() {
    return MapCodec.unit(constructor).codec();
  }

  @Override
  public T fromNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
    return RecipeHelper.decodeFromNetwork(constructor);
  }

  @Override
  public void toNetwork(net.minecraft.network.FriendlyByteBuf buffer, T recipe) {}
  *///?} else {
  /*@Override
  public com.mojang.serialization.Codec<T> codec() {
    return MapCodec.unit(constructor).codec();
  }

  @Override
  public T fromJson(net.minecraft.resources.ResourceLocation id, com.google.gson.JsonObject json) {
    return create(id);
  }

  @Override
  public T fromNetwork(net.minecraft.resources.ResourceLocation id, net.minecraft.network.FriendlyByteBuf buffer) {
    return RecipeHelper.decodeFromNetwork(() -> create(id));
  }

  @Override
  public void toNetwork(net.minecraft.network.FriendlyByteBuf buffer, T recipe) {}
  *///?}
}
