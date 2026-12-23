package slimeknights.mantle.config;

import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.config.ConfigFile.Side;
import slimeknights.mantle.config.ConfigFile.Value;

import java.util.List;

/** Options of Mantle */
@Internal
public final class Config {
  private Config() {}

  /** Ways to draw the health bar */
  public enum HeartRenderer {
    DISABLE, NO_MAX, WITH_MAX
  }

  // client
  public static final Value<HeartRenderer> HEART_RENDERER;
  public static final Value<Boolean> ENABLE_FLUID_FOG_FIX;
  public static final Value<Boolean> FLUID_USE_TEXT_SHADER;
  // server
  public static final Value<List<String>> TAG_PREFERENCES;

  static {
    ConfigFile.Builder client = ConfigFile.builder(Mantle.modId + "-client", Side.LOCAL);
    HEART_RENDERER = client
      .comment(
        "If not DISABLE, enables the Mantle heart renderer, which stacks hearts by changing the color instead of vertically stacking them.",
        "WITH_MAX will show the max health in colored containers behind the health bar. NO_MAX will show just the health bar",
        "If DISABLE, uses the vanilla heart renderer.")
      .defineEnum("heartRenderer", HeartRenderer.WITH_MAX);
    ENABLE_FLUID_FOG_FIX = client
      .comment(
        "If true, fluids properly have their lighting adjusted under vanilla fog effects such as blindness. If false, they render as nearly fullbright ignoring fog.",
        "This config option is provided as the fix breaks shaders, and slightly broken is better than fully broken.",
        "Best fix is to fix your shaders though, so you can have no broken visuals.")
      .define("enableFluidFogFix", false);
    FLUID_USE_TEXT_SHADER = client
      .comment(
        "If true, the fallback shader for fluid uses a text shader, which provides better compatibility. If false, uses the generic position color tex lightmap shader.",
        "The text shader provides a fallback with more functionality than the generic one, but may be unexpected by other custom rendering.",
        "Does nothing if enableFluidFogFix is true.")
      .define("fluidFallbackUseTextShader", true);
    client.load();

    ConfigFile.Builder server = ConfigFile.builder(Mantle.modId + "-server", Side.SERVER);
    TAG_PREFERENCES = server
      .comment("Namespaces to prefer for recipe outputs that use a tag, best first")
      .defineList("tagPreferences", List.of("minecraft", "tconstruct", "tmechworks", "metalborn", "embers", "create", "immersiveengineering", "mekanism", "thermal"));
    server.load();
  }

  /** Loads the class, which reads the files */
  public static void init() {}
}
