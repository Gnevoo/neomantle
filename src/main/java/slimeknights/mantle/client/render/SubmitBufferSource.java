package slimeknights.mantle.client.render;

//? if >=1.21.9 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/^*
 * Since 1.21.9 the game sorts everything before drawing it. This keeps the vertices of the renderers
 * that write them directly, and hands them over in {@link #submit()}
 ^/
public final class SubmitBufferSource implements MultiBufferSource {
  private final SubmitNodeCollector collector;
  private final Map<RenderType,Recorder> buffers = new LinkedHashMap<>();

  public SubmitBufferSource(SubmitNodeCollector collector) {
    this.collector = collector;
  }

  @Override
  public VertexConsumer getBuffer(RenderType type) {
    return buffers.computeIfAbsent(type, t -> new Recorder());
  }

  /^* Hands over all vertices, call it once after drawing ^/
  public void submit() {
    // the position is already in the vertices
    PoseStack pose = new PoseStack();
    // the game draws the types of the same order in any order, but layers at the same place need to keep theirs
    int order = 0;
    for (Map.Entry<RenderType,Recorder> entry : buffers.entrySet()) {
      Recorder recorder = entry.getValue();
      if (!recorder.data.isEmpty()) {
        collector.order(order++).submitCustomGeometry(pose, entry.getKey(), (last, consumer) -> recorder.replay(consumer));
      }
    }
    buffers.clear();
  }

  /^* Draws an item, right away if the buffer is not one of these ^/
  public static ItemStackRenderState renderItem(ItemStack stack, ItemDisplayContext display, int light, int overlay, PoseStack pose, MultiBufferSource buffer, @Nullable Level level, int seed) {
    ItemStackRenderState state = new ItemStackRenderState();
    Minecraft minecraft = Minecraft.getInstance();
    minecraft.getItemModelResolver().updateForTopItem(state, stack, display, level, null, seed);
    if (buffer instanceof SubmitBufferSource source) {
      state.submit(pose, source.collector, light, overlay, 0);
    } else {
      /^? if >=26.2 {^/
      /^net.minecraft.client.renderer.SubmitNodeStorage storage = new net.minecraft.client.renderer.SubmitNodeStorage();
      state.submit(pose, storage, light, overlay, 0);
      /^¹? if >=26.3 {¹^/
      /^¹com.mojang.blaze3d.pipeline.RenderTarget target = minecraft.gameRenderer.mainRenderTarget();
      // the game has a single frame, which has to be closed before it can be prepared again
      try (FeatureRenderDispatcher.PreparedFrame frame = minecraft.gameRenderer.featureRenderDispatcher().prepareFrame(storage); com.mojang.renderpearl.api.commands.RenderPass pass = com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder().createRenderPass(
        () -> "Mantle item", /^²? if >=26.4 {²^//^²net.minecraft.client.renderer.RenderPassLayouts.COLOR_DEPTH, ²^//^²?}²^/target.getColorTextureView(), java.util.Optional.empty(), target.getDepthTextureView(), java.util.OptionalDouble.empty())) {
        com.mojang.blaze3d.systems.RenderSystem.bindDefaultUniforms(pass);
        FeatureRenderDispatcher.renderAllFeatures(pass, frame);
      }
      ¹^//^¹?} else {¹^/
      minecraft.gameRenderer.featureRenderDispatcher().renderAllFeatures(storage);
      /^¹?}¹^/
      ^//^?} else {^/
      FeatureRenderDispatcher dispatcher = minecraft.gameRenderer.getFeatureRenderDispatcher();
      state.submit(pose, dispatcher.getSubmitNodeStorage(), light, overlay, 0);
      dispatcher.renderAllFeatures();
      /^?}^/
    }
    return state;
  }

  /^* List of the calls to a vertex consumer ^/
  private static final class Recorder implements VertexConsumer {
    private static final int POSITION = 0, COLOR = 1, UV = 2, OVERLAY = 3, LIGHT = 4, NORMAL = 5, LINE_WIDTH = 6;

    private final FloatArrayList data = new FloatArrayList();

    private Recorder add(int call, float a, float b, float c, float d) {
      data.add(call);
      data.add(a);
      data.add(b);
      data.add(c);
      data.add(d);
      return this;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
      return add(POSITION, x, y, z, 0);
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
      return add(COLOR, red, green, blue, alpha);
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
      return add(UV, u, v, 0, 0);
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
      return add(OVERLAY, u, v, 0, 0);
    }

    /^? if >=26.3 {^/
    /^@Override
    public VertexConsumer setUv3(float u, float v) {
      return this;
    }

    ^//^?}^/
    @Override
    public VertexConsumer setUv2(int u, int v) {
      return add(LIGHT, u, v, 0, 0);
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
      return add(NORMAL, x, y, z, 0);
    }

    /^? if >=1.21.11 {^/
    /^@Override
    public VertexConsumer setColor(int color) {
      return setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, color >>> 24);
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
      return add(LINE_WIDTH, width, 0, 0, 0);
    }
    ^//^?}^/

    private void replay(VertexConsumer consumer) {
      float[] values = data.elements();
      for (int i = 0; i < data.size(); i += 5) {
        float a = values[i + 1], b = values[i + 2], c = values[i + 3], d = values[i + 4];
        switch ((int) values[i]) {
          case POSITION -> consumer.addVertex(a, b, c);
          case COLOR -> consumer.setColor((int) a, (int) b, (int) c, (int) d);
          case UV -> consumer.setUv(a, b);
          case OVERLAY -> consumer.setUv1((int) a, (int) b);
          case LIGHT -> consumer.setUv2((int) a, (int) b);
          /^? if >=1.21.11 {^/
          /^case LINE_WIDTH -> consumer.setLineWidth(a);
          ^//^?}^/
          default -> consumer.setNormal(a, b, c);
        }
      }
    }
  }
}
*///?}
