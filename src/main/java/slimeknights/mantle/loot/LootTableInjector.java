package slimeknights.mantle.loot;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
//? if >=1.20.2
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootTable;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.loot.LootTableInjection.LootPoolInjection;
import slimeknights.mantle.util.JsonHelper;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Loads loot table injection definitions from {@code data/<namespace>/mantle/loot_injectors/*.json}
 * and injects their entries into the loaded loot tables.
 */
public enum LootTableInjector {
  INSTANCE;

  /** Datapack folder for the injector */
  public static final String FOLDER = "mantle/loot_injectors";

  /** Initializes the loot table injector */
  public static void init() {
    // LootDataManagerMixin does it before that version
    //? if >=1.20.2
    LootTableEvents.ALL_LOADED.register(INSTANCE::onLootTablesLoaded);
  }

  /** Map of injections from the last reload */
  private Map<ResourceLocation, LootTableInjection> injections = Collections.emptyMap();

  //? if >=1.20.5 {
  private void onLootTablesLoaded(ResourceManager manager, Registry<LootTable> lootRegistry) {
  //?} elif <1.20 {
  /*public void onLootTablesLoaded(ResourceManager manager, net.minecraft.world.level.storage.loot.LootTables lootRegistry) {
  *///?} else {
  /*public void onLootTablesLoaded(ResourceManager manager, net.minecraft.world.level.storage.loot.LootDataManager lootRegistry) {
  *///?}
    long time = System.nanoTime();
    Map<ResourceLocation, LootTableInjection.Builder> builders = new HashMap<>();
    int loaded = 0;
    for (Entry<ResourceLocation, Resource> entry : manager.listResources(FOLDER, loc -> loc.getPath().endsWith(".json")).entrySet()) {
      try (Reader reader = entry.getValue().openAsReader()) {
        JsonObject json = GsonHelper.fromJson(JsonHelper.DEFAULT_GSON, reader, JsonObject.class);
        if (json != null) {
          if (!json.keySet().isEmpty() && conditionsMatch(json)) {
            LootTableInjection injection = LootTableInjection.LOADABLE.deserialize(json);
            LootTableInjection.Builder builder = builders.computeIfAbsent(injection.name(), id -> new LootTableInjection.Builder());
            for (LootPoolInjection pool : injection.pools()) {
              builder.addToPool(pool);
            }
            loaded++;
          }
        } else {
          Mantle.logger.error("Couldn't parse loot table injection from {} as it's null or empty", entry.getKey());
        }
      } catch (IllegalArgumentException | IOException | JsonParseException ex) {
        Mantle.logger.error("Couldn't parse loot injection from {}", entry.getKey(), ex);
      }
    }
    injections = builders.entrySet().stream().map(entry -> entry.getValue().build(entry.getKey()))
                         .collect(Collectors.toUnmodifiableMap(LootTableInjection::name, Function.identity()));

    int injected = 0;
    for (LootTableInjection injection : injections.values()) {
      //? if >=1.20.5 {
      LootTable table = lootRegistry./*? if >=1.21.2 {*//*getValue*//*?} else {*/get/*?}*/(injection.name());
      //?} elif <1.20 {
      /*LootTable table = lootRegistry.get(injection.name());
      *///?} else {
      /*LootTable table = lootRegistry.getLootTable(injection.name());
      *///?}
      if (table == null || table == LootTable.EMPTY) {
        Mantle.logger.debug("Skipping loot injection into missing table {}", injection.name());
        continue;
      }
      Mantle.logger.debug("Injecting into {} pools in the table {}", injection.pools().size(), injection.name());
      for (LootPoolInjection pool : injection.pools()) {
        pool.inject(table, injection.name());
      }
      injected++;
    }
    Mantle.logger.info("Loaded {} loot table injectors injecting into {} tables in {} ms", loaded, injected, (System.nanoTime() - time) / 1000000f);
  }

  /** Evaluates Fabric load conditions on a loot injector JSON object */
  private static boolean conditionsMatch(JsonObject json) {
    // TODO(fabric): tag conditions are not available for loot injectors
    if (!json.has(ResourceConditions.CONDITIONS_KEY)) {
      return true;
    }
    //? if >=1.20.5 {
    List<ResourceCondition> conditions = ResourceCondition.LIST_CODEC.parse(JsonOps.INSTANCE, json.get(ResourceConditions.CONDITIONS_KEY))
      .getOrThrow(JsonParseException::new);
    //?} else {
    /*List<ResourceCondition> conditions = net.minecraft.Util.getOrThrow(ResourceCondition.LIST_CODEC.parse(JsonOps.INSTANCE, json.get(ResourceConditions.CONDITIONS_KEY)),
      JsonParseException::new);
    *///?}
    return conditions.stream().allMatch(condition -> condition.test(null));
  }

  /** Gets the injection for the given loot table from the last reload, or null if none */
  @Nullable
  public LootTableInjection getInjection(ResourceLocation table) {
    return injections.get(table);
  }
}
