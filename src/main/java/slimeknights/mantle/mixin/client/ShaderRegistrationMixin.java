package slimeknights.mantle.mixin.client;

//? if (>=1.17 <1.18.2) || (>=1.19 <1.19.3) {
/*import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.datafixers.util.Pair;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.compat.client.CoreShaderRegistrationCallback;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

// Loads the shaders of the mods along with those of the game
@Mixin(GameRenderer.class)
abstract class ShaderRegistrationMixin {
  @Inject(method = "reloadShaders", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false, ordinal = 0))
  private void mantle$registerShaders(ResourceManager resources, CallbackInfo ci, @Local(ordinal = 1) List<Pair<ShaderInstance, Consumer<ShaderInstance>>> shaders) throws IOException {
    CoreShaderRegistrationCallback.EVENT.invoker().registerShaders((id, format, loadCallback) ->
      shaders.add(Pair.of(CoreShaderRegistrationCallback.create(resources, id, format), loadCallback)));
  }
}
*///?}
