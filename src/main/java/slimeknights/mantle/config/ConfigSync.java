package slimeknights.mantle.config;

import com.google.gson.JsonObject;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.network.MantleNetwork;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Sends the configs of {@link ConfigFile.Side#SERVER} to the players */
public final class ConfigSync {
  private static final Map<String,ConfigFile> SYNCED = new ConcurrentHashMap<>();

  private ConfigSync() {}

  static void add(ConfigFile config) {
    if (SYNCED.putIfAbsent(config.getName(), config) != null) {
      throw new IllegalArgumentException("Duplicate config " + config.getName());
    }
  }

  /** Called when the mod loads to send the configs to players that join */
  public static void init() {
    ReloadListeners.sync(MantleNetwork.INSTANCE, ConfigSync::createPacket);
  }

  private static ConfigSyncPacket createPacket() {
    JsonObject json = new JsonObject();
    getConfigs().forEach(config -> json.add(config.getName(), config.toNetwork()));
    return new ConfigSyncPacket(json);
  }

  private static Collection<ConfigFile> getConfigs() {
    return SYNCED.values();
  }

  /** Applies the configs of the server on the client */
  static void apply(JsonObject json) {
    getConfigs().forEach(config -> {
      if (json.get(config.getName()) instanceof JsonObject values) {
        config.setRemote(values);
      }
    });
  }

  /** Called on the client when leaving a server to use the local configs again */
  public static void clear() {
    getConfigs().forEach(ConfigFile::clearRemote);
  }
}
