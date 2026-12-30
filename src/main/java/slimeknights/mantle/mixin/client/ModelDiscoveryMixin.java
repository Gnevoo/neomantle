package slimeknights.mantle.mixin.client;

//? if >=1.21.5 {
/*import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.client.model.geometry.BlockModelContext;
import slimeknights.mantle.client.model.geometry.ModelBaking;
import slimeknights.mantle.client.model.geometry.ModelExtension;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.item.ItemOverride;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/^* Discovers model dependencies declared by {@link ModelExtension} (custom geometry parents and item overrides). ^/
@Mixin(ModelDiscovery.class)
abstract class ModelDiscoveryMixin {
  @Shadow @Final
  private Object2ObjectMap<ResourceLocation, ModelDiscovery.ModelWrapper> modelWrappers;
  @Shadow @Final
  private Queue<ModelDiscovery.ModelWrapper> parentDiscoveryQueue;

  @Shadow
  private ModelDiscovery.ModelWrapper getOrCreateModel(ResourceLocation id) {
    throw new AssertionError();
  }

  @Shadow
  private void discoverDependencies(List<ModelDiscovery.ModelWrapper> list) {
    throw new AssertionError();
  }

  @Inject(method = "resolve", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelDiscovery;propagateValidity(Ljava/util/List;)V"))
  private void mantle$resolveExtensions(CallbackInfoReturnable<Map<ResourceLocation, ResolvedModel>> cir, @Local List<ModelDiscovery.ModelWrapper> list) {
    Set<ResolvedModel> visited = new HashSet<>();
    ModelBaking.Resolver resolver = id -> {
      ResolvedModel resolved = getOrCreateModel(id);
      discoverDependencies(list);
      return resolved;
    };
    boolean added;
    do {
      added = false;
      for (ResolvedModel model : new ArrayList<>(modelWrappers.values())) {
        if (visited.add(model)) {
          added = true;
          for (ItemOverride override : ModelExtension.get(model.wrapped()).overrides()) {
            resolver.resolve(override.model());
          }
          UnbakedGeometry geometry = ModelExtension.find(model, ModelExtension::geometry);
          if (geometry != null) {
            geometry.resolveParents(resolver, new BlockModelContext(model));
          }
        }
      }
      if (!parentDiscoveryQueue.isEmpty()) {
        discoverDependencies(list);
        added = true;
      }
    } while (added);
  }
}
*///?}
