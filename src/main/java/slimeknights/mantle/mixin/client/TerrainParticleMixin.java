package slimeknights.mantle.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
//? if >=1.21.9 {
/*import net.minecraft.client.particle.SingleQuadParticle;
*///?} else {
import net.minecraft.client.particle.TextureSheetParticle;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.client.model.baked.DynamicModel;

/** Uses the texture of the block entity for the particles of blocks with a {@link DynamicModel} */
@Mixin(TerrainParticle.class)
abstract class TerrainParticleMixin extends /*? if >=1.21.9 {*//*SingleQuadParticle*//*?} else {*/TextureSheetParticle/*?}*/ {
  private TerrainParticleMixin(ClientLevel level, double x, double y, double z) {
    super(level, x, y, z/*? if >=1.21.9 {*//*, null*//*?}*/);
  }

  //? if <1.17 {
  /*@org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final
  private BlockState blockState;

  @Inject(method = "init(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/client/particle/TerrainParticle;", at = @At("HEAD"))
  private void mantle$setDynamicSprite(BlockPos pos, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<TerrainParticle> cir) {
    if (Minecraft.getInstance().getBlockRenderer().getBlockModel(blockState) instanceof DynamicModel model) {
      setSprite(model.getParticleIcon(DynamicModel.getRenderData(level, pos)));
    }
  }
  *///?} else {
  @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
  private void mantle$setDynamicSprite(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BlockState state, BlockPos pos, CallbackInfo ci) {
    if (Minecraft.getInstance().getBlockRenderer().getBlockModel(state) instanceof DynamicModel model) {
      setSprite(model.getParticleIcon(DynamicModel.getRenderData(level, pos)));
    }
  }
  //?}
}
