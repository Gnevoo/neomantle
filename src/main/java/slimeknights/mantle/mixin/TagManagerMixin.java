package slimeknights.mantle.mixin;

//? if <1.17 {
/*import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.compat.tag.OldTags;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

// Reads the tags that the game does not know
@Mixin(TagManager.class)
abstract class TagManagerMixin {
  @Inject(method = "reload", at = @At("HEAD"))
  private void mantle$loadTags(PreparableReloadListener.PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepareProfiler, ProfilerFiller applyProfiler, Executor prepareExecutor, Executor applyExecutor, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
    OldTags.load(manager);
  }
}
*///?}
