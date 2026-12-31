package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPattern;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.List;

// Minimal 1.20.5+ BannerPatternLayers compatibility record.
public record BannerPatternLayers(List<Layer> layers) {
  public static final BannerPatternLayers EMPTY = new BannerPatternLayers(List.of());

  public static final Codec<BannerPatternLayers> CODEC = Layer.CODEC.listOf().xmap(BannerPatternLayers::new, BannerPatternLayers::layers);
  public static final StreamCodec<RegistryFriendlyByteBuf, BannerPatternLayers> STREAM_CODEC =
    Layer.STREAM_CODEC.apply(ByteBufCodecs.list()).map(BannerPatternLayers::new, BannerPatternLayers::layers);

  public BannerPatternLayers removeLast() {
    return layers.isEmpty() ? EMPTY : new BannerPatternLayers(List.copyOf(layers.subList(0, layers.size() - 1)));
  }

  public record Layer(Holder<BannerPattern> pattern, DyeColor color) {
    //? if <1.19 {
    /^// the patterns had no registry, use the names that they got in it
    private static final Codec<Holder<BannerPattern>> PATTERN_CODEC = net.minecraft.resources.ResourceLocation.CODEC.comapFlatMap(name -> {
      for (BannerPattern pattern : BannerPattern.values()) {
        if (name.getNamespace().equals("minecraft") && pattern.getFilename().equals(name.getPath())) {
          return com.mojang.serialization.DataResult.success(Holder.direct(pattern));
        }
      }
      return com.mojang.serialization.DataResult.error("Unknown banner pattern " + name);
    }, pattern -> new net.minecraft.resources.ResourceLocation(pattern.value().getFilename()));
    ^///?}
    public static final Codec<Layer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
      //? if <1.19 {
      /^PATTERN_CODEC.fieldOf("pattern").forGetter(Layer::pattern),
      ^///?} else {
      BuiltInRegistries.BANNER_PATTERN.holderByNameCodec().fieldOf("pattern").forGetter(Layer::pattern),
      //?}
      /^? if <1.19.3 {^//^slimeknights.mantle.compat.CompatCodecs.DYE_COLOR^//^?} else {^/DyeColor.CODEC/^?}^/.fieldOf("color").forGetter(Layer::color)
    ).apply(instance, Layer::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Layer> STREAM_CODEC = StreamCodec.composite(
      //? if <1.19 {
      /^ByteBufCodecs.VAR_INT.map(index -> Holder.direct(BannerPattern.values()[index]), pattern -> pattern.value().ordinal()), Layer::pattern,
      ^///?} else {
      ByteBufCodecs.holderRegistry(Registries.BANNER_PATTERN), Layer::pattern,
      //?}
      ByteBufCodecs.VAR_INT.map(DyeColor::byId, DyeColor::getId), Layer::color,
      Layer::new
    );
  }

  public static class Builder {
    private final ImmutableList.Builder<Layer> layers = ImmutableList.builder();

    public Builder add(Holder<BannerPattern> pattern, DyeColor color) {
      return add(new Layer(pattern, color));
    }

    public Builder add(Layer layer) {
      layers.add(layer);
      return this;
    }

    public Builder addAll(BannerPatternLayers other) {
      layers.addAll(other.layers);
      return this;
    }

    public BannerPatternLayers build() {
      return new BannerPatternLayers(layers.build());
    }
  }
}
*///?}
