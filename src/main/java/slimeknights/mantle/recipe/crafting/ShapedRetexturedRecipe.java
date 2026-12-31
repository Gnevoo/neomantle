package slimeknights.mantle.recipe.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import slimeknights.mantle.recipe.MantleRecipes;
import slimeknights.mantle.recipe.helper.LoggingRecipeSerializer;
import slimeknights.mantle.util.RetexturedHelper;

/** Recipe which sets the texture for a {@link slimeknights.mantle.block.RetexturedBlock} based on an ingredient input. */
// TODO 1.21: rework to be more like the ShapedMaterialsRecipe from Tinkers for more efficient network syncing
@SuppressWarnings("WeakerAccess")
public class ShapedRetexturedRecipe extends ShapedRecipe {
  /** Ingredient used to determine the texture on the output */
  @Getter
  private final Ingredient texture;
  private final boolean matchAll;
  //? if <1.20.3 {
  /*private final ShapedRecipePattern pattern;
  *///?}
  //? if <1.19.4 {
  /*private final boolean showNotification;
  *///?}

  /** Creates a new recipe using the passed parameters */
  protected ShapedRetexturedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate*//*?} else {*/ItemStack/*?}*/ result, boolean showNotification, Ingredient texture, boolean matchAll) {
    //? if >=26.1 {
    /*super(new net.minecraft.world.item.crafting.Recipe.CommonInfo(showNotification), new net.minecraft.world.item.crafting.CraftingRecipe.CraftingBookInfo(category, group), pattern, result);
    this.texture = texture;
    this.matchAll = matchAll;
    *///?} elif >=1.20.3 {
    super(group, category, pattern, result, showNotification);
    this.texture = texture;
    this.matchAll = matchAll;
    //?} elif >=1.20.2 {
    /*super(group, category, pattern.width(), pattern.height(), pattern.ingredients(), result, showNotification);
    this.pattern = pattern;
    this.texture = texture;
    this.matchAll = matchAll;
    *///?} else {
    /*this(new net.minecraft.resources.ResourceLocation("mantle", "unknown"), group, category, pattern, result, showNotification, texture, matchAll);
    *///?}
  }

  //? if <1.19.4 {
  /*protected ShapedRetexturedRecipe(net.minecraft.resources.ResourceLocation id, String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, Ingredient texture, boolean matchAll) {
    super(id, group, category, pattern.width(), pattern.height(), pattern.ingredients(), result);
    this.pattern = pattern;
    this.showNotification = showNotification;
    this.texture = texture;
    this.matchAll = matchAll;
  }

  private ShapedRetexturedRecipe withId(net.minecraft.resources.ResourceLocation id) {
    return new ShapedRetexturedRecipe(id, getGroup(), category(), pattern, result, showNotification, texture, matchAll);
  }
  *///?} elif <1.20.2 {
  /*protected ShapedRetexturedRecipe(net.minecraft.resources.ResourceLocation id, String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, Ingredient texture, boolean matchAll) {
    super(id, group, category, pattern.width(), pattern.height(), pattern.ingredients(), result, showNotification);
    this.pattern = pattern;
    this.texture = texture;
    this.matchAll = matchAll;
  }

  private ShapedRetexturedRecipe withId(net.minecraft.resources.ResourceLocation id) {
    return new ShapedRetexturedRecipe(id, getGroup(), category(), pattern, result, showNotification(), texture, matchAll);
  }
  *///?}

  /**
   * Gets the output using the given texture
   * @param texture  Texture to use
   * @return  Output with texture. Will be blank if the input is not a block
   */
  public ItemStack getResultItem(Item texture, HolderLookup.Provider registries) {
    return RetexturedHelper.setTexture(this.result/*? if >=26.1 {*//*.create()*//*?} else {*/.copy()/*?}*/, Block.byItem(texture));
  }

  //? if <1.19.4 {
  /*@Override
  public ItemStack assemble(CraftingContainer input) {
    return assemble(input, (net.minecraft.core.RegistryAccess) null);
  }

  *///?}
  /*? if >=1.19.4 {*/@Override/*?}*/
  //? if >=26.1 {
  /*public ItemStack assemble(CraftingInput input) {
    ItemStack result = super.assemble(input);
  *///?} else if >=1.20.5 {
  public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
    ItemStack result = super.assemble(input, registries);
  //?} else if >=1.19.4 {
  /*public ItemStack assemble(CraftingInput input, net.minecraft.core.RegistryAccess registries) {
    ItemStack result = super.assemble(input, registries);
  *///?} else {
  /*public ItemStack assemble(CraftingInput input, net.minecraft.core.RegistryAccess registries) {
    ItemStack result = super.assemble(input);
  *///?}
    Block currentTexture = null;
    //? if >=1.21 {
    for (int i = 0; i < input.size(); i++) {
    //?} else {
    /*for (int i = 0; i < input.getContainerSize(); i++) {
    *///?}
      ItemStack stack = input.getItem(i);
      if (!stack.isEmpty() && texture.test(stack)) {
        // fetch texture from the block if it has one
        Block block = RetexturedHelper.getTexture(stack);
        // assuming it does not, use the block itself as the texture (provided it is not the result that is)
        if (block == Blocks.AIR && stack.getItem() != result.getItem()) {
          block = Block.byItem(stack.getItem());
        }
        // if no texture, skip
        if (block == Blocks.AIR) {
          continue;
        }

        // if we have not found a texture yet, store the found block
        if (currentTexture == null) {
          currentTexture = block;
          // match all means we must check the rest. If not match all, we can be done
          if (!matchAll) {
            break;
          }

          // if we found a texture before, must match or we do no texture
        } else if (currentTexture != block) {
          currentTexture = null;
          break;
        }
      }
    }

    // set the texture if found. No texture will use the fallback
    if (currentTexture != null) {
      return RetexturedHelper.setTexture(result, currentTexture);
    }
    return result;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return MantleRecipes.CRAFTING_SHAPED_RETEXTURED.get();
  }

  public static class Serializer implements LoggingRecipeSerializer<ShapedRetexturedRecipe> {
    private static final MapCodec<ShapedRetexturedRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
      Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
      CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(/*? if <1.19.3 {*//*recipe -> CraftingBookCategory.MISC*//*?} else {*/ShapedRecipe::category/*?}*/),
      ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
      /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate.CODEC*//*?} elif >=1.20.5 {*/ItemStack.STRICT_CODEC/*?} elif >=1.20.3 {*//*ItemStack.ITEM_WITH_COUNT_CODEC*//*?} else {*//*slimeknights.mantle.compat.recipe.ShapedRecipePattern.ITEM_WITH_COUNT_CODEC*//*?}*/.fieldOf("result").forGetter(r -> r.result),
      Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(/*? if <1.19.4 {*//*r -> r.showNotification*//*?} else {*/ShapedRecipe::showNotification/*?}*/),
      /*? if >=1.20.2 {*/Ingredient.CODEC/*?} else {*//*slimeknights.mantle.data.MantleCodecs.INGREDIENT*//*?}*/.fieldOf("texture").forGetter(r -> r.texture),
      Codec.BOOL.optionalFieldOf("match_all", false).forGetter(r -> r.matchAll)
    ).apply(inst, ShapedRetexturedRecipe::new));

    //? if >=1.20.5 {
    @Override
    public MapCodec<ShapedRetexturedRecipe> codec() {
      return CODEC;
    }
    //?} elif >=1.20.2 {
    /*@Override
    public Codec<ShapedRetexturedRecipe> codec() {
      return CODEC.codec();
    }
    *///?} else {
    /*@Override
    public Codec<ShapedRetexturedRecipe> codec() {
      return CODEC.codec();
    }

    @Override
    public ShapedRetexturedRecipe fromJson(net.minecraft.resources.ResourceLocation id, com.google.gson.JsonObject json) {
      return CODEC.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json)
        .getOrThrow(false, msg -> { throw new com.google.gson.JsonParseException(msg); })
        .withId(id);
    }

    @Override
    public ShapedRetexturedRecipe fromNetwork(net.minecraft.resources.ResourceLocation id, net.minecraft.network.FriendlyByteBuf buffer) {
      return fromNetworkSafe(RegistryFriendlyByteBuf.wrap(buffer)).withId(id);
    }
    *///?}

    @Override
    public ShapedRetexturedRecipe fromNetworkSafe(RegistryFriendlyByteBuf buffer) {
      String group = buffer.readUtf();
      CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
      ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
      /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate result = net.minecraft.world.item.ItemStackTemplate.STREAM_CODEC*//*?} else {*/ItemStack result = ItemStack.STREAM_CODEC/*?}*/.decode(buffer);
      boolean showNotification = buffer.readBoolean();
      Ingredient texture = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
      boolean matchAll = buffer.readBoolean();
      return new ShapedRetexturedRecipe(group, category, pattern, result, showNotification, texture, matchAll);
    }

    @Override
    public void toNetworkSafe(RegistryFriendlyByteBuf buffer, ShapedRetexturedRecipe recipe) {
      buffer.writeUtf(recipe.getGroup());
      buffer.writeEnum(/*? if <1.19.3 {*//*CraftingBookCategory.MISC*//*?} else {*/recipe.category()/*?}*/);
      ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
      /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate.STREAM_CODEC*//*?} else {*/ItemStack.STREAM_CODEC/*?}*/.encode(buffer, recipe.result);
      buffer.writeBoolean(/*? if <1.19.4 {*//*recipe.showNotification*//*?} else {*/recipe.showNotification()/*?}*/);
      Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.texture);
      buffer.writeBoolean(recipe.matchAll);
    }
  }
}
