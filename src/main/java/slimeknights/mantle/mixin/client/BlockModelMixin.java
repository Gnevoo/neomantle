package slimeknights.mantle.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.client.model.baked.RenderTypeModel;
import slimeknights.mantle.client.model.geometry.BlockModelContext;
import slimeknights.mantle.client.model.geometry.ModelExtension;
import slimeknights.mantle.client.model.geometry.RootTransform;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;

import java.util.function.Function;

/** Bakes the models with a {@link ModelExtension} */
@Mixin(BlockModel.class)
abstract class BlockModelMixin implements ModelExtension.Holder {
  @Unique
  private ModelExtension mantle$extension = ModelExtension.EMPTY;

  @Shadow
  private ItemOverrides getItemOverrides(ModelBaker baker, BlockModel model) {
    throw new AssertionError();
  }

  @Override
  public ModelExtension mantle$getExtension() {
    return mantle$extension;
  }

  @Override
  public void mantle$setExtension(ModelExtension extension) {
    mantle$extension = extension;
  }

  @Unique
  private BlockModel mantle$self() {
    return (BlockModel)(Object)this;
  }

  @Inject(method = "resolveParents", at = @At("RETURN"))
  private void mantle$resolveGeometry(Function<ResourceLocation,UnbakedModel> resolver, CallbackInfo ci) {
    UnbakedGeometry geometry = ModelExtension.find(mantle$self(), ModelExtension::geometry);
    if (geometry != null) {
      geometry.resolveParents(resolver, new BlockModelContext(mantle$self()));
    }
  }

  /** Our geometry takes priority over generating the item from its layers, so do not let the caller find the generated root */
  @Inject(method = "getRootModel", at = @At("HEAD"), cancellable = true)
  private void mantle$getRootModel(CallbackInfoReturnable<BlockModel> cir) {
    if (mantle$extension.geometry() != null) {
      cir.setReturnValue(mantle$self());
    }
  }

  //? if >=1.21 {
  @WrapMethod(method = "bake(Lnet/minecraft/client/resources/model/ModelBaker;Lnet/minecraft/client/renderer/block/model/BlockModel;Ljava/util/function/Function;Lnet/minecraft/client/resources/model/ModelState;Z)Lnet/minecraft/client/resources/model/BakedModel;")
  private BakedModel mantle$bake(ModelBaker baker, BlockModel model, Function<Material,TextureAtlasSprite> spriteGetter, ModelState state, boolean guiLight3d, Operation<BakedModel> original) {
  //?} else {
  /*@WrapMethod(method = "bake(Lnet/minecraft/client/resources/model/ModelBaker;Lnet/minecraft/client/renderer/block/model/BlockModel;Ljava/util/function/Function;Lnet/minecraft/client/resources/model/ModelState;Lnet/minecraft/resources/ResourceLocation;Z)Lnet/minecraft/client/resources/model/BakedModel;")
  private BakedModel mantle$bake(ModelBaker baker, BlockModel model, Function<Material,TextureAtlasSprite> spriteGetter, ModelState state, ResourceLocation location, boolean guiLight3d, Operation<BakedModel> original) {
  *///?}
    BlockModel self = mantle$self();
    RootTransform transform = ModelExtension.find(self, ModelExtension::rootTransform);
    if (transform != null) {
      state = transform.apply(state);
    }
    UnbakedGeometry geometry = ModelExtension.find(self, ModelExtension::geometry);
    if (geometry != null) {
      return geometry.bake(new BlockModelContext(self), baker, spriteGetter, state, getItemOverrides(baker, model));
    }
    //? if >=1.21 {
    return RenderTypeModel.wrap(original.call(baker, model, spriteGetter, state, guiLight3d), ModelExtension.find(self, ModelExtension::renderType));
    //?} else {
    /*return RenderTypeModel.wrap(original.call(baker, model, spriteGetter, state, location, guiLight3d), ModelExtension.find(self, ModelExtension::renderType));
    *///?}
  }
}
