package slimeknights.mantle.compat.client;

//? if <1.17 {
/*import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

// Makes the renderer of a block entity, as the class that the game has since 1.17
@FunctionalInterface
public interface BlockEntityRendererProvider<T extends BlockEntity> {
  BlockEntityRenderer<T> create(Context context);

  record Context(BlockEntityRenderDispatcher dispatcher) {
    public BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
      return dispatcher;
    }
  }
}
*///?}
