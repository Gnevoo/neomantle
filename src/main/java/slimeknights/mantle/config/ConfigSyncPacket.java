package slimeknights.mantle.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.network.packet.ISimplePacket;

/** Packet with the configs the server decides, see {@link ConfigSync} */
public record ConfigSyncPacket(JsonObject configs) implements ISimplePacket {
  public static final Type<ConfigSyncPacket> TYPE = new Type<>(Mantle.getResource("config_sync"));

  public ConfigSyncPacket(FriendlyByteBuf buffer) {
    this(JsonParser.parseString(buffer.readUtf()).getAsJsonObject());
  }

  @Override
  public void encode(FriendlyByteBuf buffer) {
    buffer.writeUtf(configs.toString());
  }

  @Override
  public Type<ConfigSyncPacket> type() {
    return TYPE;
  }

  @Override
  public void handle(Player player) {
    ConfigSync.apply(configs);
  }
}
