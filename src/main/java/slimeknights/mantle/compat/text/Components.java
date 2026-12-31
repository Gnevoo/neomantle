package slimeknights.mantle.compat.text;

//? if <1.19 {
/*import net.minecraft.network.chat.KeybindComponent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

// The methods that make text components in Component since 1.19
public final class Components {
  private Components() {}

  public static MutableComponent literal(String text) {
    return new TextComponent(text);
  }

  public static MutableComponent translatable(String key) {
    return new TranslatableComponent(key);
  }

  public static MutableComponent translatable(String key, Object... arguments) {
    return new TranslatableComponent(key, arguments);
  }

  public static MutableComponent keybind(String key) {
    return new KeybindComponent(key);
  }

  public static MutableComponent empty() {
    return new TextComponent("");
  }
}
*///?}
