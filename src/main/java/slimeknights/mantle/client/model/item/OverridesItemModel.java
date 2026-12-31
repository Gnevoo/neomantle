package slimeknights.mantle.client.model.item;

//? if >=1.21.5 {
/*import com.google.common.base.Suppliers;
import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
/^? if <26.1 {^/import net.minecraft.client.renderer.ItemBlockRenderTypes;/^?}^/
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
/^? if >=26.1 {^//^import net.minecraft.client.renderer.item.CuboidItemModelWrapper;^//^?} else {^/import net.minecraft.client.renderer.item.BlockModelWrapper;/^?}^/
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import slimeknights.mantle.client.model.baked.BakedModel;
import slimeknights.mantle.client.model.geometry.ModelBaking;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/^*
 * Item model that draws a model JSON as all items did before Minecraft 1.21.4:
 * with its overrides, the properties from {@link ItemProperties} and the tints from {@link ItemColorRegistry}
 ^/
public record OverridesItemModel(BakedModel model) implements ItemModel {
  /^* Amount of tints used by each model ^/
  private static final Map<BakedModel,Integer> TINTS = new MapMaker().weakKeys().makeMap();
  // if each model has an animated texture
  //? if >=1.21.6 {
  /^private static final Map<BakedModel,Boolean> ANIMATED = new MapMaker().weakKeys().makeMap();
  ^///?}
  /^* Cached extents supplier for vanilla-adapter models ^/
  private static final Map<BakedModel,Supplier</^? if >=1.21.11 {^//^org.joml.Vector3fc^//^?} else {^/Vector3f/^?}^/[]>> EXTENTS = new MapMaker().weakKeys().makeMap();

  /^* Implemented on {@link LayerRenderState} via mixin to expose the resolved model ^/
  public interface LayerModelHolder {
    @Nullable
    BakedModel mantle$getModel();

    void mantle$setModel(@Nullable BakedModel model);
  }

  @Override
  public void update(ItemStackRenderState state, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext display, @Nullable ClientLevel level, @Nullable /^? if >=1.21.9 {^//^net.minecraft.world.entity.ItemOwner owner^//^?} else {^/LivingEntity entity/^?}^/, int seed) {
    /^? if >=1.21.9 {^/
    /^LivingEntity entity = owner == null ? null : owner.asLivingEntity();
    ^//^?}^/
    if (level == null && entity != null && entity.level() instanceof ClientLevel clientLevel) {
      level = clientLevel;
    }
    BakedModel override = BakedOverrides.of(model).findOverride(stack, level, entity, seed);
    BakedModel resolved = DisplayModel.resolve(override == null ? model : override, display);
    LayerRenderState layer = state.newLayer();
    ((LayerModelHolder) layer).mantle$setModel(resolved);
    /^? if >=1.21.6 {^/
    /^// the screens keep a picture of each item, and draw the same one if these are equal
    state.appendModelIdentityElement(resolved);
    if (ANIMATED.computeIfAbsent(resolved, OverridesItemModel::isAnimated)) {
      state.setAnimated();
    }
    ^//^?}^/
    if (stack.hasFoil()) {
      layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
      /^? if >=1.21.6 {^/
      /^state.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
      state.setAnimated();
      ^//^?}^/
    }
    ItemColor color = ItemColorRegistry.get(stack.getItem());
    if (color != null) {
      int size = TINTS.computeIfAbsent(resolved, OverridesItemModel::countTints);
      //? if >=26.1 {
      /^for (int i = 0; i < size; i++) {
        int tint = color.getColor(stack, i);
        // the screens do not draw the colors without alpha
        if (tint >>> 24 == 0) {
          tint |= 0xFF000000;
        }
        layer.tintLayers().add(tint);
        state.appendModelIdentityElement(tint);
      }
      ^///?} else {
      int[] tints = layer.prepareTintLayers(size);
      for (int i = 0; i < size; i++) {
        tints[i] = color.getColor(stack, i);
        /^? if >=1.21.6 {^/
        /^// the screens no longer draw the colors without alpha
        if (tints[i] >>> 24 == 0) {
          tints[i] |= 0xFF000000;
        }
        state.appendModelIdentityElement(tints[i]);
        ^//^?}^/
      }
      //?}
    }
    layer.setUsesBlockLight(resolved.usesBlockLight());
    //? if >=26.1 {
    /^layer.setParticleMaterial(resolved.particleMaterial());
    layer.setItemTransform(resolved.getTransforms().getTransform(display));
    ^///?} else {
    layer.setParticleIcon(resolved.getParticleIcon());
    layer.setTransform(resolved.getTransforms().getTransform(display));
    //?}
    /^? if >=1.21.11 <26.1 {^/
    /^layer.setRenderType(getRenderType(resolved));
    // fluids in items come from the atlas of the blocks, only the renderer of Fabric API draws both in the same item
    boolean mixed = MIXED.computeIfAbsent(resolved, OverridesItemModel::usesBothAtlases);
    if (mixed) {
      layer.setRenderTypeGetter((atlas, chunkLayer) -> atlas == net.fabricmc.fabric.api.renderer.v1.mesh.QuadAtlas.ITEM
        ? net.minecraft.client.renderer.Sheets.translucentItemSheet() : net.minecraft.client.renderer.Sheets.translucentBlockItemSheet());
    }
    if (!mixed && resolved.isVanillaAdapter() && resolved.getAllQuads().stream().allMatch(quad -> slimeknights.mantle.client.model.util.QuadTransforms.getColor(quad) == -1)) {
    ^//^?} else {^/
    /^¹? if <26.1 {¹^/layer.setRenderType(ItemBlockRenderTypes.getRenderType(stack));/^¹?}¹^/
    if (resolved.isVanillaAdapter()) {
    /^?}^/
      List<BakedQuad> quads = resolved.getAllQuads();
      layer.setExtents(EXTENTS.computeIfAbsent(resolved, m -> Suppliers.memoize(() -> /^? if >=26.1 {^//^CuboidItemModelWrapper^//^?} else {^/BlockModelWrapper/^?}^/.computeExtents(m.getAllQuads()))));
      //? if >=26.1 {
      /^// quads have no color or light of their own in the item renderer of the game
      for (BakedQuad quad : quads) {
        if (slimeknights.mantle.client.model.util.QuadTransforms.hasVertexData(quad)) {
          net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter emitter = layer.emitter();
          for (BakedQuad emitted : quads) {
            slimeknights.mantle.client.model.util.QuadTransforms.copyTo(emitted, emitter);
            emitter.emit();
          }
          return;
        }
      }
      ^///?}
      /^? if >=26.3 {^//^layer.setQuads(net.minecraft.client.resources.model.geometry.ItemQuads.split(quads));^//^?} else {^/layer.prepareQuadList().addAll(quads);/^?}^/
    } else {
      /^? if >=1.21.9 <1.21.11 {^/
      /^if (EMITTER_IGNORED) {
        addColoredQuads(layer, resolved, stack, color);
        return;
      }
      ^//^?}^/
      resolved.emitItemQuads(layer.emitter(), () -> RandomSource.create(42L));
    }
  }

  /^? if >=1.21.9 <1.21.11 {^/
  /^// the renderer of Fabric API takes the quads of the emitter on 1.21.9, and never draws them
  private static final boolean EMITTER_IGNORED = net.fabricmc.fabric.api.renderer.v1.Renderer.get().getClass().getName().startsWith("net.fabricmc.fabric.impl.client.indigo.")
    && OverridesItemModel.class.getClassLoader().getResource("net/fabricmc/fabric/impl/client/indigo/renderer/render/MeshItemCommand.class") == null;

  // Adds the quads to the ones of the game, which ignores the color and light in their vertices: the color becomes a tint
  private static void addColoredQuads(LayerRenderState layer, BakedModel model, ItemStack stack, @Nullable ItemColor color) {
    it.unimi.dsi.fastutil.ints.IntArrayList tints = new it.unimi.dsi.fastutil.ints.IntArrayList();
    if (color != null) {
      int size = TINTS.computeIfAbsent(model, OverridesItemModel::countTints);
      for (int i = 0; i < size; i++) {
        int tint = color.getColor(stack, i);
        tints.add(tint >>> 24 == 0 ? tint | 0xFF000000 : tint);
      }
    }
    List<BakedQuad> result = layer.prepareQuadList();
    for (BakedQuad quad : model.getAllQuads()) {
      int[] vertices = quad.vertices();
      int index = quad.tintIndex();
      int vertexColor = slimeknights.mantle.client.model.util.QuadTransforms.argbToAbgr(vertices[slimeknights.mantle.client.model.util.QuadTransforms.COLOR_OFFSET]);
      if (vertexColor != -1) {
        int tint = index >= 0 && index < tints.size() ? net.minecraft.util.ARGB.multiply(vertexColor, tints.getInt(index)) : vertexColor;
        index = tints.indexOf(tint);
        if (index < 0) {
          index = tints.size();
          tints.add(tint);
        }
      }
      int light = Math.max(quad.lightEmission(), net.minecraft.client.renderer.LightTexture.block(vertices[slimeknights.mantle.client.model.util.QuadTransforms.LIGHT_OFFSET]));
      result.add(new BakedQuad(vertices, index, quad.direction(), quad.sprite(), quad.shade(), light));
    }
    tints.toArray(layer.prepareTintLayers(tints.size()));
  }
  ^//^?}^/

  /^? if >=1.21.11 <26.1 {^/
  /^private static final Map<BakedModel,Boolean> MIXED = new MapMaker().weakKeys().makeMap();

  // Checks if the model draws textures of items and of blocks at once
  private static boolean usesBothAtlases(BakedModel model) {
    return model.getAllQuads().stream().map(quad -> quad.sprite().atlasLocation()).distinct().count() > 1;
  }

  // items and blocks have their own atlas since this version
  private static net.minecraft.client.renderer.RenderType getRenderType(BakedModel model) {
    for (BakedQuad quad : model.getAllQuads()) {
      if (quad.sprite().atlasLocation().equals(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_ITEMS)) {
        return net.minecraft.client.renderer.Sheets.translucentItemSheet();
      }
    }
    return net.minecraft.client.renderer.Sheets.translucentBlockItemSheet();
  }
  ^//^?}^/

  // checks if any texture of the model is animated
  //? if >=26.1 {
  /^private static boolean isAnimated(BakedModel model) {
    return (model.materialFlags() & BakedQuad.FLAG_ANIMATED) != 0;
  }
  ^///?} elif >=1.21.9 {
  /^private static boolean isAnimated(BakedModel model) {
    for (BakedQuad quad : model.getAllQuads()) {
      if (quad.sprite().contents().isAnimated()) {
        return true;
      }
    }
    return false;
  }
  ^///?} elif >=1.21.6 {
  /^private static boolean isAnimated(BakedModel model) {
    for (BakedQuad quad : model.getAllQuads()) {
      if (quad.sprite().isAnimated()) {
        return true;
      }
    }
    return false;
  }
  ^///?}

  /^* Counts the tints used by the quads of a model ^/
  private static int countTints(BakedModel model) {
    int size = 0;
    RandomSource random = RandomSource.create(42L);
    for (int i = -1; i < Direction.values().length; i++) {
      for (BakedQuad quad : model.getQuads(null, i == -1 ? null : Direction.from3DDataValue(i), random)) {
        size = Math.max(size, quad./^? if >=26.1 {^//^materialInfo().^//^?}^/tintIndex() + 1);
      }
    }
    return size;
  }

  /^* Gets the model from the first layer of a render state, or null if empty ^/
  @Nullable
  private static BakedModel extractModel(ItemStackRenderState state) {
    if (state.isEmpty()) {
      return null;
    }
    LayerRenderState layer = state.layers[0];
    BakedModel model = ((LayerModelHolder) layer).mantle$getModel();
    return model != null ? model : BakedModel.fromLayer(layer);
  }

  /^* Gets the model that any item is drawn with, the missing model if it does not use a baked one ^/
  public static BakedModel getModel(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    ItemStackRenderState state = new ItemStackRenderState();
    Minecraft minecraft = Minecraft.getInstance();
    minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.NONE, level, entity, seed);
    BakedModel model = extractModel(state);
    return model == null ? BakedModel.missing() : model;
  }

  /^* Gets the model of an item without its overrides, the missing model if the item does not use this class ^/
  public static BakedModel getDefaultModel(ItemStack stack) {
    ModelManager manager = Minecraft.getInstance().getModelManager();
    ResourceLocation id = stack.get(DataComponents.ITEM_MODEL);
    return id != null && manager.getItemModel(id) instanceof OverridesItemModel item ? item.model : BakedModel.missing();
  }

  /^*
   * Draws an item
   * @return  Model of the item, null if it has a renderer in code
   ^/
  @Nullable
  public static BakedModel render(ItemStack stack, ItemDisplayContext display, @Nullable Level level, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
    /^? if >=1.21.9 {^/
    /^ItemStackRenderState state = slimeknights.mantle.client.render.SubmitBufferSource.renderItem(stack, display, light, overlay, pose, buffer, level, 0);
    ^//^?} else {^/
    ItemStackRenderState state = new ItemStackRenderState();
    Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, display, level, null, 0);
    state.render(pose, buffer, light, overlay);
    /^?}^/
    return state.isEmpty() || state.layers[0].specialRenderer != null ? null : extractModel(state);
  }

  /^* Baked model that is replaced in some displays ^/
  public interface DisplayModel {
    /^* Gets the model to draw in the display, this same model for the default ^/
    BakedModel forDisplay(ItemDisplayContext display);

    /^* Gets the model of any baked model for the given display ^/
    static BakedModel resolve(BakedModel model, ItemDisplayContext display) {
      // the model of a display may be made of other models with displays
      while (model instanceof DisplayModel displayModel) {
        BakedModel next = displayModel.forDisplay(display);
        if (next == model) {
          break;
        }
        model = next;
      }
      return model;
    }
  }

  /^* Model in the file of the item, with the location of the model JSON ^/
  public record Unbaked(ResourceLocation model) implements ItemModel.Unbaked {
    public static final MapCodec<Unbaked> CODEC = ResourceLocation.CODEC.fieldOf("model").xmap(Unbaked::new, Unbaked::model);

    @Override
    public MapCodec<Unbaked> type() {
      return CODEC;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
      // ModelDiscoveryMixin discovers all overrides and custom geometry dependencies from the resolved model
      resolver.markDependency(model);
    }

    @Override
    public ItemModel bake(BakingContext context/^? if >=26.1 {^//^, org.joml.Matrix4fc transform^//^?}^/) {
      return new OverridesItemModel(ModelBaking.bake(context.blockModelBaker().getModel(model), context.blockModelBaker(), BlockModelRotation.X0_Y0));
    }
  }
}
*///?} elif >=1.21.4 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.google.common.collect.MapMaker;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.mantle.client.model.geometry.ModelExtension;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/^*
 * Item model that draws a model JSON as all items did before Minecraft 1.21.4:
 * with its overrides, the properties from {@link ItemProperties} and the tints from {@link ItemColorRegistry}
 ^/
public record OverridesItemModel(BakedModel model) implements ItemModel {
  /^* Amount of tints used by each model ^/
  private static final Map<BakedModel,Integer> TINTS = new MapMaker().weakKeys().makeMap();

  @Override
  public void update(ItemStackRenderState state, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext display, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    if (level == null && entity != null && entity.level() instanceof ClientLevel clientLevel) {
      level = clientLevel;
    }
    BakedModel override = BakedOverrides.of(model).findOverride(stack, level, entity, seed);
    BakedModel resolved = DisplayModel.resolve(override == null ? model : override, display);
    LayerRenderState layer = state.newLayer();
    if (stack.hasFoil()) {
      layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
    }
    ItemColor color = ItemColorRegistry.get(stack.getItem());
    if (color != null) {
      int size = TINTS.computeIfAbsent(resolved, OverridesItemModel::countTints);
      int[] tints = layer.prepareTintLayers(size);
      for (int i = 0; i < size; i++) {
        tints[i] = color.getColor(stack, i);
      }
    }
    layer.setupBlockModel(resolved, ItemBlockRenderTypes.getRenderType(stack));
  }

  /^? if >=1.21.11 {^/
  /^// items and blocks have their own atlas since this version
  private static net.minecraft.client.renderer.RenderType getRenderType(BakedModel model) {
    for (BakedQuad quad : model.getAllQuads()) {
      if (quad.sprite().atlasLocation().equals(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_ITEMS)) {
        return net.minecraft.client.renderer.Sheets.translucentItemSheet();
      }
    }
    return net.minecraft.client.renderer.Sheets.translucentBlockItemSheet();
  }
  ^//^?}^/

  /^* Counts the tints used by the quads of a model ^/
  private static int countTints(BakedModel model) {
    int size = 0;
    RandomSource random = RandomSource.create(42L);
    for (int i = -1; i < Direction.values().length; i++) {
      for (BakedQuad quad : model.getQuads(null, i == -1 ? null : Direction.from3DDataValue(i), random)) {
        size = Math.max(size, quad.getTintIndex() + 1);
      }
    }
    return size;
  }

  /^* Gets the model that any item is drawn with, the missing model if it does not use a baked one ^/
  public static BakedModel getModel(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    ItemStackRenderState state = new ItemStackRenderState();
    Minecraft minecraft = Minecraft.getInstance();
    minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.NONE, false, level, entity, seed);
    BakedModel model = state.isEmpty() ? null : state.layers[0].model;
    return model == null ? minecraft.getModelManager().getMissingModel() : model;
  }

  /^* Gets the model of an item without its overrides, the missing model if the item does not use this class ^/
  public static BakedModel getDefaultModel(ItemStack stack) {
    ModelManager manager = Minecraft.getInstance().getModelManager();
    ResourceLocation id = stack.get(DataComponents.ITEM_MODEL);
    return id != null && manager.getItemModel(id) instanceof OverridesItemModel item ? item.model : manager.getMissingModel();
  }

  /^*
   * Draws an item
   * @return  Model of the item, null if it has a renderer in code
   ^/
  @Nullable
  public static BakedModel render(ItemStack stack, ItemDisplayContext display, @Nullable Level level, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
    ItemStackRenderState state = new ItemStackRenderState();
    Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, display, false, level, null, 0);
    state.render(pose, buffer, light, overlay);
    return state.isEmpty() || state.layers[0].specialRenderer != null ? null : state.layers[0].model;
  }

  /^* Baked model that is replaced in some displays ^/
  public interface DisplayModel {
    /^* Gets the model to draw in the display, this same model for the default ^/
    BakedModel forDisplay(ItemDisplayContext display);

    /^* Gets the model of any baked model for the given display ^/
    static BakedModel resolve(BakedModel model, ItemDisplayContext display) {
      // the model of a display may be made of other models with displays
      while (model instanceof DisplayModel displayModel) {
        BakedModel next = displayModel.forDisplay(display);
        if (next == model) {
          break;
        }
        model = next;
      }
      return model;
    }
  }

  /^* Model in the file of the item, with the location of the model JSON ^/
  public record Unbaked(ResourceLocation model) implements ItemModel.Unbaked {
    public static final MapCodec<Unbaked> CODEC = ResourceLocation.CODEC.fieldOf("model").xmap(Unbaked::new, Unbaked::model);

    @Override
    public MapCodec<Unbaked> type() {
      return CODEC;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
      resolveOverrides(resolver, model, new HashSet<>());
    }

    /^* Finds the models of the overrides. Not done by the model itself as they often have it as their parent ^/
    private static void resolveOverrides(Resolver resolver, ResourceLocation id, Set<ResourceLocation> resolved) {
      if (resolved.add(id)) {
        for (ItemOverride override : ModelExtension.get(resolver.resolve(id)).overrides()) {
          resolveOverrides(resolver, override.model(), resolved);
        }
      }
    }

    @Override
    public ItemModel bake(BakingContext context) {
      return new OverridesItemModel(context.bake(model));
    }
  }
}
*///?}
