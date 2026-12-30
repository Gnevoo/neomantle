package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import slimeknights.mantle.Mantle;
import java.util.Optional;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import javax.annotation.Nullable;
import java.util.Objects;

// Minimal 1.20.5+ DataComponentType compatibility layer backed by ItemStack NBT in 1.20.4.
public interface DataComponentType<T> {
  // Key inside ItemStack root NBT holding custom (non-vanilla) registered components
  String CUSTOM_COMPONENTS_KEY = "mantle:components";

  @Nullable
  Codec<T> codec();

  default Codec<T> codecOrThrow() {
    Codec<T> c = codec();
    if (c == null) {
      throw new IllegalStateException(this + " is not a persistent component");
    }
    return c;
  }

  default boolean isTransient() {
    return codec() == null;
  }

  StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();

  // Internal NBT bridge used by ItemStackComponentHolder
  @Nullable
  T readFromStack(ItemStack stack);

  void writeToStack(ItemStack stack, @Nullable T value);

  boolean isPresentInStack(ItemStack stack);

  @Nullable
  default T defaultForItem(Item item) {
    return null;
  }

  static <T> Builder<T> builder() {
    return new Builder<>();
  }

  interface NbtBridge<T> {
    @Nullable
    T read(ItemStack stack);

    void write(ItemStack stack, @Nullable T value);

    boolean isPresent(ItemStack stack);

    @Nullable
    default T itemDefault(Item item) {
      return null;
    }
  }

  class Builder<T> {
    @Nullable
    private Codec<T> codec;
    @Nullable
    private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    @Nullable
    private NbtBridge<T> nbtBridge;

    public Builder<T> persistent(Codec<T> codec) {
      this.codec = codec;
      return this;
    }

    public Builder<T> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
      this.streamCodec = streamCodec;
      return this;
    }

    public Builder<T> cacheEncoding() {
      return this;
    }

    public Builder<T> nbtBridge(NbtBridge<T> bridge) {
      this.nbtBridge = bridge;
      return this;
    }

    public DataComponentType<T> build() {
      StreamCodec<? super RegistryFriendlyByteBuf, T> net = this.streamCodec;
      if (net == null && this.codec != null) {
        net = ByteBufCodecs.fromCodecWithRegistries(this.codec);
      }
      if (net == null) {
        net = new StreamCodec<>() {
          @Override
          public T decode(RegistryFriendlyByteBuf buffer) {
            throw new UnsupportedOperationException("Component has no stream codec");
          }

          @Override
          public void encode(RegistryFriendlyByteBuf buffer, T value) {
            throw new UnsupportedOperationException("Component has no stream codec");
          }
        };
      }
      return new SimpleType<>(this.codec, net, this.nbtBridge);
    }
  }

  final class SimpleType<T> implements DataComponentType<T> {
    @Nullable
    private final Codec<T> codec;
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    @Nullable
    private final NbtBridge<T> nbtBridge;

    SimpleType(@Nullable Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, @Nullable NbtBridge<T> nbtBridge) {
      this.codec = codec;
      this.streamCodec = streamCodec;
      this.nbtBridge = nbtBridge;
    }

    @Nullable
    @Override
    public Codec<T> codec() {
      return codec;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
      return streamCodec;
    }

    private boolean isTag() {
      return codec == CompoundTag.CODEC;
    }

    @Nullable
    private String customKey() {
      ResourceLocation id = DataComponentRegistry.REGISTRY.getKey(this);
      return id != null ? id.toString() : null;
    }

    private static DynamicOps<Tag> nbtOps() {
      return DataComponentRegistry.nbtOps();
    }

    @Nullable
    @Override
    public T readFromStack(ItemStack stack) {
      if (nbtBridge != null) {
        return nbtBridge.read(stack);
      }
      if (codec == null || !stack.hasTag()) {
        return null;
      }
      CompoundTag tag = stack.getTag();
      if (tag == null || !tag.contains(CUSTOM_COMPONENTS_KEY, Tag.TAG_COMPOUND)) {
        return null;
      }
      String key = customKey();
      if (key == null) {
        return null;
      }
      CompoundTag comps = tag.getCompound(CUSTOM_COMPONENTS_KEY);
      if (!comps.contains(key)) {
        return null;
      }
      // tags are stored as they are, so skip the copy the codec makes. As in 1.20.5, whoever reads one must not change it
      if (isTag()) {
        @SuppressWarnings("unchecked")
        T value = comps.get(key) instanceof CompoundTag compound ? (T) compound : null;
        return value;
      }
      return codec.parse(nbtOps(), comps.get(key))
        .resultOrPartial(error -> Mantle.logger.error("Failed to read component {}: {}", key, error)).orElse(null);
    }

    @Override
    public void writeToStack(ItemStack stack, @Nullable T value) {
      if (nbtBridge != null) {
        nbtBridge.write(stack, value);
        return;
      }
      String key = customKey();
      if (key == null || codec == null) {
        return;
      }
      if (value == null) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(CUSTOM_COMPONENTS_KEY, Tag.TAG_COMPOUND)) {
          CompoundTag comps = tag.getCompound(CUSTOM_COMPONENTS_KEY);
          comps.remove(key);
          if (comps.isEmpty()) {
            tag.remove(CUSTOM_COMPONENTS_KEY);
          }
          if (tag.isEmpty()) {
            stack.setTag(null);
          }
        }
        return;
      }
      Optional<Tag> encoded = isTag() ? Optional.of((Tag) value) : codec.encodeStart(nbtOps(), value)
        .resultOrPartial(error -> Mantle.logger.error("Failed to write component {}: {}", key, error));
      encoded.ifPresent(encodedTag -> {
        CompoundTag tag = stack.getOrCreateTag();
        CompoundTag comps = tag.getCompound(CUSTOM_COMPONENTS_KEY);
        comps.put(key, encodedTag);
        tag.put(CUSTOM_COMPONENTS_KEY, comps);
      });
    }

    @Override
    public boolean isPresentInStack(ItemStack stack) {
      if (nbtBridge != null) {
        return nbtBridge.isPresent(stack);
      }
      CompoundTag tag = stack.getTag();
      if (tag == null || !tag.contains(CUSTOM_COMPONENTS_KEY, Tag.TAG_COMPOUND)) {
        return false;
      }
      String key = customKey();
      return key != null && tag.getCompound(CUSTOM_COMPONENTS_KEY).contains(key);
    }

    @Nullable
    @Override
    public T defaultForItem(Item item) {
      return nbtBridge != null ? nbtBridge.itemDefault(item) : null;
    }

    @Override
    public String toString() {
      ResourceLocation id = DataComponentRegistry.REGISTRY.getKey(this);
      return id != null ? id.toString() : "unregistered_component";
    }
  }
}
*///?}
