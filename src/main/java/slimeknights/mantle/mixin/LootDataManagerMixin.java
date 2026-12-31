package slimeknights.mantle.mixin;

//? if <1.20 {
/*import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.storage.loot.LootTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.loot.LootTableInjector;

import java.util.Map;

/^* Runs the loot injectors, as Fabric API has no event for it in Minecraft 1.19. The priority makes it run after the changes of Fabric API ^/
@Mixin(value = LootTables.class, priority = 1500)
abstract class LootDataManagerMixin {
  @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("TAIL"))
  private void mantle$injectLoot(Map<ResourceLocation, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler, CallbackInfo ci) {
    LootTableInjector.INSTANCE.onLootTablesLoaded(manager, (LootTables) (Object) this);
  }
}
*///?} elif <1.20.2 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.storage.loot.LootDataManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.loot.LootTableInjector;

import java.util.concurrent.CompletableFuture;

/^* Runs the loot injectors, as Fabric API has no event for it in Minecraft 1.20. The priority makes it run after the changes of Fabric API ^/
@Mixin(value = LootDataManager.class, priority = 1500)
abstract class LootDataManagerMixin {
  @ModifyReturnValue(method = "reload", at = @At("RETURN"))
  private CompletableFuture<Void> mantle$injectLoot(CompletableFuture<Void> original, @Local(argsOnly = true) ResourceManager manager) {
    return original.thenRun(() -> LootTableInjector.INSTANCE.onLootTablesLoaded(manager, (LootDataManager) (Object) this));
  }
}
*///?}
