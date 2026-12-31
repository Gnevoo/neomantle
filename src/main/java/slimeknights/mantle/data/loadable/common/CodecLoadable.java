package slimeknights.mantle.data.loadable.common;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import slimeknights.mantle.data.loadable.ErrorFactory;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.util.typed.TypedMap;

/** Implementation of a loadable using a codec. Note this will be inefficient when reading from and writing to the network */
public record CodecLoadable<T>(DynamicOps<Tag> ops, Codec<T> codec) implements Loadable<T> {
  public CodecLoadable(Codec<T> codec) {
    this(NbtOps.INSTANCE, codec);
  }

  @Override
  public T convert(JsonElement element, String key, TypedMap context) {
    //? if >=1.20.5 {
    return codec.parse(JsonOps.INSTANCE, element).getOrThrow(ErrorFactory.JSON_SYNTAX_ERROR::create);
    //?} else {
    /*return net.minecraft.Util.getOrThrow(codec.parse(JsonOps.INSTANCE, element), ErrorFactory.JSON_SYNTAX_ERROR::create);
    *///?}
  }

  @Override
  public JsonElement serialize(T object) {
    //? if >=1.20.5 {
    return codec.encodeStart(JsonOps.INSTANCE, object).getOrThrow(ErrorFactory.RUNTIME::create);
    //?} else {
    /*return net.minecraft.Util.getOrThrow(codec.encodeStart(JsonOps.INSTANCE, object), ErrorFactory.RUNTIME::create);
    *///?}
  }

  @Override
  public T decode(FriendlyByteBuf buffer, TypedMap context) {
    //? if >=1.20.2 {
    return buffer.readWithCodec(ops, codec, NbtAccounter.unlimitedHeap());
    //?} elif <1.17 {
    /*try {
      return buffer.readWithCodec(codec);
    } catch (java.io.IOException e) {
      throw new io.netty.handler.codec.DecoderException(e);
    }
    *///?} else {
    /*return buffer.readWithCodec(/^? if >=1.19.4 {^/ops, /^?}^/codec);
    *///?}
  }

  @Override
  public void encode(FriendlyByteBuf buffer, T object) {
    //? if <1.17 {
    /*try {
      buffer.writeWithCodec(codec, object);
    } catch (java.io.IOException e) {
      throw new io.netty.handler.codec.EncoderException(e);
    }
    *///?} else {
    buffer.writeWithCodec(/*? if >=1.19.4 {*/ops, /*?}*/codec, object);
    //?}
  }
}
