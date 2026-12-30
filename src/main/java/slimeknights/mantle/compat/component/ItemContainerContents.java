package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.CompatStreamCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.List;
import java.util.stream.Stream;

// Minimal 1.20.5+ ItemContainerContents compatibility class.
public final class ItemContainerContents {
  public static final ItemContainerContents EMPTY = new ItemContainerContents(List.of());
  public static final Codec<ItemContainerContents> CODEC = ItemStack.CODEC.listOf().xmap(ItemContainerContents::fromItems, c -> c.items);
  public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> STREAM_CODEC =
    CompatStreamCodecs.OPTIONAL_ITEM_STACK.apply(ByteBufCodecs.list()).map(ItemContainerContents::fromItems, c -> c.items);

  private final List<ItemStack> items;

  private ItemContainerContents(List<ItemStack> items) {
    this.items = items;
  }

  public static ItemContainerContents fromItems(List<ItemStack> items) {
    boolean any = false;
    for (ItemStack stack : items) {
      if (!stack.isEmpty()) {
        any = true;
        break;
      }
    }
    return any ? new ItemContainerContents(items.stream().map(ItemStack::copy).toList()) : EMPTY;
  }

  public Iterable<ItemStack> nonEmptyItems() {
    return () -> nonEmptyStream().iterator();
  }

  public Stream<ItemStack> nonEmptyStream() {
    return items.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy);
  }

  public Stream<ItemStack> stream() {
    return items.stream().map(ItemStack::copy);
  }

  public List<ItemStack> items() {
    return items;
  }
}
*///?}
