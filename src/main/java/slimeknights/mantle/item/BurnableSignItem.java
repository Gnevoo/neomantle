package slimeknights.mantle.item;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;


public class BurnableSignItem extends /*? if >=26.3 {*//*net.minecraft.world.item.StandingAndWallBlockItem*//*?} else {*/SignItem/*?}*/ {
  public BurnableSignItem(net.minecraft.world.item.Item.Properties propertiesIn, Block floorBlockIn, Block wallBlockIn, int burnTime) {
    /*? if >=26.3 {*//*super(floorBlockIn, wallBlockIn, net.minecraft.core.Direction.DOWN, slimeknights.mantle.util.RegistryCompat.withFuel(propertiesIn.signText(), burnTime));*//*?} elif >=1.21.2 {*//*super(floorBlockIn, wallBlockIn, propertiesIn);*//*?} else {*/super(propertiesIn, floorBlockIn, wallBlockIn);/*?}*/
    //? if <26.3
    FuelRegistry.INSTANCE.add(this, burnTime);
  }
}
