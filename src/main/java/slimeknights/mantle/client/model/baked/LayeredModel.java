package slimeknights.mantle.client.model.baked;

import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
//? if <1.21.4
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.ModelRenderType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

/**
 * Baked model that combines an ordered list of baked layer models, taking its model properties,
 * overrides, and particle icon from a base model.
 */
public class LayeredModel extends ForwardingBakedModel {
  private final List<BakedModel> layers;

  /**
   * Creates a layered model.
   * @param base    Base model providing properties, overrides, and particle icon
   * @param layers  Ordered list of layer models to render
   */
  public LayeredModel(BakedModel base, List<BakedModel> layers) {
    this.wrapped = base;
    this.layers = List.copyOf(layers);
  }

  /** Creates a builder taking model properties from the given geometry context. */
  public static Builder builder(GeometryContext context, boolean isGui3d, TextureAtlasSprite particle, ItemOverrides overrides) {
    return new Builder(context.useAmbientOcclusion(), context.useBlockLight(), isGui3d, context.getTransforms(), overrides, particle);
  }

  @Override
  public boolean isVanillaAdapter() {
    return false;
  }

  @Override
  public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
    List<BakedQuad> quads = new ArrayList<>();
    for (BakedModel layer : layers) {
      quads.addAll(layer.getQuads(state, side, rand));
    }
    return quads;
  }

  //? if >=1.21.5 {
  /*@Override
  public void emitQuads(net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter emitter, java.util.function.Predicate<Direction> cullTest) {
    for (BakedModel layer : layers) {
      layer.emitQuads(emitter, cullTest);
    }
  }

  @Override
  public List<BakedQuad> getAllQuads() {
    List<BakedQuad> quads = new ArrayList<>();
    for (BakedModel layer : layers) {
      quads.addAll(layer.getAllQuads());
    }
    return quads;
  }
  *///?}

  //? if >=1.21.4 {
  /*@Override
  public void emitBlockQuads(net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, java.util.function.Predicate<net.minecraft.core.Direction> cullTest) {
    for (BakedModel layer : layers) {
      layer.emitBlockQuads(emitter, blockView, state, pos, randomSupplier, cullTest);
    }
  }

  @Override
  public void emitItemQuads(net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter emitter, Supplier<RandomSource> randomSupplier) {
    for (BakedModel layer : layers) {
      layer.emitItemQuads(emitter, randomSupplier);
    }
  }
  *///?} else {
  @Override
  public void emitBlockQuads(BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
    for (BakedModel layer : layers) {
      /*? if <1.19.4 {*//*((net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel) layer)*//*?} else {*/layer/*?}*/.emitBlockQuads(blockView, state, pos, randomSupplier, context);
    }
  }

  @Override
  public void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
    for (BakedModel layer : layers) {
      /*? if <1.19.4 {*//*((net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel) layer)*//*?} else {*/layer/*?}*/.emitItemQuads(stack, randomSupplier, context);
    }
  }
  //?}

  /**
   * Builder that groups consecutive quads with the same {@link ModelRenderType} into layers.
   * With a single group the result has no layers.
   */
  public static class Builder {
    private final boolean useAO;
    private final boolean usesBlockLight;
    private final boolean isGui3d;
    private final ItemTransforms transforms;
    private final ItemOverrides overrides;
    private final TextureAtlasSprite particle;
    private final List<LayerGroup> groups = new ArrayList<>();

    public Builder(boolean useAO, boolean usesBlockLight, boolean isGui3d, ItemTransforms transforms, ItemOverrides overrides, TextureAtlasSprite particle) {
      this.useAO = useAO;
      this.usesBlockLight = usesBlockLight;
      this.isGui3d = isGui3d;
      this.transforms = transforms;
      this.overrides = overrides;
      this.particle = particle;
    }

    /** Adds unculled quads to be rendered with the given render type, merging consecutive layers with the same type. */
    public Builder addQuads(@Nullable ModelRenderType renderType, Collection<BakedQuad> quads) {
      if (quads.isEmpty()) {
        return this;
      }
      if (!groups.isEmpty() && groups.get(groups.size() - 1).renderType() == renderType) {
        groups.get(groups.size() - 1).quads().addAll(quads);
      } else {
        groups.add(new LayerGroup(renderType, new ArrayList<>(quads)));
      }
      return this;
    }

    /** Builds the final baked model. */
    public BakedModel build() {
      if (groups.isEmpty()) {
        return new SimpleBakedModel.Builder(useAO, usesBlockLight, isGui3d, transforms, overrides).particle(particle).build();
      }
      if (groups.size() == 1) {
        LayerGroup only = groups.get(0);
        return new RenderTypeModel(buildLayer(only.quads(), overrides), only.renderType());
      }
      BakedModel base = new SimpleBakedModel.Builder(useAO, usesBlockLight, isGui3d, transforms, overrides).particle(particle).build();
      List<BakedModel> bakedLayers = new ArrayList<>(groups.size());
      for (LayerGroup group : groups) {
        bakedLayers.add(new RenderTypeModel(buildLayer(group.quads(), ItemOverrides.EMPTY), group.renderType()));
      }
      return new LayeredModel(base, bakedLayers);
    }

    private BakedModel buildLayer(List<BakedQuad> quads, ItemOverrides layerOverrides) {
      SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(useAO, usesBlockLight, isGui3d, transforms, layerOverrides).particle(particle);
      for (BakedQuad quad : quads) {
        builder.addUnculledFace(quad);
      }
      return builder.build();
    }

    private record LayerGroup(@Nullable ModelRenderType renderType, List<BakedQuad> quads) {}
  }
}
