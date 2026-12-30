package slimeknights.mantle.client.render;

//? if >=26.2 {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;

/^*
 * Gives the vertex consumer for each render type. Minecraft removed its own interface in 26.2, renderers that write
 * vertices directly go on using this one, see {@link SubmitBufferSource}
 ^/
@FunctionalInterface
public interface MultiBufferSource {
  VertexConsumer getBuffer(RenderType type);
}
*///?}
