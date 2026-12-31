package slimeknights.mantle.mixin;

//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.util.RegistryCompat;

/^* Gives the blocks of our registers their name, so that properties can be shared between blocks ^/
@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {
  @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;effectiveDrops()Ljava/util/Optional;"))
  private void mantle$setId(BlockBehaviour.Properties properties, CallbackInfo info) {
    ResourceKey<Block> key = RegistryCompat.getCreating(Registries.BLOCK);
    if (key != null) {
      properties.setId(key);
    }
  }
}
*///?}
