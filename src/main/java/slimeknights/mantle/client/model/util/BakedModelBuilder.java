package slimeknights.mantle.client.model.util;

//? if >=1.21.5 {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.baked.BakedModel;
import slimeknights.mantle.client.model.baked.ForwardingBakedModel;
import slimeknights.mantle.client.model.item.BakedOverrides;

import javax.annotation.Nullable;
import java.util.List;

/^* Builder of models with overrides and transforms, replacing {@code SimpleBakedModel.Builder} in Minecraft 1.21.5. ^/
public class BakedModelBuilder {
  private final QuadCollection.Builder quads = new QuadCollection.Builder();
  private final boolean useAmbientOcclusion;
  private final boolean usesBlockLight;
  private final boolean isGui3d;
  private final ItemTransforms transforms;
  private final BakedOverrides overrides;
  private TextureAtlasSprite particle;

  public BakedModelBuilder(boolean useAmbientOcclusion, boolean useBlockLight, boolean isGui3d, ItemTransforms transforms, BakedOverrides overrides) {
    this.useAmbientOcclusion = useAmbientOcclusion;
    this.usesBlockLight = useBlockLight;
    this.isGui3d = isGui3d;
    this.transforms = transforms;
    this.overrides = overrides;
  }

  public BakedModelBuilder particle(TextureAtlasSprite particle) {
    this.particle = particle;
    return this;
  }

  public BakedModelBuilder addCulledFace(Direction direction, BakedQuad quad) {
    quads.addCulledFace(direction, quad);
    return this;
  }

  public BakedModelBuilder addUnculledFace(BakedQuad quad) {
    quads.addUnculledFace(quad);
    return this;
  }

  public BakedModel build() {
    return new SimpleModel(quads.build(), useAmbientOcclusion, usesBlockLight, isGui3d, particle, transforms, overrides);
  }

  /^* Adds overrides to a model ^/
  public static BakedModel wrap(BakedModel model, BakedOverrides overrides) {
    return overrides == BakedOverrides.EMPTY ? model : new Baked(model, overrides);
  }

  /^* Simple static {@link BakedModel} backed by a {@link QuadCollection}. ^/
  public record SimpleModel(
    QuadCollection quads,
    boolean useAmbientOcclusion,
    boolean usesBlockLight,
    boolean isGui3d,
    TextureAtlasSprite getParticleIcon,
    ItemTransforms getTransforms,
    BakedOverrides overrides
  ) implements BakedModel {
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
      return quads.getQuads(side);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable Direction side) {
      return quads.getQuads(side);
    }

    @Override
    public List<BakedQuad> getAllQuads() {
      return quads.getAll();
    }
  }

  private static class Baked extends ForwardingBakedModel {
    private final BakedOverrides overrides;

    private Baked(BakedModel model, BakedOverrides overrides) {
      this.wrapped = model;
      this.overrides = overrides;
    }

    @Override
    public BakedOverrides overrides() {
      return overrides;
    }
  }
}
*///?} elif >=1.21.2 {
/*/^? if >=1.21.4 {^//^import slimeknights.mantle.client.model.baked.ForwardingBakedModel;^//^?} else {^/import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;/^?}^/
/^? if >=1.21.4 {^//^import slimeknights.mantle.client.model.item.BakedOverrides;^//^?} else {^/import net.minecraft.client.renderer.block.model.BakedOverrides;/^?}^/
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;

/^* Builder of models with overrides, vanilla ones do not have them since Minecraft 1.21.2 ^/
public class BakedModelBuilder extends SimpleBakedModel.Builder {
  private final BakedOverrides overrides;

  public BakedModelBuilder(boolean useAmbientOcclusion, boolean useBlockLight, boolean isGui3d, ItemTransforms transforms, BakedOverrides overrides) {
    super(useAmbientOcclusion, useBlockLight, isGui3d, transforms);
    this.overrides = overrides;
  }

  @Override
  public BakedModel build() {
    return wrap(super.build(), overrides);
  }

  /^* Adds overrides to a model ^/
  public static BakedModel wrap(BakedModel model, BakedOverrides overrides) {
    return overrides == BakedOverrides.EMPTY ? model : new Baked(model, overrides);
  }

  private static class Baked extends ForwardingBakedModel {
    private final BakedOverrides overrides;

    private Baked(BakedModel model, BakedOverrides overrides) {
      this.wrapped = model;
      this.overrides = overrides;
    }

    @Override
    public BakedOverrides overrides() {
      return overrides;
    }
  }
}
*///?}
