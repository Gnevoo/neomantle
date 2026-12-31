package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

// Interface injected into ItemStack for <1.20.5 via mixin and Loom interface injection.
public interface ItemStackComponentHolder extends DataComponentHolder {
  @Override
  default DataComponentMap getComponents() {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty()) {
      return DataComponentMap.EMPTY;
    }
    DataComponentMap defaults = self.getItem().components();
    DataComponentPatch patch = getComponentsPatch();
    return patch.isEmpty() ? defaults : PatchedDataComponentMap.fromPatch(defaults, patch);
  }

  default DataComponentPatch getComponentsPatch() {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty() || !self.hasTag()) {
      return DataComponentPatch.EMPTY;
    }
    DataComponentRegistry.ensureInitialized();
    DataComponentPatch.Builder builder = DataComponentPatch.builder();
    for (DataComponentType<?> type : DataComponentRegistry.REGISTRY) {
      if (type.isPresentInStack(self)) {
        addPresent(builder, type, self);
      }
    }
    return builder.build();
  }

  private static <T> void addPresent(DataComponentPatch.Builder builder, DataComponentType<T> type, ItemStack stack) {
    T value = type.readFromStack(stack);
    if (value != null) {
      builder.set(type, value);
    }
  }

  default boolean isComponentsPatchEmpty() {
    return getComponentsPatch().isEmpty();
  }

  @Nullable
  @Override
  default <T> T get(DataComponentType<? extends T> type) {
    ItemStack self = (ItemStack) (Object) this;
    return self.isEmpty() ? null : type.readFromStack(self);
  }

  @Override
  default <T> T getOrDefault(DataComponentType<? extends T> type, T defaultValue) {
    T value = get(type);
    return value != null ? value : defaultValue;
  }

  @Override
  default boolean has(DataComponentType<?> type) {
    return get(type) != null;
  }

  @SuppressWarnings("unchecked")
  @Nullable
  default <T> T set(DataComponentType<? super T> type, @Nullable T value) {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty()) {
      return null;
    }
    DataComponentType<T> raw = (DataComponentType<T>) type;
    T previous = raw.readFromStack(self);
    raw.writeToStack(self, value);
    return previous;
  }

  @Nullable
  default <T> T remove(DataComponentType<? extends T> type) {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty()) {
      return null;
    }
    T previous = type.readFromStack(self);
    type.writeToStack(self, null);
    return previous;
  }

  @Nullable
  default <T, U> T update(DataComponentType<T> type, T defaultValue, U updateValue, BiFunction<T, U, T> updater) {
    return set(type, updater.apply(getOrDefault(type, defaultValue), updateValue));
  }

  @Nullable
  default <T> T update(DataComponentType<T> type, T defaultValue, UnaryOperator<T> updater) {
    return set(type, updater.apply(getOrDefault(type, defaultValue)));
  }

  @SuppressWarnings("unchecked")
  default void applyComponents(DataComponentPatch patch) {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty() || patch.isEmpty()) {
      return;
    }
    for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
      DataComponentType<Object> type = (DataComponentType<Object>) entry.getKey();
      Optional<?> value = entry.getValue();
      if (value.isPresent()) {
        type.writeToStack(self, value.get());
      } else {
        type.writeToStack(self, null);
      }
    }
  }

  @SuppressWarnings("unchecked")
  default void applyComponents(DataComponentMap components) {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty() || components.isEmpty()) {
      return;
    }
    for (TypedDataComponent<?> comp : components) {
      ((DataComponentType<Object>) comp.type()).writeToStack(self, comp.value());
    }
  }

  default void applyComponentsAndValidate(DataComponentPatch patch) {
    applyComponents(patch);
  }

  @SuppressWarnings("unchecked")
  default void copyFrom(DataComponentType<?> type, DataComponentHolder source) {
    DataComponentType<Object> raw = (DataComponentType<Object>) type;
    set(raw, source.get(raw));
  }

  default DataComponentMap getPrototype() {
    ItemStack self = (ItemStack) (Object) this;
    return self.isEmpty() ? DataComponentMap.EMPTY : self.getItem().components();
  }

  default ItemEnchantments getEnchantments() {
    return getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
  }

  default void forEachModifier(net.minecraft.world.entity.EquipmentSlot slot, java.util.function.BiConsumer<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> consumer) {
    ItemAttributeModifiers mods = getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
    if (!mods.modifiers().isEmpty()) {
      mods.forEach(slot, consumer);
    }
  }

  default net.minecraft.nbt.Tag save(net.minecraft.core.HolderLookup.Provider registries) {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty()) {
      throw new IllegalStateException("Cannot encode empty ItemStack");
    }
    return self.save(new net.minecraft.nbt.CompoundTag());
  }

  default net.minecraft.nbt.Tag save(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.Tag prefix) {
    return ((ItemStack) (Object) this).save((net.minecraft.nbt.CompoundTag) prefix);
  }

  default net.minecraft.nbt.Tag saveOptional(net.minecraft.core.HolderLookup.Provider registries) {
    ItemStack self = (ItemStack) (Object) this;
    return self.isEmpty() ? new net.minecraft.nbt.CompoundTag() : self.save(new net.minecraft.nbt.CompoundTag());
  }

  default boolean canPlaceOnBlockInAdventureMode(net.minecraft.world.level.block.state.pattern.BlockInWorld block) {
    return ((ItemStack) (Object) this).hasAdventureModePlaceTagForBlock(/^? if <1.18.2 {^//^net.minecraft.tags.SerializationTags.getInstance()^//^?} else {^/net.minecraft.core.registries.BuiltInRegistries.BLOCK/^?}^/, block);
  }

  default void hurtAndBreak(int amount, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.EquipmentSlot slot) {
    ((ItemStack) (Object) this).hurtAndBreak(amount, entity, e -> e.broadcastBreakEvent(slot));
  }
}
*///?}
