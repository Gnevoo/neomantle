package slimeknights.mantle.recipe.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import slimeknights.mantle.recipe.MantleRecipes;

import java.util.List;

@SuppressWarnings("WeakerAccess")
public class ShapedFallbackRecipe extends ShapedRecipe {

  /** Recipes to skip if they match */
  private final List<ResourceLocation> alternatives;
  private List<CraftingRecipe> alternativeCache;
  //? if <1.20.3 {
  /*private final ShapedRecipePattern pattern;
  *///?}
  //? if <1.19.4 {
  /*private final boolean showNotification;
  *///?}

  /**
   * Main constructor, creates a recipe from all parameters
   * @param group             Recipe group
   * @param category          Recipe book category
   * @param pattern           Recipe pattern (width, height, ingredients)
   * @param result            Recipe output
   * @param showNotification  If true, shows the toast notification on first craft
   * @param alternatives      List of recipe names to fail this match if they match
   */
  public ShapedFallbackRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate*//*?} else {*/ItemStack/*?}*/ result, boolean showNotification, List<ResourceLocation> alternatives) {
    //? if >=26.1 {
    /*super(new net.minecraft.world.item.crafting.Recipe.CommonInfo(showNotification), new net.minecraft.world.item.crafting.CraftingRecipe.CraftingBookInfo(category, group), pattern, result);
    this.alternatives = alternatives;
    *///?} elif >=1.20.3 {
    super(group, category, pattern, result, showNotification);
    this.alternatives = alternatives;
    //?} elif >=1.20.2 {
    /*super(group, category, pattern.width(), pattern.height(), pattern.ingredients(), result, showNotification);
    this.pattern = pattern;
    this.alternatives = alternatives;
    *///?} else {
    /*this(new ResourceLocation("mantle", "unknown"), group, category, pattern, result, showNotification, alternatives);
    *///?}
  }

  //? if <1.19.4 {
  /*public ShapedFallbackRecipe(ResourceLocation id, String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, List<ResourceLocation> alternatives) {
    super(id, group, category, pattern.width(), pattern.height(), pattern.ingredients(), result);
    this.pattern = pattern;
    this.alternatives = alternatives;
    this.showNotification = showNotification;
  }

  private ShapedFallbackRecipe withId(ResourceLocation id) {
    return new ShapedFallbackRecipe(id, getGroup(), category(), pattern, result, showNotification, alternatives);
  }
  *///?} elif <1.20.2 {
  /*public ShapedFallbackRecipe(ResourceLocation id, String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, List<ResourceLocation> alternatives) {
    super(id, group, category, pattern.width(), pattern.height(), pattern.ingredients(), result, showNotification);
    this.pattern = pattern;
    this.alternatives = alternatives;
  }

  private ShapedFallbackRecipe withId(ResourceLocation id) {
    return new ShapedFallbackRecipe(id, getGroup(), category(), pattern, result, showNotification(), alternatives);
  }
  *///?}

  @Override
  public boolean matches(CraftingInput inv, Level world) {
    // if this recipe does not match, fail it
    if (!super.matches(inv, world)) {
      return false;
    }

    // fetch all alternatives, fail if any match
    // cache to save effort down the line
    if (alternativeCache == null) {
      var manager = world.getRecipeManager();
      alternativeCache = alternatives.stream()
                                     /*? if >=1.21.2 {*//*.map(id -> manager.byKey(slimeknights.mantle.util.RegistryCompat.recipe(id))).filter(java.util.Objects::nonNull)*//*?} else {*/.map(manager::byKey).filter(java.util.Optional::isPresent).map(java.util.Optional::get)/*?}*/
                                     //? if >=1.20.2 {
                                     .map(holder -> holder.value())
                                     //?}
                                     .filter(recipe -> {
                                       // only allow exact shaped or shapeless match, prevent infinite recursion due to complex recipes
                                       Class<?> clazz = recipe.getClass();
                                       return clazz == ShapedRecipe.class || clazz == ShapelessRecipe.class;
                                     })
                                     .map(recipe -> (CraftingRecipe) recipe)
                                     .toList();
    }
    // fail if any alternative matches
    return this.alternativeCache.stream().noneMatch(recipe -> recipe.matches(inv, world));
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return MantleRecipes.CRAFTING_SHAPED_FALLBACK.get();
  }

  public static class Serializer implements /*? if >=26.1 {*//*slimeknights.mantle.recipe.helper.CodecRecipeSerializer<ShapedFallbackRecipe>*//*?} elif >=1.20.2 {*/RecipeSerializer<ShapedFallbackRecipe>/*?} else {*//*slimeknights.mantle.compat.recipe.CodecRecipeSerializer<ShapedFallbackRecipe>*//*?}*/ {
    private static final MapCodec<ShapedFallbackRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
      Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
      CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(/*? if <1.19.3 {*//*recipe -> CraftingBookCategory.MISC*//*?} else {*/ShapedRecipe::category/*?}*/),
      ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
      /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate.CODEC*//*?} elif >=1.20.5 {*/ItemStack.STRICT_CODEC/*?} elif >=1.20.3 {*//*ItemStack.ITEM_WITH_COUNT_CODEC*//*?} else {*//*slimeknights.mantle.compat.recipe.ShapedRecipePattern.ITEM_WITH_COUNT_CODEC*//*?}*/.fieldOf("result").forGetter(r -> r.result),
      Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(/*? if <1.19.4 {*//*r -> r.showNotification*//*?} else {*/ShapedRecipe::showNotification/*?}*/),
      ResourceLocation.CODEC.listOf().optionalFieldOf("alternatives", List.of()).forGetter(r -> r.alternatives)
    ).apply(inst, ShapedFallbackRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, ShapedFallbackRecipe> STREAM_CODEC = StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

    //? if >=1.20.5 {
    @Override
    public MapCodec<ShapedFallbackRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ShapedFallbackRecipe> streamCodec() {
      return STREAM_CODEC;
    }
    //?} elif >=1.20.2 {
    /*@Override
    public Codec<ShapedFallbackRecipe> codec() {
      return CODEC.codec();
    }

    @Override
    public ShapedFallbackRecipe fromNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
      return fromNetwork(RegistryFriendlyByteBuf.wrap(buffer));
    }

    @Override
    public void toNetwork(net.minecraft.network.FriendlyByteBuf buffer, ShapedFallbackRecipe recipe) {
      toNetwork(RegistryFriendlyByteBuf.wrap(buffer), recipe);
    }
    *///?} else {
    /*@Override
    public Codec<ShapedFallbackRecipe> codec() {
      return CODEC.codec();
    }

    @Override
    public ShapedFallbackRecipe fromJson(ResourceLocation id, com.google.gson.JsonObject json) {
      return CODEC.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json)
        .getOrThrow(false, msg -> { throw new com.google.gson.JsonParseException(msg); })
        .withId(id);
    }

    @Override
    public ShapedFallbackRecipe fromNetwork(ResourceLocation id, net.minecraft.network.FriendlyByteBuf buffer) {
      return fromNetwork(RegistryFriendlyByteBuf.wrap(buffer)).withId(id);
    }

    @Override
    public void toNetwork(net.minecraft.network.FriendlyByteBuf buffer, ShapedFallbackRecipe recipe) {
      toNetwork(RegistryFriendlyByteBuf.wrap(buffer), recipe);
    }
    *///?}

    private static ShapedFallbackRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
      String group = buffer.readUtf();
      CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
      ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
      /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate result = net.minecraft.world.item.ItemStackTemplate.STREAM_CODEC*//*?} else {*/ItemStack result = ItemStack.STREAM_CODEC/*?}*/.decode(buffer);
      boolean showNotification = buffer.readBoolean();
      int size = buffer.readVarInt();
      List<ResourceLocation> alternatives = new java.util.ArrayList<>(size);
      for (int i = 0; i < size; i++) {
        alternatives.add(buffer.readResourceLocation());
      }
      return new ShapedFallbackRecipe(group, category, pattern, result, showNotification, List.copyOf(alternatives));
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, ShapedFallbackRecipe recipe) {
      buffer.writeUtf(recipe.getGroup());
      buffer.writeEnum(/*? if <1.19.3 {*//*CraftingBookCategory.MISC*//*?} else {*/recipe.category()/*?}*/);
      ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
      /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate.STREAM_CODEC*//*?} else {*/ItemStack.STREAM_CODEC/*?}*/.encode(buffer, recipe.result);
      buffer.writeBoolean(/*? if <1.19.4 {*//*recipe.showNotification*//*?} else {*/recipe.showNotification()/*?}*/);
      buffer.writeVarInt(recipe.alternatives.size());
      for (ResourceLocation alternative : recipe.alternatives) {
        buffer.writeResourceLocation(alternative);
      }
    }
  }
}
