package slimeknights.mantle.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.block.RetexturedBlock;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nonnull;


/**
 * Standard implementation for {@link IRetexturedBlockEntity}, use alongside {@link RetexturedBlock} and {@link slimeknights.mantle.item.RetexturedBlockItem}
 */
public class DefaultRetexturedBlockEntity extends MantleBlockEntity implements IRetexturedBlockEntity/*? if <1.20 {*//*, net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity*//*?}*/ {
  private final BlockTexture texture = new BlockTexture(this);
  public DefaultRetexturedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  //? if <1.20 {
  /*@Override
  public Object getRenderAttachmentData() {
    return RetexturedHelper.getRenderData(getTexture());
  }
  *///?} else {
  @Override
  public TypedMap getRenderData() {
    return RetexturedHelper.getRenderData(getTexture());
  }
  //?}

  @Nonnull
  @Override
  public Block getTexture() {
    return texture.getBlock();
  }

  @Override
  public String getTextureName() {
    return texture.getName();
  }

  @Override
  public void updateTexture(String name) {
    texture.update(name);
  }

  @Override
  protected boolean shouldSyncOnUpdate() {
    return true;
  }

  @Override
  protected void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
    super.saveSynced(tags, registries);
    texture.save(tags);
  }

  @Override
  public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
    super.loadAdditional(tags, registries);
    texture.load(tags);
  }
}
