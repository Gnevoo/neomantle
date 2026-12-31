package slimeknights.mantle.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.config.Config;
import slimeknights.mantle.config.Config.HeartRenderer;

import java.util.Random;

/**
 * Improved heart renderer which renders hearts above 10 as colors and properly renders max health in half hearts.
 */
public final class ExtraHeartRenderer {
  public static final ExtraHeartRenderer INSTANCE = new ExtraHeartRenderer();

  private static final ResourceLocation ICON_HEARTS = Mantle.getResource("textures/gui/extra_hearts.png");
  /** Number of heart color variants */
  private static final int HEART_VARIANTS = 12;
  /** Number of heart color variants */
  private static final int HEART_SIZE = 9;
  /** Offset between hearts in the renderer */
  private static final int HEART_OFFSET = HEART_SIZE - 1;
  /** Height of a row of hearts */
  private static final int ROW_HEIGHT = HEART_SIZE + 1;

  /** Offset from a heart variant to the hardcore hearts */
  private static final int HARDCORE_OFFSET = HEART_SIZE;
  /** Offset from a heart variant to the last damage hearts */
  private static final int DAMAGE_OFFSET = 2 * HEART_SIZE;

  /** Starting pixel value for the normal hearts */
  private static final int NORMAL_VARIANT = 0;
  /** Starting pixel value for the poison hearts */
  private static final int POISON_VARIANT = 36;
  /** Starting pixel value for the wither hearts */
  private static final int WITHER_VARIANT = 72;
  /** Starting pixel value for the freeze hearts */
  private static final int FREEZE_VARIANT = 108;
  /** Starting pixel value for the absorption hearts */
  private static final int ABSORPTION_VARIANT = 216;
  /** Extra background "containers" for showing max health */
  private static final int MAX_VARIANT = 180;

  /** Background container for normal hearts */
  private static final int NORMAL_CONTAINER = 216;
  /** Background container for absorption hearts */
  private static final int ABSORPTION_CONTAINER = 234;

  /** Offsets for each heart position */
  private final int[] offsets = new int[20];

  private final Random rand = new Random();

  private ExtraHeartRenderer() {}

  /* HUD */

  /** Checks if this replaces the vanilla hearts */
  public boolean isEnabled() {
    return Config.HEART_RENDERER.get() != HeartRenderer.DISABLE;
  }

  /** Checks if the absorption hearts fit next to the health in the same row */
  private static boolean isAbsorptionCompact(int showHearts, int absorb) {
    return showHearts < 10 && absorb <= 2 * (10 - showHearts);
  }

  /** Gets the height above the health bar that the armor must leave for the absorption hearts */
  public int getExtraHeight(int maxHealth, int absorb) {
    if (absorb <= 0 || isAbsorptionCompact((Math.min(maxHealth, 20) + 1) / 2, absorb)) {
      return 0;
    }
    return getAbsorptionOffset(maxHealth);
  }

  /** Gets the distance between the health and the absorption */
  private static int getAbsorptionOffset(int maxHealth) {
    return Config.HEART_RENDERER.get() == HeartRenderer.NO_MAX || maxHealth <= 20 ? ROW_HEIGHT : ROW_HEIGHT + 1;
  }

  /**
   * Draws the health and the absorption, taking the place of {@link net.minecraft.client.gui.Gui#renderHearts}
   * @param graphics       Graphics instance
   * @param player         Player with the health
   * @param left           Left side of the bar
   * @param top            Top of the lowest row
   * @param maxHealth      Max health, or the health to display if larger
   * @param health         Current health
   * @param displayHealth  Health before the last damage
   * @param absorb         Absorption
   * @param highlight      If true, the hearts are blinking
   * @param tickCount      Ticks for the animations
   */
  public void render(GuiGraphics graphics, Player player, int left, int top, int maxHealth, int health, int displayHealth, int absorb, boolean highlight, int tickCount) {
    this.rand.setSeed(tickCount * 312871L);

    // make hearts bounce with regen
    int regen = -1;
    if (player.hasEffect(MobEffects.REGENERATION)) {
      // vanilla uses max health here, but between us capping it and it looking horrible at low sizes, use 25
      regen = tickCount % 25;
    }
    // end code based on Gui#renderPlayerHealth

    // determine which hearts to display based on status effects
    // this is inspired by Gui.HeartType#forPlayer, keep it in sync
    int container = MAX_VARIANT;
    int heartOffset = NORMAL_VARIANT;
    int absorpOffset = ABSORPTION_VARIANT;
    if (player.hasEffect(MobEffects.POISON)) {
      heartOffset = POISON_VARIANT;
    } else if (player.hasEffect(MobEffects.WITHER)) {
      heartOffset = WITHER_VARIANT;
      // absorption shows as wither under the effects of wither, no other changes
      absorpOffset = WITHER_VARIANT;
    } else if (/*? if <1.17 {*//*false*//*?} else {*/player.isFullyFrozen()/*?}*/) {
      heartOffset = FREEZE_VARIANT;
    }
    // if hardcore, switch to the hardcore hearts
    if (player.level().getLevelData().isHardcore()) {
      heartOffset += HARDCORE_OFFSET;
      absorpOffset += HARDCORE_OFFSET;
      container += HARDCORE_OFFSET;
    }
    if (highlight) {
      container += DAMAGE_OFFSET;
    }

    // if health is low, the hearts will wiggle
    boolean wiggle = (health + absorb <= 4);

    // number of heart backgrounds to draw
    int showHealth = Math.min(maxHealth, 20);
    int showHearts = (showHealth + 1) / 2;
    // if we have less than a row of hearts, and at most 1 row of absorption,
    boolean compactAbsorption = isAbsorptionCompact(showHearts, absorb);

    // time to draw heart backgrounds
    //? if <1.21.5
    RenderSystem.enableBlend();

    // render max health backgrounds
    int absorptionOffset = getAbsorptionOffset(maxHealth);
    setOffsets(0, showHearts, wiggle, regen);
    // if we have a large enough amount of health and its enabled, render the max health as backgrounds
    if (absorptionOffset == ROW_HEIGHT) {
      renderHeartRow(graphics, left, top, 0, NORMAL_CONTAINER, container, 0, showHealth / 2, showHealth % 2 == 1);
    } else {
      // all hearts for the container row are offset to the left by 1 for the sake of doing -20 here. Means you don't see red until row 13
      renderHearts(graphics, left, top - 2, container, maxHealth - 20, 0);
      renderHeartRow(graphics, left, top, 0, NORMAL_CONTAINER, container, 0, 10, false);
    }

    // render containers for health
    // for absorption, render containers in same row if they fit, but never split across rows (that gets confusing when we start stacking)
    if (absorb > 0) {
      setOffsets(10, Math.min((absorb - 1) / 2, 10), wiggle, -1);
      boolean half = absorb < 20 && absorb % 2 == 1;
      int absorbHearts = absorb / 2;
      if (compactAbsorption) {
        renderHeartRow(graphics, left + 8 * showHearts, top, 10, ABSORPTION_CONTAINER, container, 0, absorbHearts, half);
      } else {
        renderHeartRow(graphics, left, top - absorptionOffset, 10, ABSORPTION_CONTAINER, container, 0, Math.min(absorbHearts, 10), half);
      }
    }

    // render player health
    if (highlight && displayHealth > health) {
      renderHeartsWithDamage(graphics, left, top, heartOffset, health, displayHealth);
    } else {
      renderHearts(graphics, left, top, heartOffset, health, 0);
    }


    // render absorption
    // if we have less than 10 hearts, put absorption in the same row if it fits
    if (compactAbsorption) {
      int absorbHearts = absorb / 2;
      // render the top color on both rows
      renderHeartRow(graphics, left + showHearts * 8, top, 10, 0, absorpOffset, 0, absorbHearts, absorb % 2 == 1);
    } else {
      renderHearts(graphics, left, top - absorptionOffset, absorpOffset, absorb, 10);
    }

    //? if <1.21.5
    RenderSystem.disableBlend();
  }

  /** Computes the color U offset for a given heart index */
  private static int colorOffset(int heartIndex) {
    return (heartIndex % HEART_VARIANTS) * 2 * HEART_SIZE;
  }

  /**
   * Shared logic to render custom hearts
   *
   * @param graphics     Graphics instance
   * @param x            Health bar top corner
   * @param y            Health bar top corner
   * @param heartOffset  Offset for heart style
   * @param count        Number to render
   * @param indexOffset  Heart to raise for regen
   */
  private void renderHearts(GuiGraphics graphics, int x, int y, int heartOffset, int count, int indexOffset) {
    int heartsTopColor = (count % 20) / 2;
    int heartIndex = count / 20;
    // if we have 1 full non-vanilla row, render the right side hearts
    if (count >= 20) {
      renderHeartRow(graphics, x, y, indexOffset, colorOffset(heartIndex - 1), heartOffset, heartsTopColor, 10, false);
    }
    // for the current row, need to render starting from the left
    renderHeartRow(graphics, x, y, indexOffset, colorOffset(heartIndex), heartOffset, 0, heartsTopColor, count % 2 == 1);
  }

  /**
   * Shared logic to render custom hearts with a last damage
   *
   * @param graphics    Graphics instance
   * @param x           Health bar top corner
   * @param y           Health bar top corner
   * @param heartOffset Offset for heart style
   * @param current     Current to render
   * @param last        Number previous tick
   */
  private void renderHeartsWithDamage(GuiGraphics graphics, int x, int y, int heartOffset, int current, int last) {
    int currentTopRow = current % 20;
    int currentRight = currentTopRow / 2;
    int lastTopRow = last % 20;
    int lastRight = lastTopRow / 2;

    // determine how to render the last damage
    int damageTaken = last - current;
    boolean bigDamage = damageTaken >= 20;
    boolean damageWrapped = bigDamage || lastRight < currentRight;

    // damage taken from middle to right
    if (damageWrapped) {
      // this implicately checks that last >= 20
      // damage wrapping around means we cover up current middle to right, just a question of whether we cover current entirely
      // ???__
      //    ^^
      renderHeartRow(graphics, x, y, 0, colorOffset(last / 20 - 1), heartOffset + DAMAGE_OFFSET, bigDamage ? lastRight : currentRight, 10, false);
    } else {
      // current health from middle to right
      if (current >= 20) {
        // *--##
        //    ^^
        renderHeartRow(graphics, x, y, 0, colorOffset(current / 20 - 1), heartOffset, lastRight, 10, false);
      }

      // damage taken did not wrap around, render it on top of lower current health bar (rendering lower health if present)
      // *--##
      //  ^^
      renderHeartRow(graphics, x, y, 0, colorOffset(last / 20), heartOffset + DAMAGE_OFFSET, currentRight, lastRight, lastTopRow % 2 == 1);
    }

    // current health from left to middle
    if (!bigDamage) {
      // ***?? OR --*??
      // ^^^        ^
      renderHeartRow(graphics, x, y, 0, colorOffset(current / 20), heartOffset, damageWrapped ? lastRight : 0, currentRight, currentTopRow % 2 == 1);
    }

    // damage taken from left to middle
    if (damageWrapped) {
      // --???
      // ^^
      renderHeartRow(graphics, x, y, 0, colorOffset(last / 20), heartOffset + DAMAGE_OFFSET, 0, lastRight, lastTopRow % 2 == 1);
    }
  }

  /**
   * Renders a row of hearts
   *
   * @param graphics    Graphics instance
   * @param x           X position to draw
   * @param y           Y position to draw
   * @param indexOffset Offset for index in {@link #offsets}
   * @param uOffset     Horizontal offset, typically heart color
   * @param vOffset     Vertical offset, typically heart variant
   * @param start       First heart to render
   * @param end         Above the last heart to renderer
   * @param half        If true, renders an extra half heart
   */
  private void renderHeartRow(GuiGraphics graphics, int x, int y, int indexOffset, int uOffset, int vOffset, int start, int end, boolean half) {
    // draw full hearts
    for (int i = start; i < end; i += 1) {
      graphics.blit(ICON_HEARTS, x + HEART_OFFSET * i, y + offsets[i + indexOffset], uOffset, vOffset, HEART_SIZE, HEART_SIZE);
    }
    // draw half heart
    if (half) {
      graphics.blit(ICON_HEARTS, x + HEART_OFFSET * end, y + offsets[end + indexOffset], uOffset + HEART_SIZE, vOffset, HEART_SIZE, HEART_SIZE);
    }
  }

  /**
   * Renders a row of heart containers
   * @param indexOffset  Offset for index in {@link #offsets}
   * @param end          Above the last heart index to render
   * @param wiggle       If true, health is low so the hearts wiggle
   * @param regen        Index of the heart for the regen bounce
   */
  private void setOffsets(int indexOffset, int end, boolean wiggle, int regen) {
    for (int i = 0; i < end; i++) {
      // figure out the offset for this heart, and store it for future renderers to check
      int offset = 0;
      if (wiggle) {
        offset = this.rand.nextInt(2);
      }
      if (i == regen) {
        offset -= 2;
      }
      offsets[i + indexOffset] = offset;
    }
  }
}
