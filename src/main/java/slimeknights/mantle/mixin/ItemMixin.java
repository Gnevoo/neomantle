package slimeknights.mantle.mixin;

//? if >=1.21.2 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.util.RegistryCompat;

/^* Gives the items of our registers their name, so that properties can be shared between items ^/
@Mixin(Item.class)
public class ItemMixin {
  @Inject(method = "<init>", at = @At(value = "INVOKE", /^? if >=26.4 {^//^target = "Lnet/minecraft/world/item/Item$Properties;itemIdOrThrow()Lnet/minecraft/resources/ResourceKey;", ordinal = 0^//^?} else {^/target = "Lnet/minecraft/world/item/Item$Properties;effectiveDescriptionId()Ljava/lang/String;"/^?}^/))
  private void mantle$setId(Item.Properties properties, CallbackInfo info) {
    ResourceKey<Item> key = RegistryCompat.getCreating(Registries.ITEM);
    if (key != null) {
      properties.setId(key);
    }
  }

  //? if >=26.4 {
  /^@ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/DependantName;get(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"))
  private Object mantle$useBlockName(Object original) {
  ^///?} else {
  @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item$Properties;effectiveDescriptionId()Ljava/lang/String;"))
  private String mantle$useBlockName(String original) {
  //?}
    ResourceKey<Item> key = RegistryCompat.getCreating(Registries.ITEM);
    return key != null && (Object)this instanceof BlockItem ? key.location().toLanguageKey("block") : original;
  }
}
*///?} elif <1.20.5 {
/*import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.mantle.compat.component.ItemComponentHolder;

@Mixin(Item.class)
public abstract class ItemMixin implements ItemComponentHolder {
}
*///?}
