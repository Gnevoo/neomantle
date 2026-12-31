package slimeknights.mantle.client.screen.book.element;

//? if >=1.21 {
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//?}
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
/*? if <26.1 {*/import net.minecraft.client.renderer.block.BlockRenderDispatcher;/*?}*/
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
//? if >=1.19.3
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import slimeknights.mantle.client.book.structure.StructureInfo;
import slimeknights.mantle.client.book.structure.level.TemplateLevel;
import slimeknights.mantle.client.render.MantleRenderTypes;
import slimeknights.mantle.client.screen.book.BookScreen;

import java.util.List;
import java.util.stream.IntStream;

public class StructureElement extends SizedBookElement {

  public boolean canTick = false;

  public float scale = 50f;
  public float transX = 0;
  public float transY = 0;
  public Transformation additionalTransform;
  public final StructureInfo renderInfo;
  public final TemplateLevel structureWorld;

  public long lastStep = -1;
  public long lastPrintedErrorTimeMs = -1;

  public StructureElement(int x, int y, int width, int height, StructureTemplate template, List<StructureTemplate.StructureBlockInfo> structure) {
    super(x, y, width, height);

    int[] size = {template.getSize().getX(), template.getSize().getY(), template.getSize().getZ()};

    this.scale = 100f / (float) IntStream.of(size).max().getAsInt();

    float sx = (float) width / (float) BookScreen.PAGE_WIDTH;
    float sy = (float) height / (float) BookScreen.PAGE_HEIGHT;

    this.scale *= Math.min(sx, sy);

    this.renderInfo = new StructureInfo(structure);

    this.structureWorld = new TemplateLevel(structure, renderInfo);

    this.transX = x + width / 2F;
    this.transY = y + height / 2F;

    this.additionalTransform = new Transformation(null, /*? if <1.17 {*//*slimeknights.mantle.compat.client.OldMatrix.fromYXZ(0, (float)(25 * Math.PI / 180f), 0)*//*?} elif <1.19.3 {*//*Quaternionf.fromYXZ(0, (float)(25 * Math.PI / 180f), 0)*//*?} else {*/new Quaternionf().rotateYXZ(0, (float)(25 * Math.PI / 180f), 0)/*?}*/, null, /*? if <1.17 {*//*slimeknights.mantle.compat.client.OldMatrix.fromYXZ((float)(-45 * Math.PI / 180f), 0, 0)*//*?} elif <1.19.3 {*//*Quaternionf.fromYXZ((float)(-45 * Math.PI / 180f), 0, 0)*//*?} else {*/new Quaternionf().rotateYXZ((float)(-45 * Math.PI / 180f), 0, 0)/*?}*/);
  }

  @Override
  public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, Font fontRenderer) {
    //? if >=1.21.6 {
    /*updateStep();
    // a sphere around the structure, so it fits with any rotation
    int length = this.renderInfo.structureLength;
    int height = this.renderInfo.structureHeight;
    int width = this.renderInfo.structureWidth;
    int radius = net.minecraft.util.Mth.ceil(this.scale * Math.sqrt(length * length + height * height + width * width) / 2) + 1;
    int x = Math.round(this.transX);
    int y = Math.round(this.transY);
    graphics.guiRenderState.submitPicturesInPictureState(new slimeknights.mantle.client.render.StructureRenderer.State(this, x - radius, y - radius, x + radius, y + radius, new org.joml.Matrix3x2f(graphics.pose()), graphics.scissorStack.peek()));
    *///?} else {
    //? if >=1.21 {
    // 1.21: ByteBufferBuilder owns native memory and must be closed, else it leaks every frame this page renders
    ByteBufferBuilder byteBuffer = new ByteBufferBuilder(256);
    //?} else {
    /*// owns native memory and must be released, else it leaks every frame this page renders
    com.mojang.blaze3d.vertex.BufferBuilder byteBuffer = new com.mojang.blaze3d.vertex.BufferBuilder(256);
    *///?}
    MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate(byteBuffer);
    PoseStack transform = graphics.pose();
    PoseStack.Pose lastEntryBeforeTry = transform.last();

    try {
      updateStep();

      int structureLength = this.renderInfo.structureLength;
      int structureWidth = this.renderInfo.structureWidth;
      int structureHeight = this.renderInfo.structureHeight;

      transform.pushPose();

      final BlockRenderDispatcher blockRender = Minecraft.getInstance().getBlockRenderer();

      transform.translate(this.transX, this.transY, Math.max(structureHeight, Math.max(structureWidth, structureLength)));
      transform.scale(this.scale, -this.scale, 1);
      transform.pushPose();
      //? if >=1.20.5 {
      transform.mulPose(this.additionalTransform.getMatrix());
      //?} else {
      /*transform.mulPoseMatrix(this.additionalTransform.getMatrix());
      *///?}

      transform.translate(structureLength / -2f, structureHeight / -2f, structureWidth / -2f);

      for (int h = 0; h < structureHeight; h++) {
        for (int l = 0; l < structureLength; l++) {
          for (int w = 0; w < structureWidth; w++) {
            BlockPos pos = new BlockPos(l, h, w);
            BlockState state = this.structureWorld.getBlockState(pos);

            if (!state.isAir()) {
              transform.pushPose();
              transform.translate(l, h, w);

              //? if >=1.21.5 {
              /*blockRender.renderBatched(state, pos, structureWorld, transform,
                buffer.getBuffer(MantleRenderTypes.TRANSLUCENT_FULLBRIGHT), false,
                blockRender.getBlockModel(state).collectParts(structureWorld.random));
              *///?} else {
              blockRender.renderBatched(state, pos, structureWorld, transform,
                buffer.getBuffer(MantleRenderTypes.TRANSLUCENT_FULLBRIGHT), false, structureWorld.random);
              //?}

              transform.popPose();
            }
          }
        }
      }

      transform.popPose();
      transform.popPose();

    } catch (Exception e) {
      final long now = System.currentTimeMillis();

      if (now > this.lastPrintedErrorTimeMs + 1000) {
        e.printStackTrace();
        this.lastPrintedErrorTimeMs = now;
      }

      while (lastEntryBeforeTry != transform.last())
        transform.popPose();
    }

    buffer.endBatch();
    //? if >=1.21 {
    byteBuffer.close();
    //?} else if >=1.20.3 {
    /*byteBuffer.release();
    *///?}
    //?}
  }

  /** Shows the next block if the animation is on */
  private void updateStep() {
    long currentTime = System.currentTimeMillis();

    if (this.lastStep < 0)
      this.lastStep = currentTime;
    else if (this.canTick && currentTime - this.lastStep > 200) {
      this.renderInfo.step();
      this.lastStep = currentTime;
    }

    if (!this.canTick) {
      this.renderInfo.reset();
    }
  }

  @Override
  public void mouseDragged(double clickX, double clickY, double mouseX, double mouseY, double lastX, double lastY, int button) {
    double dx = mouseX - lastX;
    double dy = mouseY - lastY;
    this.additionalTransform = forRotation(dx * 80D / 104, dy * 0.8).compose(this.additionalTransform);
  }

  private Transformation forRotation(double rX, double rY) {
    Vector3f axis = new Vector3f((float) rY, (float) rX, 0);
    float dot = axis.dot(axis);
    if (dot < Float.MIN_NORMAL) {
      return Transformation.identity();
    }

    float angle = (float) (Math.sqrt(axis.dot(axis)) * Math.PI / 180f);
    axis.normalize();
    return new Transformation(null, /*? if <1.19.3 {*//*new Quaternionf(axis, angle, false)*//*?} else {*/new Quaternionf(new AxisAngle4f(angle, axis))/*?}*/, null, null);
  }
}
