package slimeknights.mantle.block.entity;

import net.minecraft.world.level.block.Block;
import slimeknights.mantle.block.RetexturedBlock;
import slimeknights.mantle.util.RetexturedHelper;

/**
 * Interface of block entities that copy the texture of another block, each one decides where to save it.
 * Call {@link RetexturedHelper#onTextureUpdated} when the texture changes, so the client redraws the block.
 *
 * Use alongside {@link RetexturedBlock} and {@link slimeknights.mantle.item.RetexturedBlockItem}. See {@link DefaultRetexturedBlockEntity} for implementation.
 */
public interface IRetexturedBlockEntity {
  /** Gets the name of the current texture block, empty for none */
  String getTextureName();

  /** Gets the current texture block, air for none */
  default Block getTexture() {
    return RetexturedHelper.getBlock(getTextureName());
  }

  /**
   * Updates the texture to the given name
   * @param name  Texture name
   */
  void updateTexture(String name);
}
