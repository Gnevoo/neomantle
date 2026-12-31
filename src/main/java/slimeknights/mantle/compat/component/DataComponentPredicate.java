package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

// Minimal 1.20.5+ DataComponentPredicate compatibility class.
public final class DataComponentPredicate implements Predicate<DataComponentMap> {
  public static final DataComponentPredicate EMPTY = new DataComponentPredicate(List.of());

  public static final Codec<DataComponentPredicate> CODEC = DataComponentMap.CODEC.xmap(
    map -> {
      List<TypedDataComponent<?>> list = new ArrayList<>(map.size());
      map.forEach(list::add);
      return new DataComponentPredicate(list);
    },
    pred -> {
      DataComponentMap.Builder builder = DataComponentMap.builder();
      for (TypedDataComponent<?> comp : pred.expectedComponents) {
        addToBuilder(builder, comp);
      }
      return builder.build();
    }
  );

  private final List<TypedDataComponent<?>> expectedComponents;

  private DataComponentPredicate(List<TypedDataComponent<?>> expectedComponents) {
    this.expectedComponents = expectedComponents;
  }

  @SuppressWarnings("unchecked")
  private static <T> void addToBuilder(DataComponentMap.Builder builder, TypedDataComponent<T> comp) {
    builder.set(comp.type(), comp.value());
  }

  public static Builder builder() {
    return new Builder();
  }

  public static DataComponentPredicate allOf(DataComponentMap components) {
    return new DataComponentPredicate(ImmutableList.copyOf(components));
  }

  @Override
  public boolean test(DataComponentMap components) {
    for (TypedDataComponent<?> expected : expectedComponents) {
      Object actual = components.get(expected.type());
      if (!Objects.equals(expected.value(), actual)) {
        return false;
      }
    }
    return true;
  }

  public boolean test(DataComponentHolder holder) {
    return test(holder.getComponents());
  }

  public boolean test(ItemStack stack) {
    return test(stack.getComponents());
  }

  public boolean alwaysMatches() {
    return expectedComponents.isEmpty();
  }

  public DataComponentPatch asPatch() {
    DataComponentPatch.Builder builder = DataComponentPatch.builder();
    for (TypedDataComponent<?> comp : expectedComponents) {
      builder.set(comp);
    }
    return builder.build();
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof DataComponentPredicate other && expectedComponents.equals(other.expectedComponents);
  }

  @Override
  public int hashCode() {
    return expectedComponents.hashCode();
  }

  public static class Builder {
    private final List<TypedDataComponent<?>> expectedComponents = new ArrayList<>();

    Builder() {}

    public <T> Builder expect(DataComponentType<? super T> type, T value) {
      for (TypedDataComponent<?> existing : expectedComponents) {
        if (existing.type() == type) {
          throw new IllegalArgumentException("Predicate already has component of type: '" + type + "'");
        }
      }
      expectedComponents.add(TypedDataComponent.createUnchecked(type, value));
      return this;
    }

    public DataComponentPredicate build() {
      return expectedComponents.isEmpty() ? EMPTY : new DataComponentPredicate(List.copyOf(expectedComponents));
    }
  }
}
*///?}
