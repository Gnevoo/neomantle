package slimeknights.mantle.compat.event;

//? if <1.18.2 {
/*import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;

// Events that Fabric has since 1.18, called by the mixins of the package compat
public final class CommonLifecycleEvents {
  private CommonLifecycleEvents() {}

  // The registries have new tags, on the server and on the client
  public static final Event<TagsLoaded> TAGS_LOADED = EventFactory.createArrayBacked(TagsLoaded.class, listeners -> (registries, client) -> {
    for (TagsLoaded listener : listeners) {
      listener.onTagsLoaded(registries, client);
    }
  });

  // A player joined or the data packs were loaded again. The packets go before the recipes and the tags
  public static final Event<SyncDataPackContents> SYNC_DATA_PACK_CONTENTS = EventFactory.createArrayBacked(SyncDataPackContents.class, listeners -> (player, joined) -> {
    for (SyncDataPackContents listener : listeners) {
      listener.onSyncDataPackContents(player, joined);
    }
  });

  @FunctionalInterface
  public interface TagsLoaded {
    void onTagsLoaded(net.minecraft.core.RegistryAccess registries, boolean client);
  }

  @FunctionalInterface
  public interface SyncDataPackContents {
    void onSyncDataPackContents(ServerPlayer player, boolean joined);
  }
}
*///?}
