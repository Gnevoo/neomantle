package slimeknights.mantle.compat.recipe;

//? if <1.20.2 {
/*import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

// 1.20.2+ AdvancementHolder compatibility wrapper for <1.20.2.
public final class AdvancementHolder {
  private final ResourceLocation id;
  @Nullable
  private final Advancement value;
  @Nullable
  private final Advancement.Builder builder;

  public AdvancementHolder(ResourceLocation id, Advancement value) {
    this.id = id;
    this.value = value;
    this.builder = null;
  }

  public AdvancementHolder(ResourceLocation id, Advancement.Builder builder) {
    this.id = id;
    this.value = null;
    this.builder = builder;
  }

  public ResourceLocation id() {
    return id;
  }

  public Advancement value() {
    if (value != null) {
      return value;
    }
    assert builder != null;
    return builder.build(id);
  }

  public JsonObject serializeToJson() {
    if (builder != null) {
      return builder.serializeToJson();
    }
    assert value != null;
    return value.deconstruct().serializeToJson();
  }

  public static AdvancementHolder of(Advancement advancement) {
    return new AdvancementHolder(advancement.getId(), advancement);
  }
}
*///?}
