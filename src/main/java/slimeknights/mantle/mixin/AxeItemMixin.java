package slimeknights.mantle.mixin;

//? if >=26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.block.StrippableLogBlock;

/^* Lets axes strip {@link StrippableLogBlock} ^/
@Mixin(BlockTransformer.class)
abstract class AxeItemMixin {
  @WrapOperation(method = "transformBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider;getOptionalState(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
  private BlockState mantle$getStripped(BlockStateProvider provider, LevelAccessor level, RandomSource random, BlockPos pos, Operation<BlockState> original, @Local BlockTransformer.BlockTransformData data) {
    //? if >=26.4 {
    /^if (data.sound().isPresent() && data.sound().get().value() == SoundEvents.AXE_STRIP.value()) {
    ^///?} else
    if (data.sound().value() == SoundEvents.AXE_STRIP.value()) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof StrippableLogBlock log) {
        return log.getStripped(state);
      }
    }
    return original.call(provider, level, random, pos);
  }
}
*///?} elif <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.block.StrippableLogBlock;

/^* Lets axes strip {@link StrippableLogBlock}, the game only changes the block and keeps the axis ^/
@Mixin(AxeItem.class)
abstract class AxeItemMixin {
  @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
  private void mantle$strip(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof StrippableLogBlock log) {
      Player player = context.getPlayer();
      level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
      if (!level.isClientSide) {
        level.setBlock(pos, log.getStripped(state), 11);
        if (player != null) {
          context.getItemInHand().hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(context.getHand()));
        }
      }
      cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
    }
  }
}
*///?} else {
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
//?}
