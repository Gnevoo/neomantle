package slimeknights.mantle.compat.tag;

//? if <1.19 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

// Contents of a tag file, as the class of 1.19
public record TagFile(List<TagEntry> entries, boolean replace) {
  public static final Codec<TagFile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
    TagEntry.CODEC.listOf().fieldOf("values").forGetter(TagFile::entries),
    Codec.BOOL.optionalFieldOf("replace", false).forGetter(TagFile::replace)
  ).apply(instance, TagFile::new));
}
*///?}
