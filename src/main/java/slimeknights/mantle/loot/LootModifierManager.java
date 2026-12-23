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
import java.util.List;
import java.util.Map;

/**
 * Loads {@link LootModifier} definitions from {@code data/<namespace>/loot_modifiers/<name>.json}
 * and applies them in deterministic ID order to loot rolls.
 */
public class LootModifierManager extends SimpleJsonResourceReloadListener {
  /** Datapack folder containing loot modifier JSON files */
  public static final String FOLDER = "loot_modifiers";

  private static volatile List<LootModifier> modifiers = List.of();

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

  /** Applies all loaded loot modifiers to the given loot list */
  public static ObjectArrayList<ItemStack> modify(ObjectArrayList<ItemStack> loot, LootContext context) {
    List<LootModifier> active = modifiers;
    for (LootModifier modifier : active) {
      loot = modifier.apply(loot, context);
    }
    return loot;
  }

  @Override
  protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager, ProfilerFiller profiler) {
    RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
    List<Map.Entry<ResourceLocation, JsonElement>> sorted = new ArrayList<>(objects.entrySet());
    sorted.sort(Map.Entry.comparingByKey());

    List<LootModifier> loaded = new ArrayList<>(sorted.size());
    for (Map.Entry<ResourceLocation, JsonElement> entry : sorted) {
      ResourceLocation id = entry.getKey();
      LootModifier.CODEC.parse(ops, entry.getValue())
        .ifSuccess(loaded::add)
        .ifError(error -> Mantle.logger.error("Couldn't parse loot modifier {}: {}", id, error.message()));
    }
    modifiers = List.copyOf(loaded);
  }
}
