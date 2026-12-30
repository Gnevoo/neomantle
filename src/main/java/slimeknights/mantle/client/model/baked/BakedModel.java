package slimeknights.mantle.client.model.baked;

//? if >=1.21.5 {
/*import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.item.BakedOverrides;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/^*
 * Compatibility layer over Minecraft 1.21.5's split {@link BlockStateModel} and {@link BlockModelPart},
 * preserving the {@code BakedModel} API for Mantle and addons.
 ^/
public interface BakedModel extends BlockStateModel, BakedOverrides.Holder {
  List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random);

  default List<BakedQuad> getQuads(@Nullable Direction side) {
    return getQuads(null, side, RandomSource.create(42L));
  }

  /^* Collects all culled and unculled quads of this model. ^/
  default List<BakedQuad> getAllQuads() {
    RandomSource random = RandomSource.create(42L);
    List<BakedQuad> all = new ArrayList<>(getQuads(null, null, random));
    for (Direction dir : Direction.values()) {
      all.addAll(getQuads(null, dir, random));
    }
    return all;
  }

  boolean useAmbientOcclusion();

  boolean isGui3d();

  boolean usesBlockLight();

  TextureAtlasSprite getParticleIcon();

  //? if >=26.1 {
  /^@Override
  default net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
    return new net.minecraft.client.resources.model.sprite.Material.Baked(getParticleIcon(), false);
  }

  @Override
  default int materialFlags() {
    int flags = 0;
    for (BakedQuad quad : getAllQuads()) {
      flags |= quad.materialInfo().flags();
    }
    return flags;
  }
  ^///?} else {
  @Override
  default TextureAtlasSprite particleIcon() {
    return getParticleIcon();
  }
  //?}

  ItemTransforms getTransforms();

  @Override
  default BakedOverrides overrides() {
    return BakedOverrides.EMPTY;
  }

  default boolean isVanillaAdapter() {
    return true;
  }

  default void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, Predicate<Direction> cullTest) {
    emitQuads(emitter, cullTest::test);
  }

  default void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randomSupplier) {
    emitQuads(emitter, face -> false);
  }

  @Override
  default void collectParts(RandomSource random, List<BlockModelPart> parts) {
    parts.add(asPart());
  }

  @Override
  default void emitQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
    if (isVanillaAdapter()) {
      BlockStateModel.super.emitQuads(emitter, blockView, pos, state, random, cullTest);
    } else {
      emitBlockQuads(emitter, blockView, state, pos, () -> random, cullTest::test);
    }
  }

  /^* Draws the quads of this model, without anything that depends on the position ^/
  default void emitQuads(QuadEmitter emitter, Predicate<Direction> cullTest) {
    if (isVanillaAdapter()) {
      /^? if >=26.1 {^/
      /^slimeknights.mantle.client.model.util.QuadTransforms.emitPart(asPart(), emitter, cullTest);
      ^//^?} elif >=1.21.6 {^/
      /^// the part draws itself with this method, so go through the quads here
      net.fabricmc.fabric.api.util.TriState ambientOcclusion = useAmbientOcclusion() ? net.fabricmc.fabric.api.util.TriState.DEFAULT : net.fabricmc.fabric.api.util.TriState.FALSE;
      for (int i = 0; i <= net.fabricmc.fabric.api.renderer.v1.model.ModelHelper.NULL_FACE_ID; i++) {
        Direction face = net.fabricmc.fabric.api.renderer.v1.model.ModelHelper.faceFromIndex(i);
        if (!cullTest.test(face)) {
          for (BakedQuad quad : getQuads(face)) {
            slimeknights.mantle.client.model.util.QuadTransforms.emit(emitter, quad, face, ambientOcclusion);
          }
        }
      }
      ^//^?} else {^/
      Renderer.get().emitBlockModelPartQuads(asPart(), emitter, cullTest);
      /^?}^/
    } else {
      emitItemQuads(emitter, () -> RandomSource.create(42L));
    }
  }

  /^*
   * Gets this model as a part of a block. It cannot be the same object: both interfaces have a method called particleIcon in
   * Mojang's names, but they are different methods in the names that the game really uses.
   ^/
  default BlockModelPart asPart() {
    return new Part(this);
  }

  /^* Wraps any {@link BlockStateModel} as a {@link BakedModel}. ^/
  static BakedModel wrap(BlockStateModel model) {
    if (model instanceof BakedModel baked) {
      return baked;
    }
    return new BlockStateWrapper(model);
  }

  /^* Returns the missing block state model wrapped as a {@link BakedModel}. ^/
  static BakedModel missing() {
    return wrap(Minecraft.getInstance().getModelManager().getMissingBlockStateModel());
  }

  /^* Creates a lightweight {@link BakedModel} view over an item layer render state. ^/
  static BakedModel fromLayer(ItemStackRenderState.LayerRenderState layer) {
    TextureAtlasSprite sprite = /^? if >=26.1 {^//^layer.particleMaterial == null ? null : layer.particleMaterial.sprite()^//^?} else {^/layer.particleIcon/^?}^/;
    if (sprite == null) {
      sprite = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(MissingTextureAtlasSprite.getLocation());
    }
    return new LayerWrapper(List.copyOf(layer.quads/^? if >=26.3 {^//^.all()^//^?}^/), layer.usesBlockLight, sprite);
  }

  /^* Part of a block that draws a model ^/
  record Part(BakedModel model) implements BlockModelPart {
    @Override
    public List<BakedQuad> getQuads(@Nullable Direction side) {
      return model.getQuads(side);
    }

    @Override
    public boolean useAmbientOcclusion() {
      return model.useAmbientOcclusion();
    }

    //? if >=26.1 {
    /^@Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
      return model.particleMaterial();
    }

    @Override
    public int materialFlags() {
      return model.materialFlags();
    }
    ^///?} else {
    @Override
    public TextureAtlasSprite particleIcon() {
      return model.getParticleIcon();
    }
    //?}

    @Override
    public void emitQuads(QuadEmitter emitter, Predicate<Direction> cullTest) {
      model.emitQuads(emitter, cullTest);
    }
  }

  record BlockStateWrapper(BlockStateModel delegate) implements BakedModel {
    private List<BlockModelPart> getParts(RandomSource random) {
      //? if >=26.1 {
      /^List<BlockModelPart> parts = new ArrayList<>();
      delegate.collectParts(random, parts);
      return parts;
      ^///?} else
      return delegate.collectParts(random);
    }

    //? if >=26.1 {
    /^@Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
      return delegate.particleMaterial();
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
      return delegate.particleMaterial(blockView, pos, state);
    }

    @Override
    public int materialFlags() {
      return delegate.materialFlags();
    }

    @Override
    public int materialFlags(BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random) {
      return delegate.materialFlags(blockView, pos, state, random);
    }
    ^///?}

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
      List<BlockModelPart> parts = getParts(random);
      if (parts.isEmpty()) {
        return List.of();
      }
      if (parts.size() == 1) {
        return parts.get(0).getQuads(side);
      }
      List<BakedQuad> quads = new ArrayList<>();
      for (BlockModelPart part : parts) {
        quads.addAll(part.getQuads(side));
      }
      return quads;
    }

    @Override
    public boolean useAmbientOcclusion() {
      List<BlockModelPart> parts = getParts(RandomSource.create(42L));
      return parts.isEmpty() || parts.get(0).useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
      return true;
    }

    @Override
    public boolean usesBlockLight() {
      return true;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
      return delegate./^? if >=26.1 {^//^particleMaterial().sprite()^//^?} else {^/particleIcon()/^?}^/;
    }

    @Override
    public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
      delegate.collectParts(random, parts);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
      delegate.emitQuads(emitter, blockView, pos, state, random, cullTest);
    }

    //? if <26.1 {
    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
      return delegate.particleSprite(blockView, pos, state);
    }
    //?}

    @Nullable
    @Override
    public Object createGeometryKey(BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random) {
      return delegate.createGeometryKey(blockView, pos, state, random);
    }
  }

  record LayerWrapper(List<BakedQuad> quads, boolean usesBlockLight, TextureAtlasSprite getParticleIcon) implements BakedModel {
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
      return side == null ? quads : List.of();
    }

    @Override
    public List<BakedQuad> getAllQuads() {
      return quads;
    }

    @Override
    public boolean useAmbientOcclusion() {
      return true;
    }

    @Override
    public boolean isGui3d() {
      return false;
    }

    @Override
    public ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
    }
  }
}
*///?}
