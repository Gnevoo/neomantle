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
    //? if >=1.20.5 {
    network.getClientboundTypes().forEach(ClientNetwork::registerReceiver);
    //?} else {
    /*network.getClientboundDecoders().forEach((id, decoder) ->
      ClientPlayNetworking.registerGlobalReceiver(id, (client, handler, buf, responseSender) -> {
        ISimplePacket packet = decoder.apply(slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.wrap(buf, handler.registryAccess()));
        client.execute(() -> packet.handle(client.player));
      })
    );
    *///?}
  }

  //? if >=1.20.5 {
  private static <MSG extends ISimplePacket> void registerReceiver(Type<MSG> type) {
    ClientPlayNetworking.registerGlobalReceiver(type, (packet, context) -> packet.handle(context.player()));
  }
  //?}

  /** Sends a packet to the server */
  public static void sendToServer(CustomPacketPayload payload) {
    //? if >=1.20.5 {
    ClientPlayNetworking.send(payload);
    //?} else {
    /*net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.core.RegistryAccess access = mc.getConnection() != null
      ? mc.getConnection().registryAccess()
      : slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.defaultRegistryAccess();
    net.minecraft.network.FriendlyByteBuf buf = new slimeknights.mantle.compat.network.RegistryFriendlyByteBuf(
      net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create(), access);
    payload.write(buf);
    ClientPlayNetworking.send(payload.id(), buf);
    *///?}
  }
}
