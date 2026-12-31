package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.StreamCodec;

// Minimal 1.20.5+ Unbreakable compatibility record.
public record Unbreakable(boolean showInTooltip) {
  public static final Unbreakable INSTANCE = new Unbreakable(true);
  public static final Codec<Unbreakable> CODEC = RecordCodecBuilder.create(instance -> instance.group(
    Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(Unbreakable::showInTooltip)
  ).apply(instance, Unbreakable::new));
  public static final StreamCodec<ByteBuf, Unbreakable> STREAM_CODEC =
    ByteBufCodecs.BOOL.map(Unbreakable::new, Unbreakable::showInTooltip);
}
*///?}
