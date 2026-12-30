package slimeknights.mantle.mixin.client;

//? if >=26.1 {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import slimeknights.mantle.client.model.util.QuadTransforms;

/^* Color and light of our quads, vanilla ones do not have them ^/
@Mixin(BakedQuad.class)
abstract class BakedQuadMixin implements QuadTransforms.VertexData {
  @Unique
  private int mantle$color = -1;
  @Unique
  private int mantle$luminosity;

  @Override
  public int mantle$getColor() {
    return mantle$color;
  }

  @Override
  public void mantle$setColor(int argb) {
    mantle$color = argb;
  }

  @Override
  public int mantle$getLuminosity() {
    return mantle$luminosity;
  }

  @Override
  public void mantle$setLuminosity(int luminosity) {
    mantle$luminosity = luminosity;
  }
}
*///?}
