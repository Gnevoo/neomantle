package slimeknights.mantle.client.model.baked;

//? if >=1.21.4 {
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
