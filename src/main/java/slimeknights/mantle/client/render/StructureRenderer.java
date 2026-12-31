package slimeknights.mantle.client.render;

//? if >=1.21.6 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
/^? if <26.1 {^/import net.minecraft.client.renderer.block.BlockRenderDispatcher;/^?}^/
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3x2f;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.screen.book.element.StructureElement;

import javax.annotation.Nullable;

/^* Draws the structures of the books. The screens are in 2D, so it draws them to a texture ^/
public class StructureRenderer extends PictureInPictureRenderer<StructureRenderer.State> {
  //? if <26.2 {
  public StructureRenderer(MultiBufferSource.BufferSource bufferSource) {
    super(bufferSource);
  }
  //?}

  @Override
  public Class<State> getRenderStateClass() {
    return State.class;
  }

  @Override
  protected float getTranslateY(int height, int guiScale) {
    return height / 2f;
  }

  @Override
  protected String getTextureLabel() {
    return "mantle structure";
  }

  @Override
  protected void renderToTexture(State state, PoseStack transform/^? if >=26.2 {^//^, net.minecraft.client.renderer.SubmitNodeCollector collector^//^?}^/) {
    StructureElement element = state.element;
    int length = element.renderInfo.structureLength;
    int width = element.renderInfo.structureWidth;
    int height = element.renderInfo.structureHeight;
    //? if >=26.1 {
    /^Minecraft minecraft = Minecraft.getInstance();
    //? if >=26.2 {
    /^¹SubmitBufferSource bufferSource = new SubmitBufferSource(collector);
    ¹^///?} else
    MultiBufferSource bufferSource = this.bufferSource;
    com.mojang.blaze3d.vertex.VertexConsumer consumer = bufferSource.getBuffer(MantleRenderTypes.TRANSLUCENT_FULLBRIGHT);
    net.fabricmc.fabric.api.client.renderer.v1.Renderer renderer = net.fabricmc.fabric.api.client.renderer.v1.Renderer.get();
    net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer blockRender = renderer.altModelBlockRenderer(true, false, minecraft.getBlockColors());
    net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter emitter = renderer.quadEmitter(quad -> {
      for (int i = 0; i < 4; i++) {
        quad.buffer(i, transform.last(), consumer);
      }
    });
    ^///?} else
    BlockRenderDispatcher blockRender = Minecraft.getInstance().getBlockRenderer();
    // the screen has Y down
    transform.scale(1, -1, -1);
    transform.mulPose(element.additionalTransform.getMatrix());
    transform.translate(length / -2f, height / -2f, width / -2f);
    try {
      for (int h = 0; h < height; h++) {
        for (int l = 0; l < length; l++) {
          for (int w = 0; w < width; w++) {
            BlockPos pos = new BlockPos(l, h, w);
            BlockState block = element.structureWorld.getBlockState(pos);
            if (!block.isAir()) {
              transform.pushPose();
              transform.translate(l, h, w);
              //? if >=26.1 {
              /^blockRender.tesselateBlock(emitter, 0, 0, 0, element.structureWorld, pos, block, minecraft.getModelManager().getBlockStateModelSet().get(block), block.getSeed(pos));
              ^///?} else {
              blockRender.renderBatched(block, pos, element.structureWorld, transform, this.bufferSource.getBuffer(MantleRenderTypes.TRANSLUCENT_FULLBRIGHT), false,
                                        blockRender.getBlockModel(block).collectParts(element.structureWorld.random));
              //?}
              transform.popPose();
            }
          }
        }
      }
      //? if >=26.2
      /^bufferSource.submit();^/
    } catch (RuntimeException e) {
      long now = System.currentTimeMillis();
      if (now > element.lastPrintedErrorTimeMs + 1000) {
        Mantle.logger.error("Failed to draw a structure", e);
        element.lastPrintedErrorTimeMs = now;
      }
    }
  }

  /^* Structure to draw and its place on the screen ^/
  public record State(StructureElement element, int x0, int y0, int x1, int y1, Matrix3x2f pose, @Nullable ScreenRectangle scissorArea) implements PictureInPictureRenderState {
    @Override
    public float scale() {
      return element.scale;
    }

    @Nullable
    @Override
    public ScreenRectangle bounds() {
      ScreenRectangle bounds = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformMaxBounds(pose);
      return scissorArea == null ? bounds : scissorArea.intersection(bounds);
    }
  }
}
*///?}
