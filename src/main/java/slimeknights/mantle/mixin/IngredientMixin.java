//? if >=1.21.2 {
/*package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.util.RegistryCompat;

/^* Lets clients read the ingredients of our recipes, Minecraft and Fabric API no longer send recipes since Minecraft 1.21.2 ^/
@Mixin(Ingredient.class)
public abstract class IngredientMixin {
  @Mutable
  @Shadow
  @Final
  public static StreamCodec<RegistryFriendlyByteBuf,Ingredient> CONTENTS_STREAM_CODEC;

  /^*
   * Fabric API replaces custom ingredients with stone if the client did not say that it knows them, and the clients of some versions
   * never say it. Anyone receiving our ingredients has the same mods, so always send them, with the format Fabric API reads.
   ^/
  @Inject(method = "<clinit>", at = @At("TAIL"))
  private static void mantle$sendCustomIngredients(CallbackInfo ci) {
    StreamCodec<RegistryFriendlyByteBuf,Ingredient> original = CONTENTS_STREAM_CODEC;
    CONTENTS_STREAM_CODEC = StreamCodec.of((buffer, ingredient) -> {
      CustomIngredient custom = ingredient.getCustomIngredient();
      if (custom == null) {
        original.encode(buffer, ingredient);
      } else {
        buffer.writeVarInt(-1);
        buffer.writeResourceLocation(custom.getSerializer().getIdentifier());
        mantle$encode(buffer, custom, custom.getSerializer());
      }
    }, original);
  }

  @Unique
  @SuppressWarnings("unchecked")
  private static <T extends CustomIngredient> void mantle$encode(RegistryFriendlyByteBuf buffer, CustomIngredient ingredient, CustomIngredientSerializer<T> serializer) {
    serializer.getPacketCodec().encode(buffer, (T) ingredient);
  }

  /^*
   * Ingredients are sent as the name of their tag since Minecraft 1.21.2, and reading one that does not exist disconnects the player.
   * Our recipes may use tags that only exist with other mods, those are read as empty.
   ^/
  @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/codec/ByteBufCodecs;holderSet(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/network/codec/StreamCodec;"))
  private static StreamCodec<RegistryFriendlyByteBuf,HolderSet<Item>> mantle$allowMissingTags(StreamCodec<RegistryFriendlyByteBuf,HolderSet<Item>> original) {
    return StreamCodec.of(original::encode, buffer -> {
      int start = buffer.readerIndex();
      // 0 means tag, anything else is the number of items plus one
      if (VarInt.read(buffer) == 0) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.STREAM_CODEC.decode(buffer));
        if (buffer.registryAccess().lookupOrThrow(Registries.ITEM).get(tag).isEmpty()) {
          return RegistryCompat.ITEMS.getOrThrow(tag);
        }
      }
      buffer.readerIndex(start);
      return original.decode(buffer);
    });
  }
}
*///?}
