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
import net.minecraft.network.Utf8String;
import net.minecraft.network.VarInt;
import net.minecraft.network.VarLong;
import net.minecraft.resources.RegistryOps;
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
  public static final StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of(VarInt::write, VarInt::read);
  public static final StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
  public static final StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of(VarLong::write, VarLong::read);
  public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
  public static final StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
  public static final StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(32767);

  public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = new StreamCodec<>() {
    @Override
    public byte[] decode(ByteBuf buffer) {
      int len = VarInt.read(buffer);
      if (len > buffer.readableBytes()) {
        throw new DecoderException("ByteArray with size " + len + " is bigger than allowed " + buffer.readableBytes());
      }
      byte[] bytes = new byte[len];
      buffer.readBytes(bytes);
      return bytes;
    }

    @Override
    public void encode(ByteBuf buffer, byte[] value) {
      VarInt.write(buffer, value.length);
      buffer.writeBytes(value);
    }
  };

  public static final StreamCodec<ByteBuf, Tag> TAG = tagCodec(() -> NbtAccounter.create(2097152L));
  public static final StreamCodec<ByteBuf, Tag> TRUSTED_TAG = tagCodec(NbtAccounter::unlimitedHeap);
  public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = compoundTagCodec(() -> NbtAccounter.create(2097152L));
  public static final StreamCodec<ByteBuf, CompoundTag> TRUSTED_COMPOUND_TAG = compoundTagCodec(NbtAccounter::unlimitedHeap);

  public static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
    return new StreamCodec<>() {
      @Override
      public String decode(ByteBuf buffer) {
        return Utf8String.read(buffer, maxLength);
      }

      @Override
      public void encode(ByteBuf buffer, String value) {
        Utf8String.write(buffer, value, maxLength);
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
      Tag tag = NbtIo.readAnyTag(new ByteBufInputStream(buffer), accounter);
      return tag.getId() == 0 ? null : tag;
    } catch (IOException e) {
      throw new DecoderException(e);
    }
  }

  private static void writeTag(ByteBuf buffer, @Nullable Tag tag) {
    try {
      NbtIo.writeAnyTag(tag == null ? EndTag.INSTANCE : tag, new ByteBufOutputStream(buffer));
    } catch (IOException e) {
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
        int size = VarInt.read(buffer);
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
        VarInt.write(buffer, value.size());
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
        return byId.apply(VarInt.read(buffer));
      }

      @Override
      public void encode(ByteBuf buffer, T value) {
        int id = toId.applyAsInt(value);
        if (id == -1) {
          throw new EncoderException("Can't find id for '" + value + "'");
        }
        VarInt.write(buffer, id);
      }
    };
  }

  public static <T> StreamCodec<ByteBuf, T> idMapper(IdMap<T> idMap) {
    return idMapper(idMap::byIdOrThrow, idMap::getId);
  }

  public static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> registryKey) {
    return new StreamCodec<>() {
      @Override
      public T decode(RegistryFriendlyByteBuf buffer) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        return reg.byIdOrThrow(VarInt.read(buffer));
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, T value) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        int id = reg.getId(value);
        if (id == -1) {
          throw new EncoderException("Can't find id for '" + value + "' in registry " + registryKey.location());
        }
        VarInt.write(buffer, id);
      }
    };
  }

  public static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> registryKey) {
    return new StreamCodec<>() {
      @Override
      public Holder<T> decode(RegistryFriendlyByteBuf buffer) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        return reg.asHolderIdMap().byIdOrThrow(VarInt.read(buffer));
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, Holder<T> value) {
        Registry<T> reg = buffer.registryAccess().registryOrThrow(registryKey);
        int id = reg.asHolderIdMap().getId(value);
        if (id == -1) {
          throw new EncoderException("Can't find id for holder '" + value + "' in registry " + registryKey.location());
        }
        VarInt.write(buffer, id);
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
        int id = VarInt.read(buffer);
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
          VarInt.write(buffer, id + 1);
        } else {
          VarInt.write(buffer, 0);
          directCodec.encode(buffer, value.value());
        }
      }
    };
  }

  public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION =
    STRING_UTF8.map(ResourceLocation::new, ResourceLocation::toString);
}
*///?}
