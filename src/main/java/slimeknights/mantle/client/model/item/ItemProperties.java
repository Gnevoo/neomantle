package slimeknights.mantle.client.model.item;

//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/^* Properties available for the overrides of the models that use {@link OverridesItemModel} ^/
public final class ItemProperties {
  private static final Map<Item,Map<ResourceLocation,ItemPropertyFunction>> PROPERTIES = new ConcurrentHashMap<>();

  private ItemProperties() {}

  /^* Adds a property to an item, call from the client initializer ^/
  public static void register(Item item, ResourceLocation id, ItemPropertyFunction function) {
    PROPERTIES.computeIfAbsent(item, key -> new ConcurrentHashMap<>()).put(id, function);
  }

  /^* Gets a property of an item, null if it does not have it ^/
  @Nullable
  public static ItemPropertyFunction getProperty(Item item, ResourceLocation id) {
    return PROPERTIES.getOrDefault(item, Map.of()).get(id);
  }
}
*///?}
