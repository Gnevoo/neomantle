package slimeknights.mantle.registration.deferred;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import slimeknights.mantle.registration.RegistryEntry;

/**
 * Deferred register for menu types that receive data from the server when they open
 */
@SuppressWarnings("unused")
public class MenuTypeDeferredRegister extends DeferredRegisterWrapper<MenuType<?>> {

  public MenuTypeDeferredRegister(String modID) {
    super(Registries.MENU, modID);
  }

  /**
   * Registers a menu that opens for a block. The block entity must implement {@link net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory} for a block position.
   * @param name     Menu name
   * @param factory  Creates the menu on the client from the window ID, the player inventory and the position
   * @param <C>      Menu type
   * @return  Handle to the menu type
   */
  //? if >=1.20.5 {
  public <C extends AbstractContainerMenu> RegistryEntry<MenuType<?>, MenuType<C>> register(String name, ExtendedScreenHandlerType.ExtendedFactory<C,BlockPos> factory) {
    return register(name, factory, BlockPos.STREAM_CODEC);
  }

  /**
   * Registers a menu that receives custom data when it opens
   * @param name     Menu name
   * @param factory  Creates the menu on the client from the window ID, the player inventory and the data
   * @param codec    Codec for the data
   * @param <C>      Menu type
   * @param <D>      Data type
   * @return  Handle to the menu type
   */
  public <C extends AbstractContainerMenu, D> RegistryEntry<MenuType<?>, MenuType<C>> register(String name, ExtendedScreenHandlerType.ExtendedFactory<C,D> factory, StreamCodec<? super RegistryFriendlyByteBuf,D> codec) {
    return register.register(name, () -> new ExtendedScreenHandlerType<>(factory, codec));
  }
  //?} else {
  /*@FunctionalInterface
  public interface ExtendedFactory<C extends AbstractContainerMenu, D> {
    C create(int syncId, net.minecraft.world.entity.player.Inventory inventory, D data);
  }

  public <C extends AbstractContainerMenu> RegistryEntry<MenuType<?>, MenuType<C>> register(String name, ExtendedFactory<C, BlockPos> factory) {
    return register(name, factory, BlockPos.STREAM_CODEC);
  }

  public <C extends AbstractContainerMenu, D> RegistryEntry<MenuType<?>, MenuType<C>> register(String name, ExtendedFactory<C, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> codec) {
    return register.register(name, () -> new ExtendedScreenHandlerType<>((syncId, inv, buf) -> {
      RegistryFriendlyByteBuf regBuf = RegistryFriendlyByteBuf.wrap(buf, inv.player.level().registryAccess());
      return factory.create(syncId, inv, codec.decode(regBuf));
    }));
  }
  *///?}
}
