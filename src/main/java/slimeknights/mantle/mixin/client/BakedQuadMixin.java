package slimeknights.mantle.mixin.client;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import slimeknights.mantle.client.model.util.QuadTransforms.ColoredQuad;

/^* Keeps a color in the quads, as their vertices no longer have it ^/
@Mixin(BakedQuad.class)
abstract class BakedQuadMixin implements ColoredQuad {
  /^* Inverted, so a new quad has no color ^/
  @Unique
  private int mantle$invertedColor;

  @Override
  public int mantle$getColor() {
    return ~mantle$invertedColor;
  }

  @Override
  public void mantle$setColor(int argb) {
    mantle$invertedColor = ~argb;
  }
}
*///?}
