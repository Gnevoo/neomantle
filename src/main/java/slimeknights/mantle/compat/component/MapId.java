package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.StreamCodec;

// Minimal 1.20.5+ MapId compatibility record.
public record MapId(int id) {
  public static final Codec<MapId> CODEC = Codec.INT.xmap(MapId::new, MapId::id);
  public static final StreamCodec<ByteBuf, MapId> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(MapId::new, MapId::id);

  public String key() {
    return "map_" + id;
  }
}
*///?}
