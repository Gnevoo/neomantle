package slimeknights.mantle.item;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;


public class BurnableTallBlockItem extends DoubleHighBlockItem {
  public BurnableTallBlockItem(Block blockIn, Properties builder, int burnTime) {
    super(blockIn, /*? if >=26.3 {*//*RegistryCompat.withFuel(builder, burnTime)*//*?} else {*/builder/*?}*/);
    //? if <26.3
    FuelRegistry.INSTANCE.add(this, burnTime);
  }
}
