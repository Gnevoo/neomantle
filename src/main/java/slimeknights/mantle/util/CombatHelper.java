package slimeknights.mantle.util;

//? if <1.20.5
/*import net.minecraft.core.registries.BuiltInRegistries;*/
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.event.CriticalHitCallback;
import slimeknights.mantle.item.action.ToolAction;
import slimeknights.mantle.item.action.ToolActions;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Helpers for attacking with weapons */
public class CombatHelper {
  private static final float TO_RADIAN = (float)Math.PI / 180f;
  /** ID for the anti knockback attribute modifier */
  private static final ResourceLocation ANTI_KNOCKBACK_ID = ResourceLocation.fromNamespaceAndPath(Mantle.modId, "anti_knockback");
  /** Attribute modifier to disable knockback on a target */
  //? if >=1.21 {
  private static final AttributeModifier ANTI_KNOCKBACK_MODIFIER = new AttributeModifier(ANTI_KNOCKBACK_ID, 1f, Operation.ADD_VALUE);
  //?} else {
  /*private static final AttributeModifier ANTI_KNOCKBACK_MODIFIER = new AttributeModifier(AttributeIds.uuid(ANTI_KNOCKBACK_ID), ANTI_KNOCKBACK_ID.toString(), 1f, Operation.ADD_VALUE);
  *///?}
  /** Tool action to disable the base knockback of the weapon. Requires replacing left click behavior of your weapon. */
  public static final ToolAction NO_BASE_KNOCKBACK = ToolAction.get("no_base_knockback");

  private CombatHelper() {}

  /** Gets the item stack in the main hand that contributes to attributes. Exposed for benefit of Tinkers' Construct which can optimize these methods for its tools. */
  public static ItemStack getMainhandAttributeStack(LivingEntity entity) {
    // clientside does not use last item stack, so our best choice is the mainhand stack
    if (entity.level().isClientSide) {
      return entity.getMainHandItem();
    }
    // serverside, the last hand item is no longer accessible, so use the current mainhand stack
    return entity.getItemBySlot(EquipmentSlot.MAINHAND);
  }

  /**
   * Gets a modifiable map that is a copy of the modifiers from the given attribute instance. All operations are guaranteed to have a valid set.
   * Note we use a map instead of a full attribute instance as we don't need the cache or other data structures.
   */
  public static Map<Operation, Set<AttributeModifier>> copyModifiers(AttributeInstance instance) {
    Map<Operation, Set<AttributeModifier>> modifiers = new EnumMap<>(Operation.class);
    // getModifiersOrEmpty is private in 1.21, so start with empty sets and populate from the full modifier set
    for (Operation operation : Operation.values()) {
      modifiers.put(operation, new HashSet<>());
    }
    for (AttributeModifier modifier : instance.getModifiers()) {
      modifiers.get(/*? if >=1.20.5 {*/modifier.operation()/*?} else {*//*modifier.getOperation()*//*?}*/).add(modifier);
    }
    return modifiers;
  }

  /** Gets the modifiers from the given stack that apply to the given attribute in the mainhand slot. */
  private static Collection<AttributeModifier> getStackModifiers(ItemStack stack, Holder<Attribute> attribute) {
    if (stack.isEmpty()) {
      return List.of();
    }
    ItemAttributeModifiers component = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
    if (component.modifiers().isEmpty()) {
      return List.of();
    }
    List<AttributeModifier> result = new ArrayList<>();
    for (ItemAttributeModifiers.Entry entry : component.modifiers()) {
      if (entry.attribute().equals(attribute) && entry.slot().test(EquipmentSlot.MAINHAND)) {
        result.add(entry.modifier());
      }
    }
    return result;
  }

  //? if <1.20.5 {
  /*public static float getOffhandAttribute(ItemStack stack, LivingEntity entity, Attribute attribute) {
    return getOffhandAttribute(stack, entity, BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute));
  }
  *///?}

  /** Gets the attribute for the offhand by subtracting mainhand attributes and adding in offhand stack attributes. */
  public static float getOffhandAttribute(ItemStack stack, LivingEntity entity, Holder<Attribute> attribute) {
    AttributeInstance instance = entity.getAttribute(attribute/*? if <1.20.5 {*//*.value()*//*?}*/);
    if (instance == null) {
      return (float) entity.getAttributeBaseValue(attribute/*? if <1.20.5 {*//*.value()*//*?}*/);
    }

    // fetch attributes for both relevant stacks
    ItemStack mainStack = getMainhandAttributeStack(entity);
    Collection<AttributeModifier> mainModifiers = getStackModifiers(mainStack, attribute);
    Collection<AttributeModifier> offhandModifiers = getStackModifiers(stack, attribute);

    // if no modifier changed, can save some work by just using the cached value
    if (mainModifiers.isEmpty() && offhandModifiers.isEmpty()) {
      return (float) instance.getValue();
    }

    // start by creating a modifiable copy of the per operation attribute map
    Map<Operation, Set<AttributeModifier>> modifiers = copyModifiers(instance);
    // remove all mainhand modifiers, matching by ID since that uniquely identifies a modifier
    for (AttributeModifier modifier : mainModifiers) {
      //? if >=1.20.5 {
      modifiers.get(modifier.operation()).removeIf(existing -> existing.id().equals(modifier.id()));
      //?} else {
      /*modifiers.get(modifier.getOperation()).removeIf(existing -> existing.getId().equals(modifier.getId()));
      *///?}
    }
    // add in all offhand modifiers
    for (AttributeModifier modifier : offhandModifiers) {
      // remove any duplicate ID first since modifier equality now checks all fields, not just the ID
      //? if >=1.20.5 {
      Set<AttributeModifier> set = modifiers.get(modifier.operation());
      set.removeIf(existing -> existing.id().equals(modifier.id()));
      //?} else {
      /*Set<AttributeModifier> set = modifiers.get(modifier.getOperation());
      set.removeIf(existing -> existing.getId().equals(modifier.getId()));
      *///?}
      set.add(modifier);
    }
    // compute the value
    return (float) computeAttribute(attribute, instance.getBaseValue(), modifiers);
  }

  /** Computes the value for the given attribute. Copied from {@link AttributeInstance#calculateValue} */
  public static double computeAttribute(Holder<Attribute> attribute, double base, Map<Operation,Set<AttributeModifier>> modifiers) {
    // addition modifiers
    for (AttributeModifier modifier : modifiers.get(Operation.ADD_VALUE)) {
      base += /*? if >=1.20.5 {*/modifier.amount()/*?} else {*//*modifier.getAmount()*//*?}*/;
    }
    // multiply base
    double value = base;
    for (AttributeModifier modifier : modifiers.get(Operation.ADD_MULTIPLIED_BASE)) {
      value += base * /*? if >=1.20.5 {*/modifier.amount()/*?} else {*//*modifier.getAmount()*//*?}*/;
    }
    // multiply total
    for (AttributeModifier modifier : modifiers.get(Operation.ADD_MULTIPLIED_TOTAL)) {
      value *= 1.0 + /*? if >=1.20.5 {*/modifier.amount()/*?} else {*//*modifier.getAmount()*//*?}*/;
    }
    return attribute.value().sanitizeValue(value);
  }

  /** Checks if the given entity can be attacked. */
  public static boolean isAttackable(Entity attacker, Entity target) {
    return target.isAttackable() && !target.skipAttackInteraction(attacker);
  }

  /**
   * Performs an attack, mimicking  {@link Player#attack(Entity)}.
   * For use in {@link net.minecraft.world.item.Item#interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)} primarily,
   * but can also be used to implement custom left click attack behavior.
   *
   * @param stack         Stack used for attacking.
   * @param target        Entity target
   * @param targetLiving  Living entity target. May be different in the case of multipart entities.
   * @param hand          Hand used for attacking.
   */
  public static boolean attack(ItemStack stack, Player player, Entity target, @Nullable LivingEntity targetLiving, InteractionHand hand) {
    return attack(stack, player, target, targetLiving, hand, /*? if <1.19.4 {*//*DamageSource.playerAttack(player)*//*?} else {*/player.damageSources().playerAttack(player)/*?}*/);
  }

  /**
   * Performs an attack, mimicking {@link Player#attack(Entity)} but allowing the damage source to be swapped.
   * For use in {@link net.minecraft.world.item.Item#interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)} primarily,
   * but can also be used to implement custom left click attack behavior.
   *
   * @param stack         Stack used for attacking.
   * @param target        Entity target
   * @param targetLiving  Living entity target. May be different in the case of multipart entities.
   * @param hand          Hand used for attacking.
   * @param damageSource  Damage source to apply
   */
  public static boolean attack(ItemStack stack, Player player, Entity target, @Nullable LivingEntity targetLiving, InteractionHand hand, DamageSource damageSource) {
    if (isAttackable(player, target)) {
      // find damage to deal
      float damage;
      if (hand == InteractionHand.OFF_HAND) {
        damage = getOffhandAttribute(stack, player, Attributes.ATTACK_DAMAGE);
      } else {
        damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      }

      // find enchantment damage. In 1.21 enchantment damage bonuses are registry-driven and computed against the actual target,
      // so this is only available serverside. Matches vanilla Player#getEnchantedDamage minus the base damage.
      float enchantmentDamage = 0.0F;
      if (player.level() instanceof ServerLevel enchantLevel) {
        //? if >=1.21 {
        enchantmentDamage = EnchantmentHelper.modifyDamage(enchantLevel, stack, target, damageSource, damage) - damage;
        //?} elif >=1.20.5 {
        /*enchantmentDamage = EnchantmentHelper.getDamageBonus(stack, target.getType());
        *///?} else {
        /*enchantmentDamage = EnchantmentHelper.getDamageBonus(stack, targetLiving != null ? targetLiving.getMobType() : net.minecraft.world.entity.MobType.UNDEFINED);
        *///?}
      }

      // scale damage cooldown
      float cooldown = hand == InteractionHand.OFF_HAND ? OffhandCooldownTracker.getCooldown(player) : player.getAttackStrengthScale(0.5F);
      damage *= 0.2F + cooldown * cooldown * 0.8F;
      enchantmentDamage *= cooldown;
      if (damage > 0.0F || enchantmentDamage > 0.0F) {
        boolean fullyCharged = cooldown > 0.9F;

        // find knockback
        float knockback;
        if (hand == InteractionHand.OFF_HAND) {
          knockback = getOffhandAttribute(stack, player, Attributes.ATTACK_KNOCKBACK);
        } else {
          knockback = (float) player.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        }

        // enchantment knockback bonus is now folded into the registry-driven knockback pipeline, computed against the target serverside
        if (player.level() instanceof ServerLevel knockbackLevel) {
          //? if >=1.21 {
          knockback = EnchantmentHelper.modifyKnockback(knockbackLevel, stack, target, damageSource, knockback);
          //?} else {
          /*knockback += EnchantmentHelper.getItemEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.KNOCKBACK, stack);
          *///?}
        }
        boolean sprinting = false;
        if (player.isSprinting() && fullyCharged) {
          player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, player.getSoundSource(), 1.0F, 1.0F);
          knockback += 1;
          sprinting = true;
        }

        // find critical
        boolean critical = fullyCharged && player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable() && !player.isSprinting() && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && targetLiving != null;
        float criticalMultiplier = CriticalHitCallback.EVENT.invoker().getMultiplier(player, target, critical ? 1.5f : 1f);
        critical = criticalMultiplier > 1;
        damage *= criticalMultiplier;

        // finish damage enchantments
        damage += enchantmentDamage;

        // check if we can do a sweep attack
        boolean canSweep = fullyCharged && !critical && !sprinting && player.onGround() && /*? if >=1.21.2 {*//*player.getKnownMovement().horizontalDistanceSqr() < Mth.square(player.getSpeed() * 2.5)*//*?} else {*/(player.walkDist - player.walkDistO) < player.getSpeed()/*?}*/ && ToolActions.SWORD_SWEEP.canPerform(stack);

        // fetch health for stat tracking
        float health = 0.0F;
        if (targetLiving != null) {
          health = targetLiving.getHealth();
        }

        // hit the target
        Vec3 movement = target.getDeltaMovement();
        boolean hit;

        // cancel knockback if requested
        if (NO_BASE_KNOCKBACK.canPerform(stack) && targetLiving != null) {
          AttributeInstance knockbackAttribute = targetLiving.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
          //? if >=1.21 {
          if (knockbackAttribute != null && !knockbackAttribute.hasModifier(ANTI_KNOCKBACK_ID)) {
          //?} else {
          /*if (knockbackAttribute != null && !knockbackAttribute.hasModifier(ANTI_KNOCKBACK_MODIFIER)) {
          *///?}
            knockbackAttribute.addTransientModifier(ANTI_KNOCKBACK_MODIFIER);
            hit = target.hurt(damageSource, damage);
            //? if >=1.21 {
            knockbackAttribute.removeModifier(ANTI_KNOCKBACK_ID);
            //?} elif >=1.20.5 {
            /*knockbackAttribute.removeModifier(ANTI_KNOCKBACK_MODIFIER);
            *///?} else {
            /*knockbackAttribute.removeModifier(ANTI_KNOCKBACK_MODIFIER.getId());
            *///?}
          } else {
            hit = target.hurt(damageSource, damage);
          }
        } else {
          hit = target.hurt(damageSource, damage);
        }

        // apply hit effects
        if (hit) {
          // apply knockback
          if (knockback > 0) {
            if (targetLiving != null) {
              targetLiving.knockback(knockback * 0.5f, Mth.sin(player.getYRot() * TO_RADIAN), -Mth.cos(player.getYRot() * TO_RADIAN)/*? if >=26.2 {*//*, damageSource, damage*//*?}*/);
            } else {
              target.push(-Mth.sin(player.getYRot() * TO_RADIAN) * knockback * 0.5F, 0.1D, Mth.cos(player.getYRot() * TO_RADIAN) * knockback * 0.5f);
            }

            player.setDeltaMovement(player.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
            player.setSprinting(false);
          }

          // sweep attack
          if (canSweep) {
            // sweeping ratio is now an attribute rather than a queryable enchantment level
            //? if >=1.21 {
            float sweepDamage = 1 + (float) player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * damage;
            //?} else {
            /*float sweepDamage = 1 + EnchantmentHelper.getSweepingDamageRatio(player) * damage;
            *///?}
            for (LivingEntity living : player.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(1.0D, 0.25D, 1.0D))) {
              //? if >=1.20.5 {
              double entityReachSq = Mth.square(player.entityInteractionRange());
              //?} else {
              /*double entityReachSq = 9.0;
              *///?}
              if (living != player && living != targetLiving && !player.isAlliedTo(living) && (!(living instanceof ArmorStand armorStand) || !armorStand.isMarker()) && player.distanceToSqr(living) < entityReachSq) {
                living.knockback(0.4f, Mth.sin(player.getYRot() * TO_RADIAN), -Mth.cos(player.getYRot() * TO_RADIAN)/*? if >=26.2 {*//*, damageSource, damage*//*?}*/);
                // apply enchantment damage to swept entities and run their post attack effects, matching vanilla Player#attack
                float sweepDamageFinal = sweepDamage;
                //? if >=1.21 {
                if (player.level() instanceof ServerLevel sweepServer) {
                  sweepDamageFinal = EnchantmentHelper.modifyDamage(sweepServer, stack, living, damageSource, sweepDamage);
                }
                //?}
                living.hurt(damageSource, sweepDamageFinal);
                //? if >=1.21 {
                if (player.level() instanceof ServerLevel sweepServer) {
                  EnchantmentHelper.doPostAttackEffects(sweepServer, living, damageSource);
                }
                //?}
              }
            }

            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(), 1.0F, 1.0F);
            //? if >=1.21.11 {
            /*if (player.level() instanceof ServerLevel particles) {
              double offsetX = -Mth.sin(player.getYRot() * TO_RADIAN);
              double offsetZ = Mth.cos(player.getYRot() * TO_RADIAN);
              particles.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, player.getX() + offsetX, player.getY(0.5), player.getZ() + offsetZ, 0, offsetX, 0, offsetZ, 0);
            }
            *///?} else
            player.sweepAttack();
          }

          // sync player motion
          if (target instanceof ServerPlayer serverTarget && target./*? if >=26.3 {*//*syncVelocity*//*?} else {*/hurtMarked/*?}*/) {
            serverTarget.connection.send(new ClientboundSetEntityMotionPacket(target));
            target./*? if >=26.3 {*//*syncVelocity*//*?} else {*/hurtMarked/*?}*/ = false;
            target.setDeltaMovement(movement);
          }

          // apply hit effects
          if (critical) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, player.getSoundSource(), 1.0F, 1.0F);
            player.crit(target);
          } else if (!canSweep) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), fullyCharged ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, player.getSoundSource(), 1, 1);
          }
          if (enchantmentDamage > 0.0F) {
            player.magicCrit(target);
          }

          // enchantment post effects. doPostHurtEffects/doPostDamageEffects were merged into doPostAttackEffects,
          // which also handles registry-driven effects like fire aspect. Runs serverside only.
          player.setLastHurtMob(target);

          // handle multipart
          Entity parent = target instanceof EnderDragonPart part ? part.parentMob : target;

          // damage the tool
          if (!player.level().isClientSide && !stack.isEmpty() && parent instanceof LivingEntity living) {
            //? if >=1.21 {
            boolean hurt = stack.hurtEnemy(living, player);
            if (hurt) {
              stack.postHurtEnemy(living, player);
            }
            //?} else {
            /*stack.hurtEnemy(living, player);
            *///?}
            if (stack.isEmpty()) {
              player.setItemInHand(hand, ItemStack.EMPTY);
            }
          }
          if (player.level() instanceof ServerLevel postServer) {
            //? if >=1.21 {
            EnchantmentHelper.doPostAttackEffects(postServer, target, damageSource);
            //?} else {
            /*if (targetLiving != null) {
              EnchantmentHelper.doPostHurtEffects(targetLiving, player);
              int fireAspect = EnchantmentHelper.getItemEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT, stack);
              if (fireAspect > 0) {
                targetLiving.igniteForSeconds(fireAspect * 4);
              }
            }
            EnchantmentHelper.doPostDamageEffects(player, target);
            *///?}
          }

          // stats
          if (targetLiving != null) {
            float damageDealt = health - targetLiving.getHealth();
            player.awardStat(Stats.DAMAGE_DEALT, Math.round(damageDealt * 10f));
            // particles
            if (player.level() instanceof ServerLevel server && damageDealt > 2f) {
              server.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5D), target.getZ(), (int)((double)damageDealt * 0.5D), 0.1D, 0.0D, 0.1D, 0.2D);
            }
          }
          player.causeFoodExhaustion(0.1F);
        } else {
          player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, player.getSoundSource(), 1.0F, 1.0F);
        }
      }
      // apply cooldown
      if (hand == InteractionHand.OFF_HAND) {
        OffhandCooldownTracker.applyCooldown(player, getOffhandAttribute(stack, player, Attributes.ATTACK_SPEED), 20);
      } else {
        player.resetAttackStrengthTicker();
      }
      return true;
    }
    return false;
  }


  /* Damage source creation */

  /** Makes a damage source from the given key */
  public static Holder<DamageType> damageType(RegistryAccess access, ResourceKey<DamageType> key) {
    return /*? if <1.19.4 {*//*Holder.direct(slimeknights.mantle.compat.damage.DamageTypeManager.get(key))*//*?} else {*/access.registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key)/*?}*/;
  }

  /** Makes a damage source from the given key */
  public static DamageSource damageSource(RegistryAccess access, ResourceKey<DamageType> key) {
    return /*? if <1.19.4 {*//*new slimeknights.mantle.compat.damage.TypedDamageSource(key, null, null)*//*?} else {*/new DamageSource(damageType(access, key))/*?}*/;
  }

  /** Makes a damage source from the given key */
  public static DamageSource damageSource(Level level, ResourceKey<DamageType> key) {
    return /*? if <1.19.4 {*//*new slimeknights.mantle.compat.damage.TypedDamageSource(key, null, null)*//*?} else {*/new DamageSource(damageType(level.registryAccess(), key))/*?}*/;
  }

  /** Makes a damage source from the given key for direct damage from an entity. */
  public static DamageSource damageSource(ResourceKey<DamageType> key, Entity entity) {
    return /*? if <1.19.4 {*//*new slimeknights.mantle.compat.damage.TypedDamageSource(key, entity, entity)*//*?} else {*/new DamageSource(damageType(entity.level().registryAccess(), key), entity)/*?}*/;
  }

  /** Makes a damage source from the given key for indirect damage, such as from a projectile. */
  public static DamageSource damageSource(ResourceKey<DamageType> key, Entity direct, @Nullable Entity causing) {
    return /*? if <1.19.4 {*//*new slimeknights.mantle.compat.damage.TypedDamageSource(key, direct, causing)*//*?} else {*/new DamageSource(damageType(direct.level().registryAccess(), key), direct, causing)/*?}*/;
  }
}
