package slimeknights.mantle.mixin.client;

//? if <1.19.3 {
/*import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Finds the textures of the signs of mods in their own folder, which the Fabric API does since the last ones of 1.19.2
@Mixin(Sheets.class)
public class SheetsMixin {
  @Inject(method = /^? if >=1.17 {^/"createSignMaterial"/^?} else {^//^"signTexture"^//^?}^/, at = @At("HEAD"), cancellable = true)
  private static void mantle$useNamespace(WoodType type, CallbackInfoReturnable<Material> cir) {
    if (type.name().indexOf(':') != -1) {
      ResourceLocation id = new ResourceLocation(type.name());
      cir.setReturnValue(new Material(Sheets.SIGN_SHEET, new ResourceLocation(id.getNamespace(), "entity/signs/" + id.getPath())));
    }
  }
}
*///?}
