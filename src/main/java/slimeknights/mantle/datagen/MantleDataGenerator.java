package slimeknights.mantle.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import slimeknights.mantle.datagen.client.MantleFluidTooltipProvider;
//? if >=1.19.3
import slimeknights.mantle.datagen.client.MantleSpriteSourceProvider;
import slimeknights.mantle.datagen.tag.MantleBlockTagProvider;
import slimeknights.mantle.datagen.tag.MantleFluidTagProvider;
import slimeknights.mantle.datagen.tag.MantleMenuTagProvider;

/** Entry point of the data generator */
public class MantleDataGenerator implements DataGeneratorEntrypoint {
  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    //? if <1.19.3 {
    /*java.util.concurrent.CompletableFuture<net.minecraft.core.RegistryAccess> registries = java.util.concurrent.CompletableFuture.completedFuture(net.minecraft.core.RegistryAccess./^? if <1.18.2 {^//^builtin()^//^?} else {^/builtinCopy()/^?}^/);
    generator.addProvider(new MantleBlockTagProvider(generator, registries));
    generator.addProvider(new MantleFluidTagProvider(generator, registries));
    generator.addProvider(new MantleMenuTagProvider(generator, registries));
    generator.addProvider(new MantleFluidTransferProvider(generator));
    generator.addProvider(new MantleFluidTooltipProvider(generator));
    *///?} else {
    FabricDataGenerator.Pack pack = generator.createPack();
    pack.addProvider(MantleBlockTagProvider::new);
    pack.addProvider(MantleFluidTagProvider::new);
    pack.addProvider(MantleMenuTagProvider::new);
    pack.addProvider(MantleFluidTransferProvider::new);
    pack.addProvider(MantleFluidTooltipProvider::new);
    pack.addProvider(MantleSpriteSourceProvider::new);
    //?}
  }
}
