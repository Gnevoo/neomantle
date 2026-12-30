package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.CompatStreamCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.List;

// Minimal 1.20.5+ BundleContents compatibility class.
public final class BundleContents {
  public static final BundleContents EMPTY = new BundleContents(List.of());
  public static final Codec<BundleContents> CODEC = ItemStack.CODEC.listOf().xmap(BundleContents::new, c -> c.items);
  public static final StreamCodec<RegistryFriendlyByteBuf, BundleContents> STREAM_CODEC =
    CompatStreamCodecs.ITEM_STACK.apply(ByteBufCodecs.list()).map(BundleContents::new, c -> c.items);

  private final List<ItemStack> items;

  public BundleContents(List<ItemStack> items) {
    this.items = List.copyOf(items);
  }

  public Iterable<ItemStack> items() {
    return items;
  }

  public int size() {
    return items.size();
  }

  public boolean isEmpty() {
    return items.isEmpty();
  }
}
*///?}
