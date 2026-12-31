package slimeknights.mantle.datagen.tag;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;

import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.concurrent.CompletableFuture;

import static slimeknights.mantle.datagen.MantleTags.Blocks.ATTACHED_GAUGES;
import static slimeknights.mantle.datagen.MantleTags.Blocks.GAUGES;
import static slimeknights.mantle.datagen.MantleTags.Blocks.GAUGE_TANKS;

/** Provider for tags added by mantle, generally not useful for other mods */
@Internal
//? if <1.19.3 {
/*public class MantleBlockTagProvider extends slimeknights.mantle.compat.data.LookupTagProvider.BlockTagProvider {
*///?} else {
public class MantleBlockTagProvider extends FabricTagProvider.BlockTagProvider {
//?}
  public MantleBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> holders) {
    super(output, holders);
  }

  @Override
  protected void addTags(HolderLookup.Provider pProvider) {
    /*? if >=26.2 {*//*this.builder(GAUGES)*//*?} elif >=1.21.6 {*//*this.valueLookupBuilder(GAUGES)*//*?} else {*/this.tag(GAUGES)/*?}*/.addOptionalTag(ATTACHED_GAUGES.location()).addOptionalTag(GAUGE_TANKS.location());
  }

  @Override
  public String getName() {
    return "Mantle Block Tag Provider";
  }
}
