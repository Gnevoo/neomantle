package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.StreamCodec;

// Minimal 1.20.5+ DyedItemColor compatibility record.
public record DyedItemColor(int rgb, boolean showInTooltip) {
  public static final int LEATHER_COLOR = -6265536;

  private static final Codec<DyedItemColor> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
    Codec.INT.fieldOf("rgb").forGetter(DyedItemColor::rgb),
    Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(DyedItemColor::showInTooltip)
  ).apply(instance, DyedItemColor::new));

  public static final Codec<DyedItemColor> CODEC = Codec.either(Codec.INT, FULL_CODEC).xmap(
    either -> either.map(rgb -> new DyedItemColor(rgb, true), c -> c),
    c -> c.showInTooltip ? Either.left(c.rgb) : Either.right(c)
  );

  public static final StreamCodec<ByteBuf, DyedItemColor> STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.INT, DyedItemColor::rgb,
    ByteBufCodecs.BOOL, DyedItemColor::showInTooltip,
    DyedItemColor::new
  );

  public DyedItemColor(int rgb) {
    this(rgb, true);
  }

  public static int getOrDefault(ItemStack stack, int defaultColor) {
    DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
    return dyed != null ? 0xFF000000 | dyed.rgb() : defaultColor;
  }
}
*///?}
