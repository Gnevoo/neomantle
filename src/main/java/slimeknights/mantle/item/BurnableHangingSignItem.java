package slimeknights.mantle.item;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.Block;


public class BurnableHangingSignItem extends HangingSignItem {
  public BurnableHangingSignItem(Properties propertiesIn, Block hangingBlock, Block wallBlock, int burnTime) {
    super(hangingBlock, wallBlock, propertiesIn);
    FuelRegistry.INSTANCE.add(this, burnTime);
  }
}
