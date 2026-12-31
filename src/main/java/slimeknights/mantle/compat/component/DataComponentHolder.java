package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import javax.annotation.Nullable;

// Minimal 1.20.5+ DataComponentHolder compatibility interface.
public interface DataComponentHolder {
  DataComponentMap getComponents();

  @Nullable
  default <T> T get(DataComponentType<? extends T> type) {
    return getComponents().get(type);
  }

  default <T> T getOrDefault(DataComponentType<? extends T> type, T defaultValue) {
    return getComponents().getOrDefault(type, defaultValue);
  }

  default boolean has(DataComponentType<?> type) {
    return getComponents().has(type);
  }
}
*///?}
