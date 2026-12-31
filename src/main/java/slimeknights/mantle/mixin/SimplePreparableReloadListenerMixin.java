package slimeknights.mantle.mixin;

//? if <1.17 {
/*import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.compat.condition.ResourceConditions;
import java.util.Map;

// Removes the files whose conditions do not match, once the tags are ready
@Mixin(SimplePreparableReloadListener.class)
abstract class SimplePreparableReloadListenerMixin {
  @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/SimplePreparableReloadListener;apply(Ljava/lang/Object;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V"))
  private void mantle$checkConditions(SimplePreparableReloadListener<?> listener, Object files, ResourceManager manager, ProfilerFiller profiler, Operation<Void> original) {
    if (listener instanceof SimpleJsonResourceReloadListener && files instanceof Map<?, ?> map) {
      map.values().removeIf(json -> json instanceof JsonElement element && element.isJsonObject() && !ResourceConditions.objectMatchesConditions(element.getAsJsonObject()));
    }
    original.call(listener, files, manager, profiler);
  }
}
*///?}
