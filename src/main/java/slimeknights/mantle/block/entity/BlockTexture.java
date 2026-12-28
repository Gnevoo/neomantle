package slimeknights.mantle.block.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import slimeknights.mantle.util.RetexturedHelper;

import javax.annotation.Nonnull;

import static slimeknights.mantle.util.RetexturedHelper.TAG_TEXTURE;

/**
 * Texture block of a block entity that implements {@link IRetexturedBlockEntity}, for those that cannot extend {@link DefaultRetexturedBlockEntity}.
 * The block entity must sync on update, and call {@link #save(CompoundTag)} when saving synced data and {@link #load(CompoundTag)} when loading.
 */
@RequiredArgsConstructor
public class BlockTexture {
  /** Block entity with the texture */
  private final MantleBlockEntity parent;
  /** Current texture, air for none */
  @Nonnull
  @Getter
  private Block block = Blocks.AIR;

  /** Gets the name of the current texture, empty for none */
  public String getName() {
    return RetexturedHelper.getTextureName(block);
  }

  /** Removes the texture. The caller is responsible for redrawing the block */
  public void clear() {
    block = Blocks.AIR;
  }

  /** Updates the texture to the block with the given name, redrawing the block if it changed */
  public void update(String name) {
    Block oldBlock = block;
    block = RetexturedHelper.getBlock(name);
    if (oldBlock != block) {
      parent.setChangedFast();
      RetexturedHelper.onTextureUpdated(parent);
    }
  }

  /** Writes the texture to the tag, if there is one */
  public void save(CompoundTag tag) {
    if (block != Blocks.AIR) {
      tag.putString(TAG_TEXTURE, getName());
    }
  }

  /** Reads the texture from the tag, keeping the current one if absent */
  public void load(CompoundTag tag) {
    if (tag.contains(TAG_TEXTURE, Tag.TAG_STRING)) {
      block = RetexturedHelper.getBlock(tag.getString(TAG_TEXTURE));
      RetexturedHelper.onTextureUpdated(parent);
    }
  }
}
