package slimeknights.mantle.item;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.Block;


public class BurnableHangingSignItem extends HangingSignItem {
  public BurnableHangingSignItem(Properties propertiesIn, Block hangingBlock, Block wallBlock, int burnTime) {
    super(hangingBlock, wallBlock, /*? if >=26.3 {*//*RegistryCompat.withFuel(propertiesIn.signText(), burnTime)*//*?} else {*/propertiesIn/*?}*/);
    //? if <26.3
    FuelRegistry.INSTANCE.add(this, burnTime);
  }
}
