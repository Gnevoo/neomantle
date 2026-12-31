package slimeknights.mantle.datagen.client;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
//? if <1.19.4 {
/*import com.google.gson.JsonElement;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
*///?} else {
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
//?}
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/** Adds sprite sources from Mantle */
@Internal
public class MantleSpriteSourceProvider/*? if <1.19.4 {*//* implements DataProvider*//*?} else {*/ extends FabricCodecDataProvider<List<SpriteSource>>/*?}*/ {
  /** Atlas generated, the vanilla blocks atlas */
  private static final ResourceLocation BLOCKS_ATLAS = ResourceLocation.withDefaultNamespace("blocks");

  //? if <1.19.4 {
  /*private final PackOutput.PathProvider pathProvider;
  *///?}

  public MantleSpriteSourceProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
    //? if >=1.20.3 {
    super(output, lookupProvider, PackOutput.Target.RESOURCE_PACK, "atlases", SpriteSources.FILE_CODEC);
    //?} elif <1.19.4 {
    /*this.pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "atlases");
    *///?} else {
    /*super(output, PackOutput.Target.RESOURCE_PACK, "atlases", SpriteSources.FILE_CODEC);
    *///?}
  }

  //? if <1.19.4 {
  /*@Override
  public CompletableFuture<?> run(CachedOutput writer) {
    Map<ResourceLocation, List<SpriteSource>> entries = new HashMap<>();
    BiConsumer<ResourceLocation, List<SpriteSource>> provider = entries::put;
    this.configure(provider);
    return CompletableFuture.allOf(entries.entrySet().stream().map(entry -> {
      DataResult<JsonElement> result = SpriteSources.FILE_CODEC.encodeStart(JsonOps.INSTANCE, entry.getValue());
      JsonElement json = result.getOrThrow(false, msg -> { throw new IllegalStateException("Invalid entry " + entry.getKey() + ": " + msg); });
      return DataProvider.saveStable(writer, json, this.pathProvider.json(entry.getKey()));
    }).toArray(CompletableFuture[]::new));
  }
  *///?}

  //? if >=1.20.3 {
  @Override
  protected void configure(BiConsumer<ResourceLocation, List<SpriteSource>> provider, HolderLookup.Provider lookup) {
    provider.accept(BLOCKS_ATLAS, List.of(new DirectoryLister("fluid", "fluid/")));
  }
  //?} elif <1.19.4 {
  /*private void configure(BiConsumer<ResourceLocation, List<SpriteSource>> provider) {
    provider.accept(BLOCKS_ATLAS, List.of(new DirectoryLister("fluid", "fluid/")));
  }
  *///?} else {
  /*@Override
  protected void configure(BiConsumer<ResourceLocation, List<SpriteSource>> provider) {
    provider.accept(BLOCKS_ATLAS, List.of(new DirectoryLister("fluid", "fluid/")));
  }
  *///?}

  @Override
  public String getName() {
    return "Mantle Sprite Source Provider";
  }
}
