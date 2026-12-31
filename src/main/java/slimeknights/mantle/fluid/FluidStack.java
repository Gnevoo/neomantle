package slimeknights.mantle.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;

/**
 * Amount of a fluid with data components, the fluid counterpart of {@link net.minecraft.world.item.ItemStack}.
 * Amounts are in millibuckets ({@link #BUCKET} per bucket), the unit of recipes and screens. The Fabric transfer API works in droplets,
 * use {@link #toDroplets(int)} and {@link #fromDroplets(long)} at that boundary: a millibucket is exactly {@link #DROPLETS_PER_MB} droplets.
 */
public final class FluidStack implements DataComponentHolder {
  /** Millibuckets in a bucket */
  public static final int BUCKET = 1000;
  /** Droplets of the Fabric transfer API in a millibucket */
  public static final int DROPLETS_PER_MB = 81;
  /** Stack with no fluid */
  public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0, new PatchedDataComponentMap(DataComponentMap.EMPTY));

  //? if >=1.20.5 {
  private static final Codec<Fluid> NON_EMPTY_FLUID = BuiltInRegistries.FLUID.byNameCodec().validate(
    fluid -> fluid == Fluids.EMPTY ? DataResult.error(() -> "Fluid must not be minecraft:empty") : DataResult.success(fluid));
  /** Codec for a fluid that is not empty */
  public static final Codec<FluidStack> CODEC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
    NON_EMPTY_FLUID.fieldOf("id").forGetter(FluidStack::getFluid),
    ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
    DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
  ).apply(instance, FluidStack::new)));
  /** Codec that maps the empty stack to an empty object */
  public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(
    stack -> stack.orElse(EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
  //?} else {
  /*private static final Codec<Fluid> NON_EMPTY_FLUID = /^? if <1.19.4 {^//^slimeknights.mantle.compat.CompatUtil.validate(^//^?} else {^/ExtraCodecs.validate(/^?}^/BuiltInRegistries.FLUID.byNameCodec(),
    fluid -> fluid == Fluids.EMPTY ? DataResult.error(() -> "Fluid must not be minecraft:empty") : DataResult.success(fluid));
  public static final Codec<FluidStack> CODEC = ExtraCodecs.lazyInitializedCodec(() -> RecordCodecBuilder.create(instance -> instance.group(
    NON_EMPTY_FLUID.fieldOf("id").forGetter(FluidStack::getFluid),
    ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
    DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
  ).apply(instance, FluidStack::new)));
  public static final Codec<FluidStack> OPTIONAL_CODEC = new Codec<>() {
    @Override
    public <T> DataResult<com.mojang.datafixers.util.Pair<FluidStack, T>> decode(com.mojang.serialization.DynamicOps<T> ops, T input) {
      return ops.getMap(input).flatMap(map -> map.entries().findAny().isEmpty()
        ? DataResult.success(com.mojang.datafixers.util.Pair.of(FluidStack.EMPTY, input))
        : CODEC.decode(ops, input));
    }

    @Override
    public <T> DataResult<T> encode(FluidStack input, com.mojang.serialization.DynamicOps<T> ops, T prefix) {
      return input.isEmpty() ? DataResult.success(ops.emptyMap()) : CODEC.encode(input, ops, prefix);
    }
  };
  *///?}
  /** Network codec that accepts the empty stack */
  public static final StreamCodec<RegistryFriendlyByteBuf,FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<>() {
    private static final StreamCodec<RegistryFriendlyByteBuf,Fluid> FLUID = ByteBufCodecs.registry(Registries.FLUID);

    @Override
    public FluidStack decode(RegistryFriendlyByteBuf buffer) {
      int amount = buffer.readVarInt();
      return amount <= 0 ? EMPTY : new FluidStack(FLUID.decode(buffer), amount, DataComponentPatch.STREAM_CODEC.decode(buffer));
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, FluidStack stack) {
      buffer.writeVarInt(stack.getAmount());
      if (!stack.isEmpty()) {
        FLUID.encode(buffer, stack.getFluid());
        DataComponentPatch.STREAM_CODEC.encode(buffer, stack.getComponentsPatch());
      }
    }
  };
  /** Network codec that rejects the empty stack */
  public static final StreamCodec<RegistryFriendlyByteBuf,FluidStack> STREAM_CODEC = OPTIONAL_STREAM_CODEC.map(FluidStack::requireNonEmpty, FluidStack::requireNonEmpty);

  private final Fluid fluid;
  private final PatchedDataComponentMap components;
  private int amount;

  private FluidStack(Fluid fluid, int amount, PatchedDataComponentMap components) {
    this.fluid = fluid;
    this.amount = amount;
    this.components = components;
  }

  public FluidStack(Fluid fluid, int amount, DataComponentPatch components) {
    this(fluid, amount, PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, components));
  }

  public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch components) {
    this(fluid.value(), amount, components);
  }

  public FluidStack(Fluid fluid, int amount) {
    this(fluid, amount, DataComponentPatch.EMPTY);
  }

  public FluidStack(Holder<Fluid> fluid, int amount) {
    this(fluid.value(), amount);
  }

  private static FluidStack requireNonEmpty(FluidStack stack) {
    if (stack.isEmpty()) {
      throw new IllegalStateException("Empty fluid stack is not allowed");
    }
    return stack;
  }


  /* Transfer API */

  /** Creates a stack from a transfer API resource and an amount in millibuckets */
  public static FluidStack of(FluidVariant variant, int amount) {
    //? if >=1.20.5 {
    return variant.isBlank() || amount <= 0 ? EMPTY : new FluidStack(variant.getFluid(), amount, variant./*? if >=26.1 {*//*getComponentsPatch()*//*?} else {*/getComponents()/*?}*/);
    //?} else {
    /*if (variant.isBlank() || amount <= 0) {
      return EMPTY;
    }
    CompoundTag nbt = variant.getNbt();
    DataComponentPatch patch = DataComponentPatch.EMPTY;
    if (nbt != null && !nbt.isEmpty()) {
      patch = DataComponentPatch.CODEC.parse(slimeknights.mantle.compat.component.DataComponentRegistry.nbtOps(), nbt)
        .result().orElse(DataComponentPatch.EMPTY);
    }
    return new FluidStack(variant.getFluid(), amount, patch);
    *///?}
  }

  /** Gets the transfer API resource for this stack, blank if empty */
  public FluidVariant toVariant() {
    //? if >=1.20.5 {
    return isEmpty() ? FluidVariant.blank() : FluidVariant.of(fluid, getComponentsPatch());
    //?} else {
    /*if (isEmpty()) {
      return FluidVariant.blank();
    }
    DataComponentPatch patch = getComponentsPatch();
    CompoundTag nbt = null;
    if (!patch.isEmpty()) {
      Tag encoded = DataComponentPatch.CODEC.encodeStart(slimeknights.mantle.compat.component.DataComponentRegistry.nbtOps(), patch)
        .result().orElse(null);
      if (encoded instanceof CompoundTag compound && !compound.isEmpty()) {
        nbt = compound;
      }
    }
    return FluidVariant.of(fluid, nbt);
    *///?}
  }

  /** Converts millibuckets to droplets */
  public static long toDroplets(int millibuckets) {
    return (long)millibuckets * DROPLETS_PER_MB;
  }

  /** Converts droplets to whole millibuckets, rounding down. Callers must leave the remainder where it was. */
  public static int fromDroplets(long droplets) {
    return (int)Math.min(Integer.MAX_VALUE, droplets / DROPLETS_PER_MB);
  }


  /* Fluid */

  /** Checks if there is no fluid */
  public boolean isEmpty() {
    return this == EMPTY || amount <= 0 || fluid == Fluids.EMPTY;
  }

  /** Gets the fluid, {@link Fluids#EMPTY} if the stack is empty */
  public Fluid getFluid() {
    return isEmpty() ? Fluids.EMPTY : fluid;
  }

  @SuppressWarnings("deprecation")  // the holder is the standard way to check tags
  public Holder<Fluid> getFluidHolder() {
    return getFluid().builtInRegistryHolder();
  }

  public boolean is(Fluid fluid) {
    return getFluid() == fluid;
  }

  public boolean is(TagKey<Fluid> tag) {
    return getFluidHolder().is(tag);
  }

  /** Gets the name to display, takes the components into account */
  public Component getHoverName() {
    return FluidVariantAttributes.getName(toVariant());
  }


  /* Amount */

  /** Gets the amount in millibuckets */
  public int getAmount() {
    return isEmpty() ? 0 : amount;
  }

  public void setAmount(int amount) {
    if (this == EMPTY) {
      throw new IllegalStateException("Cannot change the amount of the empty fluid stack");
    }
    this.amount = amount;
  }

  public void grow(int amount) {
    setAmount(this.amount + amount);
  }

  public void shrink(int amount) {
    setAmount(this.amount - amount);
  }

  /** Reduces the amount to the given limit if it is larger */
  public void limitSize(int limit) {
    if (!isEmpty() && amount > limit) {
      setAmount(limit);
    }
  }

  /** Removes up to the given amount and returns it as a new stack */
  public FluidStack split(int amount) {
    int removed = Math.min(amount, getAmount());
    FluidStack result = copyWithAmount(removed);
    if (removed > 0) {
      shrink(removed);
    }
    return result;
  }

  public FluidStack copy() {
    return copyWithAmount(getAmount());
  }

  public FluidStack copyWithAmount(int amount) {
    return isEmpty() || amount <= 0 ? EMPTY : new FluidStack(fluid, amount, components.copy());
  }


  /* Components */

  @Override
  public DataComponentMap getComponents() {
    return isEmpty() ? DataComponentMap.EMPTY : components;
  }

  /** Gets the changes to the components, all of them as fluids have no default components */
  public DataComponentPatch getComponentsPatch() {
    return isEmpty() ? DataComponentPatch.EMPTY : components.asPatch();
  }

  /** Checks if the stack has no components */
  public boolean isComponentsPatchEmpty() {
    return getComponentsPatch().isEmpty();
  }

  @Nullable
  //? if >=1.21.5
  /*@SuppressWarnings("unchecked")*/
  public <T> T set(DataComponentType<? super T> type, @Nullable T value) {
    if (this == EMPTY) {
      throw new IllegalStateException("Cannot change the components of the empty fluid stack");
    }
    return components.set(/*? if >=1.21.5 {*//*(DataComponentType<T>) *//*?}*/type, value);
  }

  @Nullable
  public <T> T remove(DataComponentType<? extends T> type) {
    return isEmpty() ? null : components.remove(type);
  }

  public void applyComponents(DataComponentPatch patch) {
    if (this == EMPTY) {
      throw new IllegalStateException("Cannot change the components of the empty fluid stack");
    }
    components.applyPatch(patch);
  }


  /* Comparison */

  public static boolean isSameFluid(FluidStack first, FluidStack second) {
    return first.is(second.getFluid());
  }

  public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
    return isSameFluid(first, second) && (first.isEmpty() || Objects.equals(first.components, second.components));
  }

  /** Checks if the fluid, components and amount are equal */
  public static boolean matches(FluidStack first, FluidStack second) {
    return first == second || first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
  }

  /** Hashes the fluid and the components, consistent with {@link #isSameFluidSameComponents(FluidStack, FluidStack)} */
  public static int hashFluidAndComponents(FluidStack stack) {
    return 31 * stack.getFluid().hashCode() + stack.getComponents().hashCode();
  }

  @Override
  public String toString() {
    return getAmount() + " mB " + BuiltInRegistries.FLUID.getKey(getFluid());
  }


  /* NBT */

  /** Writes the stack, throws if empty */
  public Tag save(HolderLookup.Provider registries) {
    //? if >=1.20.5 {
    return CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), requireNonEmpty(this)).getOrThrow();
    //?} else {
    /*return net.minecraft.Util.getOrThrow(CODEC.encodeStart(net.minecraft.resources.RegistryOps.create(NbtOps.INSTANCE, registries), requireNonEmpty(this)), IllegalStateException::new);
    *///?}
  }

  /** Writes the stack, an empty compound if empty */
  public Tag saveOptional(HolderLookup.Provider registries) {
    return isEmpty() ? new CompoundTag() : save(registries);
  }

  /** Reads a stack, logging and returning nothing if it is not valid */
  public static Optional<FluidStack> parse(HolderLookup.Provider registries, Tag tag) {
    //? if >=1.20.5 {
    return CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag)
                .resultOrPartial(error -> Mantle.logger.error("Tried to load invalid fluid: '{}'", error));
    //?} else {
    /*return CODEC.parse(net.minecraft.resources.RegistryOps.create(NbtOps.INSTANCE, registries), tag)
                .resultOrPartial(error -> Mantle.logger.error("Tried to load invalid fluid: '{}'", error));
    *///?}
  }

  /** Reads a stack, empty if the compound is empty or not valid */
  public static FluidStack parseOptional(HolderLookup.Provider registries, CompoundTag tag) {
    return tag.isEmpty() ? EMPTY : parse(registries, tag).orElse(EMPTY);
  }
}
