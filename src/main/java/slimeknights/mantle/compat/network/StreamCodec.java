package slimeknights.mantle.compat.network;

//? if <1.20.5 {
/*import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import io.netty.buffer.ByteBuf;

import java.util.function.BiFunction;
import java.util.function.Function;

// Minimal 1.20.5+ StreamCodec compatibility layer for Minecraft 1.20.4.
public interface StreamCodec<B, V> {
  V decode(B buffer);

  void encode(B buffer, V value);

  default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
    StreamCodec<B, V> self = this;
    return new StreamCodec<>() {
      @Override
      public O decode(B buffer) {
        return to.apply(self.decode(buffer));
      }

      @Override
      public void encode(B buffer, O value) {
        self.encode(buffer, from.apply(value));
      }
    };
  }

  default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
    return operation.apply(this);
  }

  @SuppressWarnings("unchecked")
  default <O extends ByteBuf> StreamCodec<O, V> cast() {
    return (StreamCodec<O, V>) this;
  }

  default <O extends ByteBuf> StreamCodec<O, V> mapStream(Function<O, ? extends B> function) {
    StreamCodec<B, V> self = this;
    return new StreamCodec<>() {
      @Override
      public V decode(O buffer) {
        return self.decode(function.apply(buffer));
      }

      @Override
      public void encode(O buffer, V value) {
        self.encode(function.apply(buffer), value);
      }
    };
  }

  default <O> StreamCodec<B, O> dispatch(
    Function<? super O, ? extends V> type,
    Function<? super V, ? extends StreamCodec<? super B, ? extends O>> codec
  ) {
    StreamCodec<B, V> self = this;
    return new StreamCodec<>() {
      @Override
      public O decode(B buffer) {
        V key = self.decode(buffer);
        StreamCodec<? super B, ? extends O> valueCodec = codec.apply(key);
        return valueCodec.decode(buffer);
      }

      @SuppressWarnings("unchecked")
      @Override
      public void encode(B buffer, O value) {
        V key = type.apply(value);
        StreamCodec<B, O> valueCodec = (StreamCodec<B, O>) codec.apply(key);
        self.encode(buffer, key);
        valueCodec.encode(buffer, value);
      }
    };
  }

  static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
    return new StreamCodec<>() {
      @Override
      public V decode(B buffer) {
        return decoder.decode(buffer);
      }

      @Override
      public void encode(B buffer, V value) {
        encoder.encode(buffer, value);
      }
    };
  }

  static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
    return new StreamCodec<>() {
      @Override
      public V decode(B buffer) {
        return decoder.decode(buffer);
      }

      @Override
      public void encode(B buffer, V value) {
        encoder.encode(value, buffer);
      }
    };
  }

  static <B, V> StreamCodec<B, V> unit(V expected) {
    return new StreamCodec<>() {
      @Override
      public V decode(B buffer) {
        return expected;
      }

      @Override
      public void encode(B buffer, V value) {
        if (!value.equals(expected)) {
          throw new IllegalStateException("Can't encode '" + value + "', expected '" + expected + "'");
        }
      }
    };
  }

  static <B, C, T1> StreamCodec<B, C> composite(
    StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
    Function<T1, C> factory
  ) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        return factory.apply(codec1.decode(buffer));
      }

      @Override
      public void encode(B buffer, C value) {
        codec1.encode(buffer, getter1.apply(value));
      }
    };
  }

  static <B, C, T1, T2> StreamCodec<B, C> composite(
    StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
    StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
    BiFunction<T1, T2, C> factory
  ) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        T1 v1 = codec1.decode(buffer);
        T2 v2 = codec2.decode(buffer);
        return factory.apply(v1, v2);
      }

      @Override
      public void encode(B buffer, C value) {
        codec1.encode(buffer, getter1.apply(value));
        codec2.encode(buffer, getter2.apply(value));
      }
    };
  }

  static <B, C, T1, T2, T3> StreamCodec<B, C> composite(
    StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
    StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
    StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
    Function3<T1, T2, T3, C> factory
  ) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        T1 v1 = codec1.decode(buffer);
        T2 v2 = codec2.decode(buffer);
        T3 v3 = codec3.decode(buffer);
        return factory.apply(v1, v2, v3);
      }

      @Override
      public void encode(B buffer, C value) {
        codec1.encode(buffer, getter1.apply(value));
        codec2.encode(buffer, getter2.apply(value));
        codec3.encode(buffer, getter3.apply(value));
      }
    };
  }

  static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(
    StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
    StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
    StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
    StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
    Function4<T1, T2, T3, T4, C> factory
  ) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        T1 v1 = codec1.decode(buffer);
        T2 v2 = codec2.decode(buffer);
        T3 v3 = codec3.decode(buffer);
        T4 v4 = codec4.decode(buffer);
        return factory.apply(v1, v2, v3, v4);
      }

      @Override
      public void encode(B buffer, C value) {
        codec1.encode(buffer, getter1.apply(value));
        codec2.encode(buffer, getter2.apply(value));
        codec3.encode(buffer, getter3.apply(value));
        codec4.encode(buffer, getter4.apply(value));
      }
    };
  }

  static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(
    StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
    StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
    StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
    StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
    StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
    Function5<T1, T2, T3, T4, T5, C> factory
  ) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        T1 v1 = codec1.decode(buffer);
        T2 v2 = codec2.decode(buffer);
        T3 v3 = codec3.decode(buffer);
        T4 v4 = codec4.decode(buffer);
        T5 v5 = codec5.decode(buffer);
        return factory.apply(v1, v2, v3, v4, v5);
      }

      @Override
      public void encode(B buffer, C value) {
        codec1.encode(buffer, getter1.apply(value));
        codec2.encode(buffer, getter2.apply(value));
        codec3.encode(buffer, getter3.apply(value));
        codec4.encode(buffer, getter4.apply(value));
        codec5.encode(buffer, getter5.apply(value));
      }
    };
  }

  static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(
    StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
    StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
    StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
    StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
    StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
    StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
    Function6<T1, T2, T3, T4, T5, T6, C> factory
  ) {
    return new StreamCodec<>() {
      @Override
      public C decode(B buffer) {
        T1 v1 = codec1.decode(buffer);
        T2 v2 = codec2.decode(buffer);
        T3 v3 = codec3.decode(buffer);
        T4 v4 = codec4.decode(buffer);
        T5 v5 = codec5.decode(buffer);
        T6 v6 = codec6.decode(buffer);
        return factory.apply(v1, v2, v3, v4, v5, v6);
      }

      @Override
      public void encode(B buffer, C value) {
        codec1.encode(buffer, getter1.apply(value));
        codec2.encode(buffer, getter2.apply(value));
        codec3.encode(buffer, getter3.apply(value));
        codec4.encode(buffer, getter4.apply(value));
        codec5.encode(buffer, getter5.apply(value));
        codec6.encode(buffer, getter6.apply(value));
      }
    };
  }

  @FunctionalInterface
  interface StreamDecoder<I, T> {
    T decode(I buffer);
  }

  @FunctionalInterface
  interface StreamEncoder<O, T> {
    void encode(O buffer, T value);
  }

  @FunctionalInterface
  interface StreamMemberEncoder<O, T> {
    void encode(T value, O buffer);
  }

  @FunctionalInterface
  interface CodecOperation<B, S, T> {
    StreamCodec<B, T> apply(StreamCodec<B, S> codec);
  }
}
*///?}
