package slimeknights.mantle.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
//? if <1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
/*? if <26.1 {*/import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;/*?}*/
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
//? if >=1.19.3
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.book.BookLoader;
import slimeknights.mantle.client.book.repository.FileRepository;
import slimeknights.mantle.client.hud.GaugeTooltip;
import slimeknights.mantle.client.hud.OffhandCooldownIndicator;
import slimeknights.mantle.client.model.MantleModels;
import slimeknights.mantle.client.model.TextureColorHelper;
import slimeknights.mantle.client.model.TextureMapManager;
import slimeknights.mantle.client.model.util.ModelHelper;
import slimeknights.mantle.client.network.ClientNetwork;
import slimeknights.mantle.client.render.FluidModel;
import slimeknights.mantle.client.render.MantleFluidRenderHandler;
import slimeknights.mantle.client.render.MantleShaders;
import slimeknights.mantle.client.render.RenderItem;
import slimeknights.mantle.command.client.MantleClientCommand;
import slimeknights.mantle.config.ConfigSync;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.fluid.texture.FluidTextureManager;
import slimeknights.mantle.fluid.tooltip.FluidTooltipHandler;
import slimeknights.mantle.network.MantleNetwork;
import slimeknights.mantle.registration.MantleRegistrations;

/** Entry point of Mantle on the client */
public class MantleClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientNetwork.registerReceivers(MantleNetwork.INSTANCE);
    //? if >=1.21.2 {
    /*net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(slimeknights.mantle.recipe.helper.RecipeSync.Payload.TYPE, (payload, context) -> slimeknights.mantle.recipe.helper.RecipeSync.handle(payload));
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(slimeknights.mantle.recipe.helper.RecipeSync::clear));
    *///?}
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ConfigSync.clear());
    MantleClientCommand.init();

    // resource packs
    ReloadListeners.resources(Mantle.getResource("texture_names"), ModelHelper.LISTENER);
    ReloadListeners.resources(Mantle.getResource("books"), new BookLoader());
    ReloadListeners.resources(Mantle.getResource("block_fluids"), FluidModel.REGISTRY);
    ReloadListeners.resources(Mantle.getResource("block_items"), RenderItem.REGISTRY);
    ReloadListeners.resources(Mantle.getResource("block_state_items"), RenderItem.STATE_REGISTRY);
    ReloadListeners.resources(Mantle.getResource("texture_colors"), TextureColorHelper.RELOAD_LISTENER);
    ResourceColorManager.init();
    TextureMapManager.init();
    FluidTooltipHandler.init();
    FluidTextureManager.init();
    BookLoader.registerBook(Mantle.getResource("test"), new FileRepository(Mantle.getResource("books/test")));

    // rendering
    MantleModels.init();
    //? if >=26.1
    /*net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry.register(context -> new slimeknights.mantle.client.render.StructureRenderer(/^? if <26.2 {^/context.bufferSource()/^?}^/));*/
    //? if >=1.21.6 <26.1
    /*net.fabricmc.fabric.api.client.rendering.v1.SpecialGuiElementRegistry.register(context -> new slimeknights.mantle.client.render.StructureRenderer(context.vertexConsumers()));*/
    //? if >=1.21.5 {
    /*// register Mantle render pipelines before the first shader reload
    java.util.Objects.requireNonNull(slimeknights.mantle.client.render.MantleRenderTypes.TRANSLUCENT_FULLBRIGHT);
    // Block.appendHoverText was removed in 1.21.5, forward RetexturedBlock tooltips through ItemTooltipCallback
    net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
      if (stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem && blockItem.getBlock() instanceof slimeknights.mantle.block.RetexturedBlock block) {
        block.appendHoverText(stack, context, lines, flag);
      }
    });
    *///?} elif <1.21.2 {
    MantleShaders.init();
    //?}
    MantleFluidRenderHandler.registerAll();
    //? if <1.17 {
    /*net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(slimeknights.mantle.compat.tag.OldTags.PACKET, (client, handler, buffer, sender) -> client.execute(slimeknights.mantle.compat.tag.OldTags.read(buffer)));
    *///?}
    //? if <1.19.3 {
    /*// the atlas has every texture of these folders since 1.19.3, before that only the ones that the vanilla models name
    net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback.event(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).register((atlas, registry) -> {
      slimeknights.mantle.compat.resource.FileToIdConverter textures = new slimeknights.mantle.compat.resource.FileToIdConverter("textures", ".png");
      for (String folder : new String[] {"textures/block", "textures/item", "textures/fluid"}) {
        net.minecraft.client.Minecraft.getInstance().getResourceManager().listResources(folder, file -> file.getPath().endsWith(".png")).keySet()
          .forEach(file -> registry.register(textures.fileToId(file)));
      }
    });
    *///?}
    //? if >=26.4 {
    /*registerRenderer(MantleRegistrations.SIGN.get(), SignRenderer::new);
    registerRenderer(MantleRegistrations.HANGING_SIGN.get(), HangingSignRenderer::new);
    *///?} else {
    BlockEntityRenderers.register(MantleRegistrations.SIGN.get(), /*? if <1.17 {*//*context -> new SignRenderer(context.getBlockEntityRenderDispatcher())*//*?} else {*/SignRenderer::new/*?}*/);
    //? if >=1.19.3
    BlockEntityRenderers.register(MantleRegistrations.HANGING_SIGN.get(), HangingSignRenderer::new);
    //?}
    //? if >=26.4 {
    /*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(Mantle.getResource("overlay"), graphics -> {
    *///?} elif >=26.1 {
    /*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(Mantle.getResource("overlay"), (graphics, tickCounter) -> {
    *///?} elif <1.20 {
    /*HudRenderCallback.EVENT.register((poseStack, tickCounter) -> {
      GuiGraphics graphics = new GuiGraphics(poseStack);
    *///?} else {
    HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
    //?}
      OffhandCooldownIndicator.render(graphics);
      GaugeTooltip.render(graphics);
    });
  }

  //? if >=26.4 {
  /*/^* Registers the renderer of a block entity with the name of its type ^/
  public static <T extends net.minecraft.world.level.block.entity.BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerRenderer(net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type, net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<T, S> renderer) {
    net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, java.util.Objects.requireNonNull(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), renderer);
  }
  *///?}
}
