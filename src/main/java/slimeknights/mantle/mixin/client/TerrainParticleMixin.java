package slimeknights.mantle.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.client.model.baked.DynamicModel;

/** Uses the texture of the block entity for the particles of blocks with a {@link DynamicModel} */
@Mixin(TerrainParticle.class)
abstract class TerrainParticleMixin extends TextureSheetParticle {
  private TerrainParticleMixin(ClientLevel level, double x, double y, double z) {
    super(level, x, y, z);
  }

  @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
  private void mantle$setDynamicSprite(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BlockState state, BlockPos pos, CallbackInfo ci) {
    if (Minecraft.getInstance().getBlockRenderer().getBlockModel(state) instanceof DynamicModel model) {
      setSprite(model.getParticleIcon(DynamicModel.getRenderData(level, pos)));
    }
  }
}
