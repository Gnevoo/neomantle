package slimeknights.mantle.client.model.baked;

import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
//? if <1.21.6
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ModelHelper;
//? if <1.21.4
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.geometry.ModelRenderType;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Draws the quads of another model with a render type, whatever the block or the item uses.
 * Also keeps the color and the light that the quads have in their vertices, which the item renderer of the game ignores.
 */
public class RenderTypeModel extends ForwardingBakedModel {
  //? if >=1.21.6 {
  /*@Nullable
  private final ChunkSectionLayer layer;
  private final TriState ambientOcclusion;
  *///?} else {
  private final RenderMaterial material;
  //?}

  /**
   * @param model       Model with the quads
   * @param renderType  Render type to draw with, null for that of the block or the item
   */
  public RenderTypeModel(BakedModel model, @Nullable ModelRenderType renderType) {
    this.wrapped = model;
    //? if >=1.21.6 {
    /*this.layer = renderType == null ? null : renderType.getBlendMode();
    this.ambientOcclusion = TriState.of(model.useAmbientOcclusion());
    *///?} else {
    this.material = Objects.requireNonNull(RendererAccess.INSTANCE.getRenderer(), "No renderer available").materialFinder()
      //? if <1.19.4 {
      /*.blendMode(0, renderType == null ? BlendMode.DEFAULT : renderType.getBlendMode())
      .disableAo(0, !model.useAmbientOcclusion())
      *///?} else {
      .blendMode(renderType == null ? BlendMode.DEFAULT : renderType.getBlendMode())
      .ambientOcclusion(TriState.of(model.useAmbientOcclusion()))
      //?}
      .find();
    //?}
  }

  /** Wraps the model if there is a render type. Only for models without color or light in their vertices. */
  public static BakedModel wrap(BakedModel model, @Nullable ModelRenderType renderType) {
    return renderType == null ? model : new RenderTypeModel(model, renderType);
  }

  @Override
  public boolean isVanillaAdapter() {
    return false;
  }

  //? if >=26.1 {
  /*@Override
  public int materialFlags() {
    int flags = super.materialFlags();
    return layer == ChunkSectionLayer.TRANSLUCENT ? flags | BakedQuad.FLAG_TRANSLUCENT : flags;
  }
  *///?}

  //? if >=1.21.5 {
  /*@Override
  public void emitQuads(QuadEmitter emitter, Predicate<Direction> cullTest) {
    emitQuads(null, () -> RandomSource.create(42L), emitter, cullTest::test);
  }
  *///?}

  //? if >=1.21.4 {
  /*@Override
  public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, Predicate<Direction> cullTest) {
    emitQuads(state, randomSupplier, emitter, cullTest);
  }

  @Override
  public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randomSupplier) {
    emitQuads(null, randomSupplier, emitter, face -> false);
  }

  private void emitQuads(@Nullable BlockState state, Supplier<RandomSource> randomSupplier, QuadEmitter emitter, Predicate<Direction> isCulled) {
  *///?} else {
  @Override
  public void emitBlockQuads(BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
    // a transform may move the face, so it says nothing about the culling
    emitQuads(state, randomSupplier, context, /*? if <1.20 {*//*face -> false*//*?} else {*/context.hasTransform() ? face -> false : context::isFaceCulled/*?}*/);
  }

  @Override
  public void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
    // faces are only culled in the world, the context throws for items
    emitQuads(null, randomSupplier, context, face -> false);
  }

  private void emitQuads(@Nullable BlockState state, Supplier<RandomSource> randomSupplier, RenderContext context, Predicate<Direction> isCulled) {
    QuadEmitter emitter = context.getEmitter();
  //?}
    for (int i = 0; i <= ModelHelper.NULL_FACE_ID; i++) {
      Direction face = ModelHelper.faceFromIndex(i);
      if (!isCulled.test(face)) {
        for (BakedQuad quad : wrapped.getQuads(state, face, randomSupplier.get())) {
          //? if >=26.1 {
          /*slimeknights.mantle.client.model.util.QuadTransforms.copyTo(quad, emitter);
          emitter.cullFace(face).ambientOcclusion(ambientOcclusion);
          if (layer != null) {
            emitter.chunkLayer(layer).itemRenderType(layer == ChunkSectionLayer.TRANSLUCENT ? net.minecraft.client.renderer.Sheets.translucentBlockItemSheet() : net.minecraft.client.renderer.Sheets.cutoutBlockItemSheet());
          }
          *///?} elif >=1.21.6 {
          /*emitter.fromBakedQuad(quad).cullFace(face).renderLayer(layer).ambientOcclusion(ambientOcclusion);
          /^? if >=1.21.11 {^/
          /^int color = slimeknights.mantle.client.model.util.QuadTransforms.getColor(quad);
          emitter.color(color, color, color, color);
          ^//^?}^/
          *///?} else {
          emitter.fromVanilla(quad, material, face);
          //?}
          emitter.emit();
        }
      }
    }
  }
}
