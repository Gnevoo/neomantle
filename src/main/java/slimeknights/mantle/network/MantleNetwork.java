package slimeknights.mantle.network;

import slimeknights.mantle.config.ConfigSyncPacket;
import slimeknights.mantle.fluid.transfer.FluidContainerTransferPacket;
import slimeknights.mantle.network.packet.DropLecternBookPacket;
import slimeknights.mantle.network.packet.OpenLecternBookPacket;
import slimeknights.mantle.network.packet.OpenNamedBookPacket;
import slimeknights.mantle.network.packet.SwingArmPacket;
import slimeknights.mantle.network.packet.UpdateHeldPagePacket;
import slimeknights.mantle.network.packet.UpdateInventoryPagePacket;
import slimeknights.mantle.network.packet.UpdateLecternPagePacket;

public class MantleNetwork {
  /** Network instance */
  public static final NetworkWrapper INSTANCE = new NetworkWrapper();

  /** Registers the packets of Mantle, call it from the mod initializer */
  public static void registerPackets() {
    INSTANCE.registerToClient(OpenLecternBookPacket.TYPE, OpenLecternBookPacket::new);
    INSTANCE.registerToServer(UpdateHeldPagePacket.TYPE, UpdateHeldPagePacket::new);
    INSTANCE.registerToServer(UpdateInventoryPagePacket.TYPE, UpdateInventoryPagePacket::new);
    INSTANCE.registerToServer(UpdateLecternPagePacket.TYPE, UpdateLecternPagePacket::new);
    INSTANCE.registerToServer(DropLecternBookPacket.TYPE, DropLecternBookPacket::new);
    INSTANCE.registerToClient(SwingArmPacket.TYPE, SwingArmPacket::new);
    INSTANCE.registerToClient(OpenNamedBookPacket.TYPE, OpenNamedBookPacket::new);
    INSTANCE.registerToClient(ConfigSyncPacket.TYPE, ConfigSyncPacket::new);
    INSTANCE.registerToClient(FluidContainerTransferPacket.TYPE, FluidContainerTransferPacket::new);
  }
}
