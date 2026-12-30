package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import net.minecraft.world.item.Item;

// Interface injected into Item for <1.20.5 via mixin and Loom interface injection.
public interface ItemComponentHolder {
  default DataComponentMap components() {
    Item self = (Item) (Object) this;
    DataComponentRegistry.ensureInitialized();
    DataComponentMap.Builder builder = DataComponentMap.builder();
    for (DataComponentType<?> type : DataComponentRegistry.REGISTRY) {
      addDefault(builder, type, self);
    }
    return builder.build();
  }

  private static <T> void addDefault(DataComponentMap.Builder builder, DataComponentType<T> type, Item item) {
    T val = type.defaultForItem(item);
    if (val != null) {
      builder.set(type, val);
    }
  }

  default int getDefaultMaxStackSize() {
    return ((Item) (Object) this).getMaxStackSize();
  }
}
*///?}
