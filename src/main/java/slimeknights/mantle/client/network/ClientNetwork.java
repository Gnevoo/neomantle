package slimeknights.mantle.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import slimeknights.mantle.network.NetworkWrapper;
import slimeknights.mantle.network.packet.ISimplePacket;

/** Client half of {@link NetworkWrapper} */
@Environment(EnvType.CLIENT)
public final class ClientNetwork {
  private ClientNetwork() {}

  /** Starts listening to the packets the server sends to the client, call it from the client initializer */
  public static void registerReceivers(NetworkWrapper network) {
    network.getClientboundTypes().forEach(ClientNetwork::registerReceiver);
  }

  private static <MSG extends ISimplePacket> void registerReceiver(Type<MSG> type) {
    ClientPlayNetworking.registerGlobalReceiver(type, (packet, context) -> packet.handle(context.player()));
  }

  /** Sends a packet to the server */
  public static void sendToServer(CustomPacketPayload payload) {
    ClientPlayNetworking.send(payload);
  }
}
