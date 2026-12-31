package slimeknights.mantle.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Block entity renderer that draws from the block entity itself in all Minecraft versions */
//? if <1.17 {
/*public abstract class DirectBlockEntityRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {
  protected DirectBlockEntityRenderer() {
    super(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.instance);
  }
*///?} else {
public interface DirectBlockEntityRenderer<T extends BlockEntity> extends BlockEntityRenderer<T/*? if >=1.21.9 {*//*, DirectBlockEntityRenderer.State<T>*//*?}*/> {
//?}
  //? if >=1.21.5 {
  /*/^* Draws the block entity ^/
  void render(T blockEntity, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light, int overlay, net.minecraft.world.phys.Vec3 cameraPos);
  *///?} else {
  @Override
  /*? if <1.17 {*//*public abstract *//*?}*/void render(T blockEntity, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light, int overlay);
  //?}

  //? if >=1.21.9 {
  /*@Override
  default State<T> createRenderState() {
    return new State<>();
  }

  @Override
  default void extractRenderState(T blockEntity, State<T> state, float partialTicks, net.minecraft.world.phys.Vec3 cameraPos, @javax.annotation.Nullable net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
    BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPos, crumbling);
    state.blockEntity = blockEntity;
    state.partialTicks = partialTicks;
    state.cameraPos = cameraPos;
  }

  @Override
  default void submit(State<T> state, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
    if (state.blockEntity != null) {
      SubmitBufferSource buffer = new SubmitBufferSource(collector);
      render(state.blockEntity, state.partialTicks, pose, buffer, state.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, state.cameraPos);
      buffer.submit();
    }
  }

  /^* Keeps the block entity until it is drawn in the same frame ^/
  class State<T extends BlockEntity> extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState {
    @javax.annotation.Nullable
    private T blockEntity;
    private float partialTicks;
    private net.minecraft.world.phys.Vec3 cameraPos = net.minecraft.world.phys.Vec3.ZERO;
  }
  *///?}
}
