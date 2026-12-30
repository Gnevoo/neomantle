package slimeknights.mantle.loot;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.data.GenericDataProvider;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Data generator for {@link LootModifier}, which {@link LootModifierManager} loads */
public abstract class AbstractLootModifierProvider extends GenericDataProvider {
  private final CompletableFuture<HolderLookup.Provider> registries;
  private final String domain;
  private final Map<ResourceLocation,LootModifier> modifiers = new LinkedHashMap<>();

  public AbstractLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String domain) {
    super(output, Target.DATA_PACK, LootModifierManager.FOLDER);
    this.registries = registries;
    this.domain = domain;
  }

  /** Method to add all modifiers using {@link #add(String, LootModifier)} */
  protected abstract void addModifiers(HolderLookup.Provider registries);

  /** Adds a modifier in the domain of the provider */
  protected void add(String name, LootModifier modifier) {
    if (modifiers.putIfAbsent(ResourceLocation.fromNamespaceAndPath(domain, name), modifier) != null) {
      throw new IllegalArgumentException("Duplicate loot modifier " + domain + ':' + name);
    }
  }

  @Override
  public CompletableFuture<?> run(CachedOutput output) {
    return registries.thenCompose(registries -> {
      modifiers.clear();
      addModifiers(registries);
      //? if >=1.20.5 {
      RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
      return allOf(modifiers.entrySet().stream().map(entry -> saveJson(
        output, entry.getKey(), LootModifier.CODEC.encodeStart(ops, entry.getValue()).getOrThrow(IllegalStateException::new))));
      //?} else {
      /*RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
      return allOf(modifiers.entrySet().stream().map(entry -> saveJson(
        output, entry.getKey(), net.minecraft.Util.getOrThrow(LootModifier.CODEC.encodeStart(ops, entry.getValue()), IllegalStateException::new))));
      *///?}
    });
  }
}
