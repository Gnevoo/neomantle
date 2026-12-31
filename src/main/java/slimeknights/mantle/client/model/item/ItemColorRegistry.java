package slimeknights.mantle.client.model.item;

//? if >=1.21.4 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/^* Tints of the items that use {@link OverridesItemModel} ^/
public final class ItemColorRegistry {
  private static final Map<Item,ItemColor> COLORS = new ConcurrentHashMap<>();

  private ItemColorRegistry() {}

  /^* Sets the tint of the items, call from the client initializer ^/
  public static void register(ItemColor color, ItemLike... items) {
    for (ItemLike item : items) {
      COLORS.put(item.asItem(), color);
    }
  }

  /^* Gets the tint of the item, null if it has none ^/
  @Nullable
  public static ItemColor get(ItemLike item) {
    return COLORS.get(item.asItem());
  }
}
*///?}
