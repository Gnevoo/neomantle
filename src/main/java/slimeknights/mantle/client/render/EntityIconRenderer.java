package slimeknights.mantle.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Draws entity types as icons, used in the recipe viewers */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EntityIconRenderer {
  private static final ResourceLocation MISSING = Mantle.getResource("textures/item/missingno.png");
  /** Entity types that will not render, as they either errored or are not living */
  private static final Set<EntityType<?>> IGNORED_ENTITIES = new HashSet<>();
  /** Cache of entities for each entity type, only valid for {@link #cachedLevel} */
  private static final Map<EntityType<?>,Entity> ENTITY_CACHE = new HashMap<>();
  /** Level that the cached entities belong to */
  private static WeakReference<ClientLevel> cachedLevel = new WeakReference<>(null);

  /** Gets the entity to draw for the given type, or null if it can't be drawn */
  @Nullable
  private static LivingEntity getEntity(EntityType<?> type) {
    Minecraft minecraft = Minecraft.getInstance();
    ClientLevel level = minecraft.level;
    if (level == null || IGNORED_ENTITIES.contains(type)) {
      return null;
    }
    // players cannot be created from the type, use the client player instead. Side effect is it renders armor and items
    if (type == EntityType.PLAYER) {
      return minecraft.player;
    }
    // entities keep their level loaded, so discard them when it changes
    if (cachedLevel.get() != level) {
      ENTITY_CACHE.clear();
      cachedLevel = new WeakReference<>(level);
    }
    if (ENTITY_CACHE.computeIfAbsent(type, t -> create(t, level)) instanceof LivingEntity living) {
      return living;
    }
    // not living, so might as well skip next time
    ignore(type);
    return null;
  }

  /** Creates the entity for the cache, it is never added to the level */
  @Nullable
  private static Entity create(EntityType<?> type, ClientLevel level) {
    // since 26.2 monsters are not created in peaceful, unless the checks are ignored
    Entity entity = type.create(level/*? if >=26.2 {*//*, new net.minecraft.world.entity.EntitySpawnRequest(net.minecraft.world.entity.EntitySpawnReason.LOAD, true)*//*?} elif >=1.21.2 {*//*, net.minecraft.world.entity.EntitySpawnReason.LOAD*//*?}*/);
    //? if >=26.2 {
    /*// entities have no ID until they are in a level, and drawing them needs one
    if (entity != null) {
      entity.setId(Integer.MIN_VALUE + 1 + ENTITY_CACHE.size());
    }
    *///?}
    return entity;
  }

  /** Skips the type from now on */
  private static void ignore(EntityType<?> type) {
    IGNORED_ENTITIES.add(type);
    ENTITY_CACHE.remove(type);
  }

  /** Draws the entity in a square of the given size, or a pink and black "spawn egg" if that is not possible */
  public static void render(GuiGraphics graphics, EntityType<?> type, int size) {
    LivingEntity entity = getEntity(type);
    if (entity != null) {
      // catch exceptions drawing the entity to be safe, any caught exceptions blacklist the entity
      try {
        renderEntity(graphics, entity, size);
        return;
      } catch (Exception e) {
        Mantle.logger.error("Error drawing entity {}", BuiltInRegistries.ENTITY_TYPE.getKey(type), e);
        ignore(type);
      }
    }
    //? if <1.21.5
    RenderSystem.setShader(GameRenderer::getPositionTexShader);
    graphics.setColor(1, 1, 1, 1);
    int offset = (size - 16) / 2;
    graphics.blit(MISSING, offset, offset, 0, 0, 16, 16, 16, 16);
  }

  /** Draws the entity in a square of the given size */
  private static void renderEntity(GuiGraphics graphics, LivingEntity entity, int size) {
    // scale down large mobs, but don't scale up small ones
    int scale = size / 2;
    float largest = Math.max(entity.getBbHeight(), entity.getBbWidth());
    if (largest > 2) {
      scale = (int)(size / largest);
    }
    // the entity renderer clips to a screen rectangle, which ignores the translation that recipe viewers apply,
    // so draw at the absolute position with the translation removed
    //? if >=1.21.6 {
    /*slimeknights.mantle.client.GuiPose pose = slimeknights.mantle.client.GuiPose.of(graphics);
    org.joml.Matrix3x2f matrix = graphics.pose();
    int x = Math.round(matrix.m20());
    int y = Math.round(matrix.m21());
    *///?} else {
    PoseStack pose = graphics.pose();
    Matrix4f matrix = pose.last().pose();
    int x = Math.round(/*? if <1.19.3 {*//*matrix.m03*//*?} else {*/matrix.m30()/*?}*/);
    int y = Math.round(/*? if <1.19.3 {*//*matrix.m13*//*?} else {*/matrix.m31()/*?}*/);
    //?}
    pose.pushPose();
    pose.translate(-x, -y, 0);
    try {
      // mouse at the anchor (bottom center) makes the entity face forward
      //? if >=26.4 {
      /*net.minecraft.client.gui.screens.social.EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, x, y, x + size, y + size, scale, 0.0F, entity);
      *///?} elif <1.19.4 {
      /*graphics.enableScissor(x, y, x + size, y + size);
      try {
        int anchorY = y + size / 2 + Math.round(scale * entity.getBbHeight() / 2.0F);
        int itemScale = scale;
        //? if <1.17 {
        /^slimeknights.mantle.compat.client.OldRender.withPose(graphics.pose(), () -> InventoryScreen.renderEntityInInventory(x + size / 2, anchorY, itemScale, 0.0F, 0.0F, entity));
        ^///?} else {
        PoseStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushPose();
        modelViewStack.mulPoseMatrix(graphics.pose().last().pose());
        RenderSystem.applyModelViewMatrix();
        try {
          InventoryScreen.renderEntityInInventory(x + size / 2, anchorY, scale, 0.0F, 0.0F, entity);
        } finally {
          modelViewStack.popPose();
          RenderSystem.applyModelViewMatrix();
        }
        //?}
      } finally {
        graphics.disableScissor();
      }
      *///?} elif >=1.20.2 {
      InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x, y, x + size, y + size, scale, 0.0F, x + size / 2f, y + size, entity);
      //?} elif <1.20 {
      /*graphics.enableScissor(x, y, x + size, y + size);
      try {
        int anchorY = y + size / 2 + Math.round(scale * entity.getBbHeight() / 2.0F);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics.pose(), x + size / 2, anchorY, scale, 0.0F, 0.0F, entity);
      } finally {
        graphics.disableScissor();
      }
      *///?} else {
      /*graphics.enableScissor(x, y, x + size, y + size);
      try {
        int anchorY = y + size / 2 + Math.round(scale * entity.getBbHeight() / 2.0F);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + size / 2, anchorY, scale, 0.0F, 0.0F, entity);
      } finally {
        graphics.disableScissor();
      }
      *///?}
    } finally {
      pose.popPose();
    }
  }
}
