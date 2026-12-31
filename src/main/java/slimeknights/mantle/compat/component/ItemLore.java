package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.ArrayList;
import java.util.List;

// Minimal 1.20.5+ ItemLore compatibility record.
public record ItemLore(List<Component> lines, List<Component> styledLines) {
  public static final ItemLore EMPTY = new ItemLore(List.of());
  private static final Style LORE_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE).withItalic(true);

  public static final Codec<ItemLore> CODEC = ComponentSerialization.CODEC.listOf().xmap(ItemLore::new, ItemLore::lines);
  public static final StreamCodec<RegistryFriendlyByteBuf, ItemLore> STREAM_CODEC =
    ByteBufCodecs.fromCodecWithRegistries(ComponentSerialization.CODEC).apply(ByteBufCodecs.list()).map(ItemLore::new, ItemLore::lines);

  public ItemLore(List<Component> lines) {
    this(List.copyOf(lines), lines.stream().map(line -> (Component) ComponentUtils.mergeStyles(line.copy(), LORE_STYLE)).toList());
  }

  public ItemLore withLineAdded(Component line) {
    List<Component> list = new ArrayList<>(lines.size() + 1);
    list.addAll(lines);
    list.add(line);
    return new ItemLore(list);
  }
}
*///?}
