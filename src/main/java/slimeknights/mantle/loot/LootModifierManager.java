package slimeknights.mantle.loot;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.util.JsonHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads {@link LootModifier} definitions from {@code data/<namespace>/mantle/loot_modifiers/<name>.json}
 * and applies them in deterministic ID order to loot rolls.
 */
public class LootModifierManager extends SimpleJsonResourceReloadListener {
  /** Datapack folder containing loot modifier JSON files. Other mods load their own format from {@code loot_modifiers} */
  public static final String FOLDER = "mantle/loot_modifiers";

  /** Loaded modifiers, sorted by ID */
  private static volatile Map<ResourceLocation,LootModifier> modifiers = Map.of();

  private final HolderLookup.Provider registries;

  public LootModifierManager(HolderLookup.Provider registries) {
    super(JsonHelper.DEFAULT_GSON, FOLDER);
    this.registries = registries;
  }

  /** Registers the loot modifier reload listener */
  public static void init() {
    ReloadListeners.data(Mantle.getResource(FOLDER), LootModifierManager::new);
  }

  /** Returns true if at least one loot modifier is currently loaded */
  public static boolean hasModifiers() {
    return !modifiers.isEmpty();
  }

  /** {@return IDs of all loaded loot modifiers, in the order they are applied} */
  public static Set<ResourceLocation> getIds() {
    return modifiers.keySet();
  }

  /** Applies all loaded loot modifiers to the given loot list */
  public static ObjectArrayList<ItemStack> modify(ObjectArrayList<ItemStack> loot, LootContext context) {
    for (LootModifier modifier : modifiers.values()) {
      loot = modifier.apply(loot, context);
    }
    return loot;
  }

  @Override
  protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager, ProfilerFiller profiler) {
    //? if >=1.20.5 {
    RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
    //?} else {
    /*RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
    *///?}
    List<Map.Entry<ResourceLocation, JsonElement>> sorted = new ArrayList<>(objects.entrySet());
    sorted.sort(Map.Entry.comparingByKey());

    Map<ResourceLocation,LootModifier> loaded = new LinkedHashMap<>();
    for (Map.Entry<ResourceLocation, JsonElement> entry : sorted) {
      ResourceLocation id = entry.getKey();
      //? if >=1.20.5 {
      LootModifier.CODEC.parse(ops, entry.getValue())
        .ifSuccess(modifier -> loaded.put(id, modifier))
        .ifError(error -> Mantle.logger.error("Couldn't parse loot modifier {}: {}", id, error.message()));
      //?} else {
      /*com.mojang.serialization.DataResult<LootModifier> result = LootModifier.CODEC.parse(ops, entry.getValue());
      result.result().ifPresent(modifier -> loaded.put(id, modifier));
      result.error().ifPresent(error -> Mantle.logger.error("Couldn't parse loot modifier {}: {}", id, error.message()));
      *///?}
    }
    modifiers = Collections.unmodifiableMap(loaded);
  }
}
