package slimeknights.mantle.compat.network;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
*///?}
//? if >=1.20.2 <1.20.5 {
/*import net.minecraft.network.Utf8String;
import net.minecraft.network.VarInt;
import net.minecraft.network.VarLong;
*///?} elif <1.20.2 {
/*import net.minecraft.nbt.TagTypes;
import net.minecraft.network.FriendlyByteBuf;
import java.io.DataInput;
import java.io.DataOutput;
*///?}
//? if <1.20.5 {
/*import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Supplier;

// Minimal 1.20.5+ ByteBufCodecs compatibility layer for Minecraft 1.20.4.
public final class ByteBufCodecs {
  private ByteBufCodecs() {}

  public static final StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
  public static final StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((buf, v) -> buf.writeByte(v), ByteBuf::readByte);
  public static final StreamCodec<ByteBuf, Short> SHORT = StreamCodec.of((buf, v) -> buf.writeShort(v), ByteBuf::readShort);
  public static final StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
  public static final StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of(ByteBufCodecs::writeVarInt, ByteBufCodecs::readVarInt);
  public static final StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
  public static final StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of(ByteBufCodecs::writeVarLong, ByteBufCodecs::readVarLong);
  public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
  public static final StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
  public static final StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(32767);

  public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = new StreamCodec<>() {
    @Override
    public byte[] decode(ByteBuf buffer) {
      int len = readVarInt(buffer);
      if (len > buffer.readableBytes()) {
        throw new DecoderException("ByteArray with size " + len + " is bigger than allowed " + buffer.readableBytes());
      }
      byte[] bytes = new byte[len];
      buffer.readBytes(bytes);
      return bytes;
    }

    @Override
    public void encode(ByteBuf buffer, byte[] value) {
      writeVarInt(buffer, value.length);
      buffer.writeBytes(value);
    }
  };

*///?}
//? if >=1.20.2 <1.20.5 {
/*  private static int readVarInt(ByteBuf buffer) {
    return VarInt.read(buffer);
  }

  private static void writeVarInt(ByteBuf buffer, int value) {
    VarInt.write(buffer, value);
  }

  private static long readVarLong(ByteBuf buffer) {
    return VarLong.read(buffer);
  }

  private static void writeVarLong(ByteBuf buffer, long value) {
    VarLong.write(buffer, value);
  }

  private static String readUtf8(ByteBuf buffer, int maxLength) {
    return Utf8String.read(buffer, maxLength);
  }

  private static void writeUtf8(ByteBuf buffer, String value, int maxLength) {
    Utf8String.write(buffer, value, maxLength);
  }

  private static NbtAccounter defaultAccounter() {
    return NbtAccounter.create(2097152L);
  }

  private static NbtAccounter unlimitedAccounter() {
    return NbtAccounter.unlimitedHeap();
  }
*///?} elif <1.20.2 {
/*  private static int readVarInt(ByteBuf buffer) {
    return new FriendlyByteBuf(buffer).readVarInt();
  }

  private static void writeVarInt(ByteBuf buffer, int value) {
    new FriendlyByteBuf(buffer).writeVarInt(value);
  }

  private static long readVarLong(ByteBuf buffer) {
    return new FriendlyByteBuf(buffer).readVarLong();
  }

  private static void writeVarLong(ByteBuf buffer, long value) {
    new FriendlyByteBuf(buffer).writeVarLong(value);
  }

  private static String readUtf8(ByteBuf buffer, int maxLength) {
    return new FriendlyByteBuf(buffer).readUtf(maxLength);
  }

  private static void writeUtf8(ByteBuf buffer, String value, int maxLength) {
    new FriendlyByteBuf(buffer).writeUtf(value, maxLength);
  }

  private static NbtAccounter defaultAccounter() {
    return new NbtAccounter(2097152L);
  }

  private static NbtAccounter unlimitedAccounter() {
    return NbtAccounter.UNLIMITED;
  }
*///?}
//? if <1.20.5 {
/*
  public static final StreamCodec<ByteBuf, Tag> TAG = tagCodec(ByteBufCodecs::defaultAccounter);
  public static final StreamCodec<ByteBuf, Tag> TRUSTED_TAG = tagCodec(ByteBufCodecs::unlimitedAccounter);
  public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = compoundTagCodec(ByteBufCodecs::defaultAccounter);
  public static final StreamCodec<ByteBuf, CompoundTag> TRUSTED_COMPOUND_TAG = compoundTagCodec(ByteBufCodecs::unlimitedAccounter);

  public static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
    return new StreamCodec<>() {
      @Override
      public String decode(ByteBuf buffer) {
        return readUtf8(buffer, maxLength);
      }

      @Override
      public void encode(ByteBuf buffer, String value) {
        writeUtf8(buffer, value, maxLength);
      }
    };
  }

  public static StreamCodec<ByteBuf, Tag> tagCodec(Supplier<NbtAccounter> accounter) {
    return new StreamCodec<>() {
      @Override
      public Tag decode(ByteBuf buffer) {
        Tag tag = readTag(buffer, accounter.get());
        if (tag == null) {
          throw new DecoderException("Expected non-null tag");
        }
        return tag;
      }

      @Override
      public void encode(ByteBuf buffer, Tag value) {
        if (value == EndTag.INSTANCE) {
          throw new EncoderException("Expected non-null tag");
        }
        writeTag(buffer, value);
      }
    };
  }

  public static StreamCodec<ByteBuf, CompoundTag> compoundTagCodec(Supplier<NbtAccounter> accounter) {
    return tagCodec(accounter).map(tag -> {
      if (tag instanceof CompoundTag compound) {
        return compound;
      }
      throw new DecoderException("Not a compound tag: " + tag);
    }, compound -> compound);
  }

  @Nullable
  private static Tag readTag(ByteBuf buffer, NbtAccounter accounter) {
    try {
*///?}
//? if >=1.20.2 <1.20.5 {
/*      Tag tag = NbtIo.readAnyTag(new ByteBufInputStream(buffer), accounter);
      return tag.getId() == 0 ? null : tag;
*///?} elif <1.20.2 {
/*      DataInput input = new ByteBufInputStream(buffer);
      byte id = input.readByte();
      return id == 0 ? null : TagTypes.getType(id).load(input, 0, accounter);
*///?}
//? if <1.20.5 {
/*    } catch (IOException e) {
      throw new DecoderException(e);
    }
  }

  private static void writeTag(ByteBuf buffer, @Nullable Tag tag) {
    try {
*///?}
//? if >=1.20.2 <1.20.5 {
/*      NbtIo.writeAnyTag(tag == null ? EndTag.INSTANCE : tag, new ByteBufOutputStream(buffer));
*///?} elif <1.20.2 {
/*      DataOutput output = new ByteBufOutputStream(buffer);
      Tag toWrite = tag == null ? EndTag.INSTANCE : tag;
      output.writeByte(toWrite.getId());
      if (toWrite.getId() != 0) {
        toWrite.write(output);
      }
*///?}
//? if <1.20.5 {
/*    } catch (IOException e) {
      throw new EncoderException(e);
    }
  }

  public static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> codec) {
    return TAG.map(
      tag -> codec.parse(NbtOps.INSTANCE, tag).getOrThrow(false, msg -> { throw new DecoderException("Failed to decode: " + msg); }),
      value -> codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow(false, msg -> { throw new EncoderException("Failed to encode: " + msg); })
    );
  }

  public static <T> StreamCodec<ByteBuf, T> fromCodecTrusted(Codec<T> codec) {
    return TRUSTED_TAG.map(
      tag -> codec.parse(NbtOps.INSTANCE, tag).getOrThrow(false, msg -> { throw new DecoderException("Failed to decode: " + msg); }),
      value -> codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow(false, msg -> { throw new EncoderException("Failed to encode: " + msg); })
    );
  }

  public static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(Codec<T> codec) {
    return new StreamCodec<>() {
      @Override
      public T decode(RegistryFriendlyByteBuf buffer) {
        Tag tag = TAG.decode(buffer);
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, buffer.registryAccess());
        return codec.parse(ops, tag).getOrThrow(false, msg -> { throw new DecoderException("Failed to decode: " + msg); });
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, T value) {
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, buffer.registryAccess());
        Tag tag = codec.encodeStart(ops, value).getOrThrow(false, msg -> { throw new EncoderException("Failed to encode: " + msg); });
        TAG.encode(buffer, tag);
      }
    };
  }

  public static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<B, V> codec) {
    return new StreamCodec<>() {
      @Override
      public Optional<V> decode(B buffer) {
        return buffer.readBoolean() ? Optional.of(codec.decode(buffer)) : Optional.empty();
      }

      @Override
      public void encode(B buffer, Optional<V> value) {
        if (value.isPresent()) {
          buffer.writeBoolean(true);
          codec.encode(buffer, value.get());
        } else {
          buffer.writeBoolean(false);
        }
      }
    };
  }

  public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
    return codec -> collection(ArrayList::new, codec);
  }

  public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
    return codec -> collection(ArrayList::new, codec, maxSize);
  }

  public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory, StreamCodec<? super B, V> elementCodec) {
    return collection(factory, elementCodec, Integer.MAX_VALUE);
  }

  public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory, StreamCodec<? super B, V> elementCodec, int maxSize) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        int size = readVarInt(buffer);
        if (size > maxSize) {
          throw new DecoderException("Collection size " + size + " exceeds max " + maxSize);
        }
        C result = factory.apply(Math.min(size, 65536));
        for (int i = 0; i < size; i++) {
          result.add(elementCodec.decode(buffer));
        }
        return result;
      }

      @Override
      public void encode(B buffer, C value) {
        if (value.size() > maxSize) {
          throw new EncoderException("Collection size " + value.size() + " exceeds max " + maxSize);
        }
        writeVarInt(buffer, value.size());
        for (V element : value) {
          elementCodec.encode(buffer, element);
        }
      }
    };
  }

  public static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> byId, java.util.function.ToIntFunction<T> toId) {
    return new StreamCodec<>() {
      @Override
      public T decode(ByteBuf buffer) {
        return byId.apply(readVarInt(buffer));
      }

      @Override
      public void encode(ByteBuf buffer, T value) {
        int id = toId.applyAsInt(value);
        if (id == -1) {
          throw new EncoderException("Can't find id for '" + value + "'");
        }
        writeVarInt(buffer, id);
      }
    };
  }

  public static <T> StreamCodec<ByteBuf, T> idMapper(IdMap<T> idMap) {
    return idMapper(/^? if <1.18.2 {^//^index -> slimeknights.mantle.compat.CompatUtil.byIdOrThrow(idMap, index)^//^?} else {^/idMap::byIdOrThrow/^?}^/, idMap::getId);
  }

  public static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> registryKey) {
    return new StreamCodec<>() {
      @Override
      public T decode(RegistryFriendlyByteBuf buffer) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        return reg.byIdOrThrow(readVarInt(buffer));
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, T value) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        int id = reg.getId(value);
        if (id == -1) {
          throw new EncoderException("Can't find id for '" + value + "' in registry " + registryKey.location());
        }
        writeVarInt(buffer, id);
      }
    };
  }

  public static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> registryKey) {
    return new StreamCodec<>() {
      @Override
      public Holder<T> decode(RegistryFriendlyByteBuf buffer) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        return reg.asHolderIdMap().byIdOrThrow(readVarInt(buffer));
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, Holder<T> value) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        int id = reg.asHolderIdMap().getId(value);
        if (id == -1) {
          throw new EncoderException("Can't find id for holder '" + value + "' in registry " + registryKey.location());
        }
        writeVarInt(buffer, id);
      }
    };
  }

  public static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holder(
    ResourceKey<? extends Registry<T>> registryKey,
    StreamCodec<? super RegistryFriendlyByteBuf, T> directCodec
  ) {
    return new StreamCodec<>() {
      @Override
      public Holder<T> decode(RegistryFriendlyByteBuf buffer) {
        int id = readVarInt(buffer);
        if (id == 0) {
          return Holder.direct(directCodec.decode(buffer));
        }
        return buffer.registryAccess().registryOrThrow(registryKey).asHolderIdMap().byIdOrThrow(id - 1);
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, Holder<T> value) {
        if (value.kind() == Holder.Kind.REFERENCE) {
          int id = buffer.registryAccess().registryOrThrow(registryKey).asHolderIdMap().getId(value);
          if (id == -1) {
            throw new EncoderException("Can't find id for holder '" + value + "' in registry " + registryKey.location());
          }
          writeVarInt(buffer, id + 1);
        } else {
          writeVarInt(buffer, 0);
          directCodec.encode(buffer, value.value());
        }
      }
    };
  }

  public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION =
    STRING_UTF8.map(ResourceLocation::new, ResourceLocation::toString);
}
*///?}
