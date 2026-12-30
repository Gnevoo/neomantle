package slimeknights.mantle.client.model.item;

//? if >=1.21.4 {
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
