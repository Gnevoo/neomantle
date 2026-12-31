package slimeknights.mantle.mixin;

//? if <1.18.2 {
/*import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.compat.event.CommonLifecycleEvents;

// Sends our data before the recipes and the tags of the game
@Mixin(PlayerList.class)
abstract class PlayerListMixin {
  @Inject(method = "placeNewPlayer", at = @At(value = "NEW", target = "net/minecraft/network/protocol/game/ClientboundUpdateRecipesPacket"))
  private void mantle$playerJoined(Connection connection, ServerPlayer player, CallbackInfo ci) {
    CommonLifecycleEvents.SYNC_DATA_PACK_CONTENTS.invoker().onSyncDataPackContents(player, true);
  }

  @Inject(method = "reloadResources", at = @At(value = "NEW", target = "net/minecraft/network/protocol/game/ClientboundUpdateTagsPacket"))
  private void mantle$dataPacksReloaded(CallbackInfo ci) {
    for (ServerPlayer player : ((PlayerList)(Object)this).getPlayers()) {
      CommonLifecycleEvents.SYNC_DATA_PACK_CONTENTS.invoker().onSyncDataPackContents(player, false);
    }
  }
}
*///?}
