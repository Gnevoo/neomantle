package slimeknights.mantle.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import slimeknights.mantle.datagen.client.MantleFluidTooltipProvider;
import slimeknights.mantle.datagen.client.MantleSpriteSourceProvider;
import slimeknights.mantle.datagen.tag.MantleBlockTagProvider;
import slimeknights.mantle.datagen.tag.MantleFluidTagProvider;
import slimeknights.mantle.datagen.tag.MantleMenuTagProvider;

/** Entry point of the data generator */
public class MantleDataGenerator implements DataGeneratorEntrypoint {
  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    FabricDataGenerator.Pack pack = generator.createPack();
    pack.addProvider(MantleBlockTagProvider::new);
    pack.addProvider(MantleFluidTagProvider::new);
    pack.addProvider(MantleMenuTagProvider::new);
    pack.addProvider(MantleFluidTransferProvider::new);
    pack.addProvider(MantleFluidTooltipProvider::new);
    pack.addProvider(MantleSpriteSourceProvider::new);
  }
}
