package slimeknights.mantle.mixin.client;

//? if <1.18.2 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.block.entity.MantleBlockEntity;

// The game only reads the packets of its own block entities
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
  @Inject(method = "handleBlockEntityData", at = @At("RETURN"))
  private void mantle$loadBlockEntity(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
    if (packet.getType() == MantleBlockEntity.SYNC_TYPE && Minecraft.getInstance().level != null) {
      BlockEntity blockEntity = Minecraft.getInstance().level.getBlockEntity(packet.getPos());
      if (blockEntity instanceof MantleBlockEntity) {
        blockEntity.load(/^? if <1.17 {^//^blockEntity.getBlockState(), ^//^?}^/packet.getTag());
      }
    }
  }

  //? if <1.17 {
  /^@Inject(method = "handleUpdateTags", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagContainer;bindToGlobal()V", shift = At.Shift.AFTER))
  private void mantle$tagsLoaded(net.minecraft.network.protocol.game.ClientboundUpdateTagsPacket packet, CallbackInfo ci) {
    slimeknights.mantle.compat.event.CommonLifecycleEvents.TAGS_LOADED.invoker().onTagsLoaded(slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.defaultRegistryAccess(), true);
  }
  ^///?}
}
*///?}
