package slimeknights.mantle.data.listener;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import slimeknights.mantle.network.NetworkWrapper;
import slimeknights.mantle.network.packet.ISimplePacket;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;

/** Registers objects that load from data packs or resource packs */
public final class ReloadListeners {
  private ReloadListeners() {}

  /** Registers a listener for data packs */
  public static void data(ResourceLocation id, PreparableReloadListener listener) {
    data(id, registries -> listener);
  }

  /** Registers a listener for data packs that needs the registries, the function runs on every reload */
  public static void data(ResourceLocation id, Function<HolderLookup.Provider,PreparableReloadListener> listener) {
    //? if >=1.21 {
    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(id, registries -> new Identified(id, listener.apply(registries)));
    //?} else {
    /*ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new WithRegistries(id, listener));
    *///?}
  }

  /** Registers a listener for resource packs, call only on the client */
  public static void resources(ResourceLocation id, PreparableReloadListener listener) {
    ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new Identified(id, listener));
  }

  /**
   * Sends a packet to each player when it joins and after each data pack reload.
   * Skips the owner of an integrated server, as client and server share the same objects there.
   */
  public static void sync(NetworkWrapper network, Supplier<? extends ISimplePacket> packet) {
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
      if (!player.connection.connection.isMemoryConnection()) {
        network.sendTo(packet.get(), player);
      }
    });
  }

  //? if <1.21 {
  /*/^* Registries of the data pack reload in progress ^/
  @javax.annotation.Nullable
  private static volatile HolderLookup.Provider reloadRegistries;

  /^* Called when a data pack reload starts ^/
  public static void startReload(HolderLookup.Provider registries) {
    reloadRegistries = registries;
  }

  /^* Creates the listener on every reload, once the registries are known ^/
  private record WithRegistries(ResourceLocation id, Function<HolderLookup.Provider,PreparableReloadListener> factory) implements IdentifiableResourceReloadListener {
    @Override
    public ResourceLocation getFabricId() {
      return id;
    }

    @Override
    public String getName() {
      return id.toString();
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepareProfiler, ProfilerFiller applyProfiler, Executor prepareExecutor, Executor applyExecutor) {
      return factory.apply(reloadRegistries).reload(barrier, manager, prepareProfiler, applyProfiler, prepareExecutor, applyExecutor);
    }
  }
  *///?}

  /** Gives a listener the ID that Fabric needs to sort them */
  private record Identified(ResourceLocation id, PreparableReloadListener listener) implements IdentifiableResourceReloadListener {
    @Override
    public ResourceLocation getFabricId() {
      return id;
    }

    @Override
    public String getName() {
      return listener.getName();
    }

    @Override
    public CompletableFuture<Void> reload(/*? if >=1.21.9 {*//*SharedState sharedState, Executor prepareExecutor, PreparationBarrier barrier, Executor applyExecutor*//*?} else {*/PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepareProfiler, ProfilerFiller applyProfiler, Executor prepareExecutor, Executor applyExecutor/*?}*/) {
      //? if >=1.21.9 {
      /*return listener.reload(sharedState, prepareExecutor, barrier, applyExecutor);
      *///?} else {
      return listener.reload(barrier, manager, prepareProfiler, applyProfiler, prepareExecutor, applyExecutor);
      //?}
    }
  }
}
