package slimeknights.mantle.compat.tag;

//? if <1.19 {
/*import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

// Line of a tag file, as the class of 1.19
public final class TagEntry {
  private static final Codec<String> NAME = Codec.STRING.comapFlatMap(name -> {
    try {
      new ResourceLocation(name.startsWith("#") ? name.substring(1) : name);
      return DataResult.success(name);
    } catch (ResourceLocationException e) {
      return DataResult.error("Not a valid resource location: " + name);
    }
  }, name -> name);
  private static final Codec<TagEntry> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
    NAME.fieldOf("id").forGetter(TagEntry::name),
    Codec.BOOL.optionalFieldOf("required", true).forGetter(entry -> entry.required)
  ).apply(instance, TagEntry::parse));
  public static final Codec<TagEntry> CODEC = Codec.either(NAME, FULL_CODEC).xmap(
    either -> either.map(name -> parse(name, true), entry -> entry),
    entry -> entry.required ? Either.left(entry.name()) : Either.right(entry));

  public final ResourceLocation id;
  public final boolean tag;
  public final boolean required;

  private TagEntry(ResourceLocation id, boolean tag, boolean required) {
    this.id = id;
    this.tag = tag;
    this.required = required;
  }

  private static TagEntry parse(String name, boolean required) {
    boolean tag = name.startsWith("#");
    return new TagEntry(new ResourceLocation(tag ? name.substring(1) : name), tag, required);
  }

  public static TagEntry element(ResourceLocation id) {
    return new TagEntry(id, false, true);
  }

  public static TagEntry optionalElement(ResourceLocation id) {
    return new TagEntry(id, false, false);
  }

  public static TagEntry tag(ResourceLocation id) {
    return new TagEntry(id, true, true);
  }

  public static TagEntry optionalTag(ResourceLocation id) {
    return new TagEntry(id, true, false);
  }

  private String name() {
    return tag ? "#" + id : id.toString();
  }

  @Override
  public String toString() {
    return required ? name() : name() + "?";
  }
}
*///?}
