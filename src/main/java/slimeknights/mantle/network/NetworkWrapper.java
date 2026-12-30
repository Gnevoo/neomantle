package slimeknights.mantle.network;

//? if >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import java.util.LinkedHashMap;
import java.util.Map;
*///?}
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import slimeknights.mantle.client.network.ClientNetwork;
import slimeknights.mantle.network.packet.ISimplePacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Registers and sends the packets of a mod.
 * Register packets from the mod initializer, then call {@link ClientNetwork#registerReceivers(NetworkWrapper)} from the client initializer.
 */
@SuppressWarnings("unused")  // API
public class NetworkWrapper {
  /** Types of the packets the server sends to the client */
  private final List<Type<? extends ISimplePacket>> clientboundTypes = new ArrayList<>();
  //? if <1.20.5 {
  /*private final Map<ResourceLocation, Function<FriendlyByteBuf, ? extends ISimplePacket>> clientboundDecoders = new LinkedHashMap<>();

  public Map<ResourceLocation, Function<FriendlyByteBuf, ? extends ISimplePacket>> getClientboundDecoders() {
    return Collections.unmodifiableMap(clientboundDecoders);
  }
  *///?}

  /** Gets the types of the packets the server sends to the client */
  public List<Type<? extends ISimplePacket>> getClientboundTypes() {
    return Collections.unmodifiableList(clientboundTypes);
  }

  /** Registers a packet sent from the server to the client */
  public <MSG extends ISimplePacket> void registerToClient(Type<MSG> type, Function<FriendlyByteBuf,MSG> decoder) {
    //? if >=1.20.5 {
    PayloadTypeRegistry.playS2C().register(type, ISimplePacket.codec(decoder));
    //?} else {
    /*clientboundDecoders.put(type.id(), decoder);
    *///?}
    clientboundTypes.add(type);
  }

  /** Registers a packet sent from the client to the server */
  public <MSG extends ISimplePacket> void registerToServer(Type<MSG> type, Function<FriendlyByteBuf,MSG> decoder) {
    //? if >=1.20.5 {
    PayloadTypeRegistry.playC2S().register(type, ISimplePacket.codec(decoder));
    ServerPlayNetworking.registerGlobalReceiver(type, (packet, context) -> packet.handle(context.player()));
    //?} else {
    /*ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, handler, buf, responseSender) -> {
      MSG packet = decoder.apply(RegistryFriendlyByteBuf.wrap(buf, server.registryAccess()));
      server.execute(() -> packet.handle(player));
    });
    *///?}
  }


  /* Sending packets */

  /** Sends a packet to the server, only call this on the client */
  public void sendToServer(CustomPacketPayload payload) {
    ClientNetwork.sendToServer(payload);
  }

  /** Sends a vanilla packet to the given entity if it is a player on the server */
  public void sendVanillaPacket(Packet<?> packet, Entity player) {
    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.connection.send(packet);
    }
  }

  /** Sends a packet to a player, does nothing on the client */
  public void sendTo(CustomPacketPayload payload, Player player) {
    if (player instanceof ServerPlayer serverPlayer) {
      sendTo(payload, serverPlayer);
    }
  }

  /** Sends a packet to a player, skipping players that cannot receive it such as fake players */
  public void sendTo(CustomPacketPayload payload, ServerPlayer player) {
    //? if >=1.20.5 {
    if (ServerPlayNetworking.canSend(player, payload.type())) {
      ServerPlayNetworking.send(player, payload);
    }
    //?} else {
    /*if (ServerPlayNetworking.canSend(player, payload.id())) {
      FriendlyByteBuf buf = new RegistryFriendlyByteBuf(PacketByteBufs.create(), player.server.registryAccess());
      payload.write(buf);
      ServerPlayNetworking.send(player, payload.id(), buf);
    }
    *///?}
  }

  /** Sends a packet to all players that have the chunk of the position loaded */
  public void sendToClientsAround(CustomPacketPayload payload, ServerLevel level, BlockPos position) {
    PlayerLookup.tracking(level, position).forEach(player -> sendTo(payload, player));
  }

  /** Sends a packet to all players tracking the entity, and to the entity itself if it is a player */
  public void sendToTrackingAndSelf(CustomPacketPayload payload, Entity entity) {
    sendToTracking(payload, entity);
    if (entity instanceof ServerPlayer player) {
      sendTo(payload, player);
    }
  }

  /** Sends a packet to all players tracking the entity */
  public void sendToTracking(CustomPacketPayload payload, Entity entity) {
    PlayerLookup.tracking(entity).stream().filter(player -> player != entity).forEach(player -> sendTo(payload, player));
  }
}
