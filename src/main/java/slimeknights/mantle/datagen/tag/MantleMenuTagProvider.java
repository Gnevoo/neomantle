package slimeknights.mantle.datagen.tag;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import slimeknights.mantle.data.BuiltinRegistryTagProvider;
import slimeknights.mantle.datagen.MantleTags;

import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.concurrent.CompletableFuture;

/** Tag provider for Mantle menu tags */
@Internal
public class MantleMenuTagProvider extends BuiltinRegistryTagProvider<MenuType<?>> {
  public MantleMenuTagProvider(FabricDataOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
    super(packOutput, BuiltInRegistries.MENU, lookupProvider);
  }

  //? if <1.19 {
  /*@Override
  public String getName() {
    return "Mantle menu type tags";
  }
  *///?}

  //? if <1.18.2 {
  /*@Override
  protected java.nio.file.Path getPath(net.minecraft.resources.ResourceLocation id) {
    return generator.getOutputFolder().resolve("data/" + id.getNamespace() + '/' + slimeknights.mantle.compat.registry.Holders.tagFolder(net.minecraft.core.registries.Registries.MENU) + '/' + id.getPath() + ".json");
  }
  *///?}

  @Override
  protected void addTags(HolderLookup.Provider provider) {
    addValues(MantleTags.MenuTypes.REPLACEABLE,
      // generic inventories are safe
      // anything with a notable UI component where you might lose progress (e.g. crafting table) is left out
      MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3,
      MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6,
      MenuType.SHULKER_BOX,
      MenuType.GENERIC_3x3, MenuType.HOPPER,
      MenuType.FURNACE, MenuType.BLAST_FURNACE, MenuType.SMOKER,
      MenuType.BREWING_STAND
    );
  }
}
