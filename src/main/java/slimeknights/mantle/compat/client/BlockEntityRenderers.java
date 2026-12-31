package slimeknights.mantle.compat.client;

//? if <1.17 {
/*import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

// Registers renderers of block entities, as the class that the game has since 1.17
public final class BlockEntityRenderers {
  private BlockEntityRenderers() {}

  @SuppressWarnings("unchecked")
  public static <T extends BlockEntity> void register(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
    BlockEntityRendererRegistry.INSTANCE.register((BlockEntityType<T>)type, dispatcher -> (BlockEntityRenderer<T>)provider.create(new BlockEntityRendererProvider.Context(dispatcher)));
  }
}
*///?}
