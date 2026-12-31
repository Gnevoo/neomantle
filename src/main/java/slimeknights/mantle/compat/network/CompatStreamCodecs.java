package slimeknights.mantle.compat.network;

//? if <1.20.5 {
/*import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

// Vanilla 1.20.5+ StreamCodec constants that do not exist on vanilla classes in 1.20.4.
public final class CompatStreamCodecs {
  private CompatStreamCodecs() {}

  public static final StreamCodec<ByteBuf, BlockPos> BLOCK_POS =
    StreamCodec.of((buf, pos) -> buf.writeLong(pos.asLong()), buf -> BlockPos.of(buf.readLong()));

  public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION = ByteBufCodecs.RESOURCE_LOCATION;

  public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_ITEM_STACK =
    StreamCodec.of(FriendlyByteBuf::writeItem, FriendlyByteBuf::readItem);

  public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> ITEM_STACK = new StreamCodec<>() {
    @Override
    public ItemStack decode(RegistryFriendlyByteBuf buffer) {
      ItemStack stack = buffer.readItem();
      if (stack.isEmpty()) {
        throw new io.netty.handler.codec.DecoderException("Empty ItemStack not allowed");
      }
      return stack;
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, ItemStack value) {
      if (value.isEmpty()) {
        throw new EncoderException("Empty ItemStack not allowed");
      }
      buffer.writeItem(value);
    }
  };

  public static final StreamCodec<RegistryFriendlyByteBuf, Ingredient> INGREDIENT =
    StreamCodec.of((buf, ingredient) -> ingredient.toNetwork(buf), Ingredient::fromNetwork);

  public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipePattern> SHAPED_RECIPE_PATTERN =
    StreamCodec.of((buf, pattern) -> pattern.toNetwork(buf), ShapedRecipePattern::fromNetwork);
}
*///?}
