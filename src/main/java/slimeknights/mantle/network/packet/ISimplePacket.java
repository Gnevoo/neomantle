package slimeknights.mantle.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.function.Function;

/** Packet that knows how to write and handle itself, used by {@link slimeknights.mantle.network.NetworkWrapper} */
public interface ISimplePacket extends CustomPacketPayload {
  /** Writes the packet to the buffer */
  void encode(FriendlyByteBuf buf);

  /**
   * Handles the packet once received. Runs on the main thread of the receiving side.
   * @param player  The sender when received by the server, the local player when received by the client
   */
  void handle(Player player);

  /** Creates a codec from the packet's encode method and a decoder, typically the buffer constructor */
  static <MSG extends ISimplePacket> StreamCodec<RegistryFriendlyByteBuf,MSG> codec(Function<FriendlyByteBuf,MSG> decoder) {
    //? if >=1.20.5 {
    return CustomPacketPayload.codec(ISimplePacket::encode, decoder::apply);
    //?} else {
    /*return StreamCodec.ofMember(ISimplePacket::encode, decoder::apply);
    *///?}
  }

  //? if <1.20.5 {
  /*record Type<T extends CustomPacketPayload>(net.minecraft.resources.ResourceLocation id) {}

  Type<? extends CustomPacketPayload> type();

  @Override
  default void write(FriendlyByteBuf buf) {
    encode(buf);
  }

  @Override
  default net.minecraft.resources.ResourceLocation id() {
    return type().id();
  }
  *///?}
}
