package slimeknights.mantle.compat.recipe;

//? if <1.19.3 {
/*import net.minecraft.util.StringRepresentable;

import java.util.Locale;

// Category of the recipe book, which 1.19.3 added. It is only read and written, as the book guesses it
public enum CraftingBookCategory implements StringRepresentable {
  BUILDING, REDSTONE, EQUIPMENT, MISC;

  @SuppressWarnings("deprecation")
  public static final EnumCodec<CraftingBookCategory> CODEC = StringRepresentable.fromEnum(CraftingBookCategory::values);

  @Override
  public String getSerializedName() {
    return name().toLowerCase(Locale.ROOT);
  }
}
*///?}
