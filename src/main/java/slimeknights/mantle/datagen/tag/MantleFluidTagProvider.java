package slimeknights.mantle.datagen.tag;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.material.Fluids;

import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.concurrent.CompletableFuture;

import static slimeknights.mantle.datagen.MantleTags.Fluids.BEETROOT_SOUP;
import static slimeknights.mantle.datagen.MantleTags.Fluids.LAVA;
import static slimeknights.mantle.datagen.MantleTags.Fluids.MUSHROOM_STEW;
import static slimeknights.mantle.datagen.MantleTags.Fluids.RABBIT_STEW;
import static slimeknights.mantle.datagen.MantleTags.Fluids.SOUP;
import static slimeknights.mantle.datagen.MantleTags.Fluids.WATER;

/** Provider for tags added by mantle, generally not useful for other mods */
@Internal
//? if <1.19.3 {
/*public class MantleFluidTagProvider extends slimeknights.mantle.compat.data.LookupTagProvider.FluidTagProvider {
*///?} else {
public class MantleFluidTagProvider extends FabricTagProvider.FluidTagProvider {
//?}
  public MantleFluidTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> holders) {
    super(output, holders);
  }

  @Override
  protected void addTags(HolderLookup.Provider pProvider) {
    //? if >=26.2 {
    /*builder(WATER).add(key(Fluids.WATER)/^? if <26.4 {^/, key(Fluids.FLOWING_WATER)/^?}^/);
    builder(LAVA).add(key(Fluids.LAVA)/^? if <26.4 {^/, key(Fluids.FLOWING_LAVA)/^?}^/);
    *///?} else {
    getOrCreateTagBuilder(WATER).add(Fluids.WATER, Fluids.FLOWING_WATER);
    getOrCreateTagBuilder(LAVA).add(Fluids.LAVA, Fluids.FLOWING_LAVA);
    //?}
    /*? if >=26.2 {*//*builder(SOUP)*//*?} else {*/getOrCreateTagBuilder(SOUP)/*?}*/
      .addOptionalTag(BEETROOT_SOUP.location())
      .addOptionalTag(MUSHROOM_STEW.location())
      .addOptionalTag(RABBIT_STEW.location());
  }

  @Override
  public String getName() {
    return "Mantle Fluid Tag Provider";
  }

  //? if >=26.2 {
  /*private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.material.Fluid> key(net.minecraft.world.level.material.Fluid fluid) {
    return net.minecraft.core.registries.BuiltInRegistries.FLUID.getResourceKey(fluid).orElseThrow();
  }
  *///?}
}
