package slimeknights.mantle.client.model.baked;

import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
//? if <1.21.4
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Block model that changes with the render data of the block entity, which must be a {@link TypedMap}.
 * Items choose their model through {@link #getOverrides()} instead.
 */
public abstract class DynamicModel extends ForwardingBakedModel {
  protected DynamicModel(BakedModel model) {
    this.wrapped = model;
  }

  /**
   * Gets the model to draw, may be called from several threads
   * @param state  State of the block, null if not known
   * @param data   Render data of the block entity, empty if there is none
   * @return  Model to draw, {@link #getWrappedModel()} for the default
   */
  protected abstract BakedModel getModel(@Nullable BlockState state, TypedMap data);

  /** Gets the texture of the particles for the given data */
  public TextureAtlasSprite getParticleIcon(TypedMap data) {
    BakedModel model = getModel(null, data);
    return model == this ? getParticleIcon() : model.getParticleIcon();
  }

  /** Gets the render data of the block entity at the position */
  public static TypedMap getRenderData(BlockAndTintGetter level, BlockPos pos) {
    //? if <1.20 {
    /*return ((net.fabricmc.fabric.api.rendering.data.v1.RenderAttachedBlockView) level).getBlockEntityRenderAttachment(pos) instanceof TypedMap data ? data : TypedMap.empty();
    *///?} else {
    return level.getBlockEntityRenderData(pos) instanceof TypedMap data ? data : TypedMap.empty();
    //?}
  }

  //? if >=26.1 {
  /*@Override
  public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
    return new net.minecraft.client.resources.model.sprite.Material.Baked(getParticleIcon(getRenderData(blockView, pos)), false);
  }

  @Override
  public int materialFlags(BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random) {
    return getModel(state, getRenderData(blockView, pos)).materialFlags();
  }
  *///?} elif >=1.21.5 {
  /*@Override
  public TextureAtlasSprite particleSprite(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
    return getParticleIcon(getRenderData(blockView, pos));
  }
  *///?}

  @Override
  public boolean isVanillaAdapter() {
    return false;
  }

  //? if >=1.21.4 {
  /*@Override
  public void emitBlockQuads(net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, java.util.function.Predicate<net.minecraft.core.Direction> cullTest) {
    getModel(state, getRenderData(blockView, pos)).emitBlockQuads(emitter, blockView, state, pos, randomSupplier, cullTest);
  }
  *///?} else {
  @Override
  public void emitBlockQuads(BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
    /*? if <1.19.4 {*//*((net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel) getModel(state, getRenderData(blockView, pos))).emitBlockQuads(blockView, state, pos, randomSupplier, context)*//*?} else {*/getModel(state, getRenderData(blockView, pos)).emitBlockQuads(blockView, state, pos, randomSupplier, context)/*?}*/;
  }
  //?}
}
