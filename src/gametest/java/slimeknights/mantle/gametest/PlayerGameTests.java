package slimeknights.mantle.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import slimeknights.mantle.event.CriticalHitCallback;
import slimeknights.mantle.item.Soulbound;

/** Tests of the hooks on players */
public class PlayerGameTests implements FabricGameTest {
  /** The hooks are global, so the tests mark the items they apply to with a component that nothing else uses there */
  private static boolean isMarked(ItemStack stack) {
    //? if >=1.20.5 {
    return stack.has(DataComponents.CREATIVE_SLOT_LOCK);
    //?} else {
    /*return stack.hasTag() && stack.getTag().contains("mantle_test");
    *///?}
  }

  private static ItemStack mark(ItemStack stack) {
    //? if >=1.20.5 {
    stack.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
    //?} else {
    /*stack.getOrCreateTag().putBoolean("mantle_test", true);
    *///?}
    return stack;
  }

  static {
    Soulbound.Check.EVENT.register((player, stack) -> isMarked(stack));
    CriticalHitCallback.EVENT.register((player, target, multiplier) -> isMarked(player.getMainHandItem()) ? 3 : multiplier);
  }

  @SuppressWarnings("removal")  // the only mock with a real inventory and connection
  private static ServerPlayer makePlayer(GameTestHelper helper) {
    //? if <1.20 {
    /*ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-player")/^? if >=1.19 <1.19.3 {^//^, null^//^?} elif <1.17 {^//^, new net.minecraft.server.level.ServerPlayerGameMode(helper.getLevel())^//^?}^/);
    net.minecraft.network.Connection connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
    new io.netty.channel.embedded.EmbeddedChannel(connection);
    // the server of the tests has no profile cache, which placeNewPlayer needs
    new net.minecraft.server.network.ServerGamePacketListenerImpl(helper.getLevel().getServer(), connection, player);
    *///?} else {
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    //?}
    player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
    return player;
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void soulboundItemsStay(GameTestHelper helper) {
    ServerPlayer player = makePlayer(helper);
    player.getInventory().setItem(3, mark(new ItemStack(Items.DIAMOND)));
    player.getInventory().setItem(4, new ItemStack(Items.EMERALD));
    player.getInventory().offhand.set(0, mark(new ItemStack(Items.SHIELD)));
    player.getInventory().dropAll();
    helper.assertTrue(player.getInventory().getItem(3).getItem() == Items.DIAMOND, "The soulbound item dropped");
    helper.assertTrue(player.getOffhandItem().getItem() == Items.SHIELD, "The soulbound offhand item dropped");
    helper.assertTrue(player.getInventory().getItem(4).isEmpty(), "The normal item did not drop");
    player./*? if <1.17 {*//*remove*//*?} else {*/discard/*?}*/();
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void criticalHitsUseTheMultiplier(GameTestHelper helper) {
    ServerPlayer player = makePlayer(helper);
    Cow normal = helper.spawnWithNoFreeWill(EntityType.COW, 2, 2, 2);
    Cow critical = helper.spawnWithNoFreeWill(EntityType.COW, 5, 2, 5);
    player.attack(normal);
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, mark(new ItemStack(Items.STICK)));
    player.attack(critical);
    float normalDamage = normal.getMaxHealth() - normal.getHealth();
    float criticalDamage = critical.getMaxHealth() - critical.getHealth();
    helper.assertTrue(normalDamage > 0, "The normal attack did no damage");
    helper.assertTrue(criticalDamage > normalDamage, "The critical attack did " + criticalDamage + " and the normal one " + normalDamage);
    player./*? if <1.17 {*//*remove*//*?} else {*/discard/*?}*/();
    helper.succeed();
  }

  //? if <1.20.5 {
  /*/^* Components are kept in the NBT of the stack: writing back what was read must not lose it ^/
  @GameTest(template = EMPTY_STRUCTURE)
  public void componentsKeepNbt(GameTestHelper helper) {
    ItemStack stack = mark(new ItemStack(Items.DIAMOND_CHESTPLATE));
    var data = stack.get(DataComponents.CUSTOM_DATA);
    stack.set(DataComponents.CUSTOM_DATA, data);
    helper.assertTrue(isMarked(stack), "The custom data was lost");
    stack.getOrCreateTag().putBoolean("other", true);
    helper.assertFalse(data.contains("other"), "The component changed with the stack");

    /^? if >=1.19.4 {^/var registries = helper.getLevel().registryAccess();
    var trim = new net.minecraft.world.item.armortrim.ArmorTrim(
      registries.registryOrThrow(net.minecraft.core.registries.Registries.TRIM_MATERIAL).holders().findFirst().orElseThrow(),
      registries.registryOrThrow(net.minecraft.core.registries.Registries.TRIM_PATTERN).holders().findFirst().orElseThrow());
    stack.set(DataComponents.TRIM, trim);
    helper.assertTrue(trim.equals(stack.get(DataComponents.TRIM)), "The armor trim was lost");
    helper.assertTrue(net.minecraft.world.item.armortrim.ArmorTrim.getTrim(registries, stack, true).isPresent(), "Minecraft does not see the armor trim");/^?}^/
    helper.succeed();
  }
  *///?}

  //? if <1.19.4 {
  /*// Mantle adds the damage types and their tags there, they have to match what the game says about its sources
  @GameTest(template = EMPTY_STRUCTURE)
  public void damageSourcesHaveTags(GameTestHelper helper) {
    java.util.List<String> errors = new java.util.ArrayList<>();
    java.util.List<net.minecraft.world.damagesource.DamageSource> sources = new java.util.ArrayList<>();
    sources.add(net.minecraft.world.damagesource.DamageSource.thrown(helper.spawn(net.minecraft.world.entity.EntityType.SNOWBALL, new net.minecraft.core.BlockPos(1, 2, 1)), null));
    sources.add(net.minecraft.world.damagesource.DamageSource.explosion((net.minecraft.world.level.Explosion)null));
    // all the constants of the game
    for (java.lang.reflect.Field field : net.minecraft.world.damagesource.DamageSource.class.getFields()) {
      if (field.getType() == net.minecraft.world.damagesource.DamageSource.class) {
        try {
          sources.add((net.minecraft.world.damagesource.DamageSource)field.get(null));
        } catch (IllegalAccessException e) {
          throw new IllegalStateException(e);
        }
      }
    }
    for (net.minecraft.world.damagesource.DamageSource source : sources) {
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.IS_FIRE, source.isFire());
      //? if >=1.17
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.IS_FALL, source.isFall());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.IS_PROJECTILE, source.isProjectile());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.IS_EXPLOSION, source.isExplosion());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.BYPASSES_ARMOR, source.isBypassArmor());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.BYPASSES_INVULNERABILITY, source.isBypassInvul());
      //? if >=1.17
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.DAMAGES_HELMET, source.isDamageHelmet());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.BYPASSES_EFFECTS, source.isBypassMagic());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.WITCH_RESISTANT_TO, source.isMagic());
      //? if >=1.17
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.NO_ANGER, source.isNoAggro());
      checkTag(errors, source, slimeknights.mantle.compat.damage.DamageTypeTags.IS_LIGHTNING, source == net.minecraft.world.damagesource.DamageSource.LIGHTNING_BOLT);
    }
    if (!errors.isEmpty()) {
      helper.fail("Wrong tags: " + errors);
    }
    helper.succeed();
  }

  private static void checkTag(java.util.List<String> errors, net.minecraft.world.damagesource.DamageSource source, net.minecraft.tags.TagKey<slimeknights.mantle.compat.damage.DamageType> tag, boolean expected) {
    if (slimeknights.mantle.compat.damage.DamageTypeManager.is(source, tag) != expected) {
      errors.add(source.getMsgId() + " " + tag.location());
    }
  }
  *///?}
}
