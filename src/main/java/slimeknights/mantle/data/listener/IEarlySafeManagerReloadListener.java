package slimeknights.mantle.data.listener;

import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Reloads from the resource manager with no preparation step, running early in the reload. Needed to work with some parts of models.
 * {@link #onReloadSafe(ResourceManager)} runs on the background executor, and the reload completes before other listeners apply.
 */
public interface IEarlySafeManagerReloadListener extends PreparableReloadListener {
  //? if >=1.21.9 {
  /*@Override
  default CompletableFuture<Void> reload(SharedState sharedState, Executor backgroundExecutor, PreparationBarrier stage, Executor gameExecutor) {
    return CompletableFuture.runAsync(() -> onReloadSafe(sharedState.resourceManager()), backgroundExecutor).thenCompose(stage::wait);
  }
  *///?} else {
  @Override
  default CompletableFuture<Void> reload(PreparationBarrier stage, ResourceManager resourceManager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
    return CompletableFuture.runAsync(() -> onReloadSafe(resourceManager), backgroundExecutor).thenCompose(stage::wait);
  }
  //?}

  /**
   * Handles the resource manager reload
   * @param resourceManager  Resource manager
   */
  void onReloadSafe(ResourceManager resourceManager);
}
