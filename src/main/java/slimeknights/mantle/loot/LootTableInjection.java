package slimeknights.mantle.loot;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Record holding a list of entries to inject into the given loot table
 */
public record LootTableInjection(ResourceLocation name, List<LootPoolInjection> pools) {
  public static final RecordLoadable<LootTableInjection> LOADABLE = RecordLoadable.create(
    Loadables.RESOURCE_LOCATION.requiredField("name", LootTableInjection::name),
    LootPoolInjection.LOADABLE.list(1).requiredField("pools", LootTableInjection::pools),
    LootTableInjection::new);

  /**
   * Record holding a list of entries to inject into the given pool
   */
  public record LootPoolInjection(String name, LootPoolEntryContainer[] entries) {
    public static final RecordLoadable<LootPoolInjection> LOADABLE = RecordLoadable.create(
      StringLoadable.NON_EMPTY.requiredField("name", LootPoolInjection::name),
      Loadables.LOOT_ENTRY.list(1).requiredField("entries", pool -> List.of(pool.entries)),
      LootPoolInjection::new);

    public LootPoolInjection(String name, List<LootPoolEntryContainer> entries) {
      this(name, entries.toArray(new LootPoolEntryContainer[0]));
    }

    /** Injects this into the given loot table's matching pool */
    public void inject(LootTable table, ResourceLocation tableId) {
      LootPool pool = findPool(table, name);
      if (pool != null) {
        //? if >=1.20.2 {
        // LootPool.entries may be immutable; rebuild it as a mutable list with the injected entries appended.
        List<LootPoolEntryContainer> merged = new ArrayList<>(pool.entries);
        Collections.addAll(merged, entries);
        pool.entries = merged;
        //?} else {
        /*LootPoolEntryContainer[] merged = new LootPoolEntryContainer[pool.entries.length + entries.length];
        System.arraycopy(pool.entries, 0, merged, 0, pool.entries.length);
        System.arraycopy(entries, 0, merged, pool.entries.length, entries.length);
        pool.entries = merged;
        *///?}
      } else {
        Mantle.logger.warn("Failed to inject loot into {} pool {}", tableId, name);
      }
    }

    /** Looks up a pool by positional name ({@code "main"} or {@code "pool<index>"}) */
    @Nullable
    private static LootPool findPool(LootTable table, String name) {
      // pools have no names, so match by index: "main" is the first and "pool<N>" the rest
      int index;
      if ("main".equals(name)) {
        index = 0;
      } else if (name.startsWith("pool")) {
        try {
          index = Integer.parseInt(name.substring(4));
        } catch (NumberFormatException ignored) {
          return null;
        }
      } else {
        return null;
      }
      //? if >=1.20.2 {
      List<LootPool> pools = table.pools;
      return index >= 0 && index < pools.size() ? pools.get(index) : null;
      //?} else {
      /*LootPool[] pools = table.pools;
      return index >= 0 && index < pools.length ? pools[index] : null;
      *///?}
    }
  }

  /** Builder instance for a loot table injection */
  public static class Builder {
    private final Map<String, List<LootPoolEntryContainer>> pools = new LinkedHashMap<>();

    /** Inserts the given entries into the pool */
    @CanIgnoreReturnValue
    public Builder addToPool(String name, LootPoolEntryContainer... entries) {
      Collections.addAll(pools.computeIfAbsent(name, n -> new ArrayList<>()), entries);
      return this;
    }

    /** Inserts the given entries into the pool */
    @CanIgnoreReturnValue
    public Builder addToPool(LootPoolInjection injection) {
      return addToPool(injection.name, injection.entries);
    }

    /** Builds the list of injections */
    public LootTableInjection build(ResourceLocation name) {
      return new LootTableInjection(name, pools.entrySet().stream().map(entry -> new LootPoolInjection(entry.getKey(), List.copyOf(entry.getValue()))).toList());
    }
  }
}
