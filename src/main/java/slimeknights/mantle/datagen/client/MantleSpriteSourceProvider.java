package slimeknights.mantle.datagen.client;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/** Adds sprite sources from Mantle */
@Internal
public class MantleSpriteSourceProvider extends FabricCodecDataProvider<List<SpriteSource>> {
  /** Atlas generated, the vanilla blocks atlas */
  private static final ResourceLocation BLOCKS_ATLAS = ResourceLocation.withDefaultNamespace("blocks");

  public MantleSpriteSourceProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
    //? if >=1.20.3 {
    super(output, lookupProvider, PackOutput.Target.RESOURCE_PACK, "atlases", SpriteSources.FILE_CODEC);
    //?} else {
    /*super(output, PackOutput.Target.RESOURCE_PACK, "atlases", SpriteSources.FILE_CODEC);
    *///?}
  }

  //? if >=1.20.3 {
  @Override
  protected void configure(BiConsumer<ResourceLocation, List<SpriteSource>> provider, HolderLookup.Provider lookup) {
    provider.accept(BLOCKS_ATLAS, List.of(new DirectoryLister("fluid", "fluid/")));
  }
  //?} else {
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
