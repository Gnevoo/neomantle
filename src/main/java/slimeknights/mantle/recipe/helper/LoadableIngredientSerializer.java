package slimeknights.mantle.recipe.helper;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

/**
 * Helper building the {@link CustomIngredientSerializer} pieces (codec + stream codec) for a custom ingredient from a {@link RecordLoadable}.
 * @param <T>  Custom ingredient type
 */
public final class LoadableIngredientSerializer<T extends CustomIngredient> implements CustomIngredientSerializer<T> {
  private final ResourceLocation id;
  private final MapCodec<T> codec;
  private final StreamCodec<RegistryFriendlyByteBuf,T> packetCodec;

  public LoadableIngredientSerializer(ResourceLocation id, RecordLoadable<T> loadable) {
    this.id = id;
    // custom ingredients do not need recipe context (no ID/SERIALIZER fields), so pass null for the context builder
    this.codec = new LoadableRecipeSerializer.LoadableMapCodec<>(loadable, null);
    this.packetCodec = StreamCodec.of(loadable::encode, loadable::decode);
  }

  @Override
  public ResourceLocation getIdentifier() {
    return id;
  }

  //? if >=1.20.5 {
  @Override
  public MapCodec<T> getCodec(/*? if <1.21.2 {*/boolean allowEmpty/*?}*/) {
    return codec;
  }

  @Override
  public StreamCodec<RegistryFriendlyByteBuf,T> getPacketCodec() {
    return packetCodec;
  }
  //?} elif >=1.20.2 {
  /*@Override
  public com.mojang.serialization.Codec<T> getCodec(boolean allowEmpty) {
    return codec.codec();
  }

  @Override
  public T read(net.minecraft.network.FriendlyByteBuf buf) {
    return packetCodec.decode(RegistryFriendlyByteBuf.wrap(buf));
  }

  @Override
  public void write(net.minecraft.network.FriendlyByteBuf buf, T ingredient) {
    packetCodec.encode(RegistryFriendlyByteBuf.wrap(buf), ingredient);
  }
  *///?} else {
  /*@Override
  public T read(com.google.gson.JsonObject json) {
    return codec.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json)
      .getOrThrow(false, msg -> { throw new com.google.gson.JsonSyntaxException(msg); });
  }

  @Override
  public void write(com.google.gson.JsonObject json, T ingredient) {
    com.google.gson.JsonElement encoded = codec.codec().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, ingredient)
      .getOrThrow(false, IllegalStateException::new);
    if (encoded.isJsonObject()) {
      for (var entry : encoded.getAsJsonObject().entrySet()) {
        json.add(entry.getKey(), entry.getValue());
      }
    }
  }

  @Override
  public T read(net.minecraft.network.FriendlyByteBuf buf) {
    return packetCodec.decode(RegistryFriendlyByteBuf.wrap(buf));
  }

  @Override
  public void write(net.minecraft.network.FriendlyByteBuf buf, T ingredient) {
    packetCodec.encode(RegistryFriendlyByteBuf.wrap(buf), ingredient);
  }
  *///?}
}
