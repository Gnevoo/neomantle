package slimeknights.mantle.client.model.baked;

//? if >=1.21.5 {
/*import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.item.BakedOverrides;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/^* Model that draws another by default, including its overrides. ^/
public abstract class ForwardingBakedModel implements BakedModel {
  /^* Original model, set it in the constructor ^/
  protected BakedModel wrapped;

  public BakedModel getWrappedModel() {
    return wrapped;
  }

  @Override
  public BakedOverrides overrides() {
    return BakedOverrides.of(wrapped);
  }

  @Override
  public boolean isVanillaAdapter() {
    return wrapped.isVanillaAdapter();
  }

  @Override
  public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, Predicate<Direction> cullTest) {
    wrapped.emitBlockQuads(emitter, blockView, state, pos, randomSupplier, cullTest);
  }

  @Override
  public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randomSupplier) {
    wrapped.emitItemQuads(emitter, randomSupplier);
  }

  @Override
  public void emitQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
    if (isVanillaAdapter()) {
      wrapped.emitQuads(emitter, blockView, pos, state, random, cullTest);
    } else {
      emitBlockQuads(emitter, blockView, state, pos, () -> random, cullTest::test);
    }
  }

  @Override
  public void emitQuads(QuadEmitter emitter, Predicate<Direction> cullTest) {
    if (isVanillaAdapter()) {
      wrapped.emitQuads(emitter, cullTest);
    } else {
      emitItemQuads(emitter, () -> RandomSource.create(42L));
    }
  }

  @Override
  public void collectParts(RandomSource random, List<BlockModelPart> parts) {
    wrapped.collectParts(random, parts);
  }

  //? if >=26.1 {
  /^@Override
  public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
    return wrapped.particleMaterial(blockView, pos, state);
  }
  ^///?} else {
  @Override
  public TextureAtlasSprite particleSprite(BlockAndTintGetter blockView, BlockPos pos, BlockState state) {
    return wrapped.particleSprite(blockView, pos, state);
  }
  //?}

  @Nullable
  @Override
  public Object createGeometryKey(BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random) {
    return wrapped.createGeometryKey(blockView, pos, state, random);
  }

  @Override
  public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
    return wrapped.getQuads(state, side, random);
  }

  @Override
  public List<BakedQuad> getAllQuads() {
    return wrapped.getAllQuads();
  }

  @Override
  public boolean useAmbientOcclusion() {
    return wrapped.useAmbientOcclusion();
  }

  @Override
  public boolean isGui3d() {
    return wrapped.isGui3d();
  }

  @Override
  public boolean usesBlockLight() {
    return wrapped.usesBlockLight();
  }

  @Override
  public TextureAtlasSprite getParticleIcon() {
    return wrapped.getParticleIcon();
  }

  @Override
  public ItemTransforms getTransforms() {
    return wrapped.getTransforms();
  }
}
*///?} elif >=1.21.4 {
/*import net.fabricmc.fabric.api.client.model.loading.v1.UnwrappableBakedModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.item.BakedOverrides;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/^* Model that draws another by default, including its overrides. Fabric API does not have it since Minecraft 1.21.4 ^/
public abstract class ForwardingBakedModel implements BakedModel, UnwrappableBakedModel, BakedOverrides.Holder {
  /^* Original model, set it in the constructor ^/
  protected BakedModel wrapped;

  @Override
  public BakedModel getWrappedModel() {
    return wrapped;
  }

  @Override
  public BakedOverrides overrides() {
    return BakedOverrides.of(wrapped);
  }

  @Override
  public boolean isVanillaAdapter() {
    return wrapped.isVanillaAdapter();
  }

  @Override
  public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, Predicate<Direction> cullTest) {
    wrapped.emitBlockQuads(emitter, blockView, state, pos, randomSupplier, cullTest);
  }

  @Override
  public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randomSupplier) {
    wrapped.emitItemQuads(emitter, randomSupplier);
  }

  @Override
  public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
    return wrapped.getQuads(state, side, random);
  }

  @Override
  public boolean useAmbientOcclusion() {
    return wrapped.useAmbientOcclusion();
  }

  @Override
  public boolean isGui3d() {
    return wrapped.isGui3d();
  }

  @Override
  public boolean usesBlockLight() {
    return wrapped.usesBlockLight();
  }

  @Override
  public TextureAtlasSprite getParticleIcon() {
    return wrapped.getParticleIcon();
  }

  @Override
  public ItemTransforms getTransforms() {
    return wrapped.getTransforms();
  }
}
*///?}
