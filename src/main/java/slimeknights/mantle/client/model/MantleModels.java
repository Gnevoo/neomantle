package slimeknights.mantle.client.model;

import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.model.connected.ConnectedModel;
import slimeknights.mantle.client.model.geometry.GeometryLoaders;
import slimeknights.mantle.client.model.util.ColoredBlockModel;
import slimeknights.mantle.client.model.util.MantleItemLayerModel;

/** Registers the geometry loaders of Mantle */
public final class MantleModels {
  private MantleModels() {}

  public static void init() {
    //? if >=26.4 {
    /*net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ITEM_MODEL_TYPE, Mantle.getResource("item"), slimeknights.mantle.client.model.item.OverridesItemModel.Unbaked.CODEC);
    *///?} elif >=1.21.4
    /*net.minecraft.client.renderer.item.ItemModels.ID_MAPPER.put(Mantle.getResource("item"), slimeknights.mantle.client.model.item.OverridesItemModel.Unbaked.CODEC);*/
    // standard models - useful in resource packs for any model
    GeometryLoaders.register(Mantle.getResource("connected"), ConnectedModel.LOADER);
    GeometryLoaders.register(Mantle.getResource("item_layer"), MantleItemLayerModel.LOADER);
    GeometryLoaders.register(Mantle.getResource("colored_block"), ColoredBlockModel.LOADER);
    GeometryLoaders.register(Mantle.getResource("fallback"), FallbackModelLoader.INSTANCE);
    GeometryLoaders.register(Mantle.getResource("composite"), CompositeModel.LOADER);

    // NBT dynamic models - require specific data defined in the block/item to use
    GeometryLoaders.register(Mantle.getResource("nbt_key"), NBTKeyModel.LOADER);
    GeometryLoaders.register(Mantle.getResource("retextured"), RetexturedModel.LOADER);
  }
}
