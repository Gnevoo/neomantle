package slimeknights.mantle.client.screen;

/**
 * Numbers of the mouse buttons used by our screens and widgets, which are the same in all versions: 0 is left, 1 is right and 2 is middle.
 * <p>
 * Minecraft 26.3 changed its own ones to 1 for left, 2 for middle and 3 for right, so the button has to be converted when it
 * comes from an event of the game, and when it is sent back to a widget of the game.
 */
public final class MouseButtons {
  private MouseButtons() {}

  public static final int LEFT = 0;
  public static final int RIGHT = 1;
  public static final int MIDDLE = 2;

  /** Converts a button of the game to ours */
  public static int fromGame(int button) {
    //? if >=26.3 {
    /*return switch (button) {
      case 1 -> LEFT;
      case 2 -> MIDDLE;
      case 3 -> RIGHT;
      default -> button - 1;
    };
    *///?} else {
    return button;
    //?}
  }

  /** Converts one of our buttons to the one of the game */
  public static int toGame(int button) {
    //? if >=26.3 {
    /*return switch (button) {
      case LEFT -> 1;
      case MIDDLE -> 2;
      case RIGHT -> 3;
      default -> button + 1;
    };
    *///?} else {
    return button;
    //?}
  }

  //? if >=1.21.9 {
  /*/^* Creates an event for a widget of the game from one of our buttons ^/
  public static net.minecraft.client.input.MouseButtonEvent event(double mouseX, double mouseY, int button) {
    return new net.minecraft.client.input.MouseButtonEvent(mouseX, mouseY, new net.minecraft.client.input.MouseButtonInfo(toGame(button), 0));
  }
  *///?}
}
