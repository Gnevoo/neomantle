package slimeknights.mantle.mixin;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.block.StrippableLogBlock;

import java.util.Optional;

/** Lets axes strip {@link StrippableLogBlock} */
@Mixin(AxeItem.class)
abstract class AxeItemMixin {
  @Inject(method = "getStripped", at = @At("HEAD"), cancellable = true)
  private void mantle$getStripped(BlockState state, CallbackInfoReturnable<Optional<BlockState>> cir) {
    if (state.getBlock() instanceof StrippableLogBlock log) {
      cir.setReturnValue(Optional.of(log.getStripped(state)));
    }
  }
}
