package slimeknights.mantle.item;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;


public class BurnableSignItem extends SignItem {
  public BurnableSignItem(Properties propertiesIn, Block floorBlockIn, Block wallBlockIn, int burnTime) {
    /*? if >=1.21.2 {*//*super(floorBlockIn, wallBlockIn, propertiesIn);*//*?} else {*/super(propertiesIn, floorBlockIn, wallBlockIn);/*?}*/
    FuelRegistry.INSTANCE.add(this, burnTime);
  }
}
