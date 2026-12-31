package slimeknights.mantle.compat.damage;

//? if <1.19.4 {
/*import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

// Damage source with a type, which behaves as the tags of that type say
public class TypedDamageSource extends DamageSource {
  private final ResourceKey<DamageType> key;
  private final DamageType type;
  @Nullable
  private final Entity direct;
  @Nullable
  private final Entity causing;

  public TypedDamageSource(ResourceKey<DamageType> key, @Nullable Entity direct, @Nullable Entity causing) {
    this(key, DamageTypeManager.get(key), direct, causing);
  }

  private TypedDamageSource(ResourceKey<DamageType> key, DamageType type, @Nullable Entity direct, @Nullable Entity causing) {
    super(type.msgId());
    this.key = key;
    this.type = type;
    this.direct = direct;
    this.causing = causing;
  }

  public ResourceKey<DamageType> typeKey() {
    return this.key;
  }

  public DamageType type() {
    return this.type;
  }

  private boolean is(net.minecraft.tags.TagKey<DamageType> tag) {
    return DamageTypeManager.is(this.key, tag);
  }

  @Nullable
  @Override
  public Entity getDirectEntity() {
    return this.direct;
  }

  @Nullable
  @Override
  public Entity getEntity() {
    return this.causing;
  }

  @Override
  public boolean isProjectile() {
    return super.isProjectile() || is(DamageTypeTags.IS_PROJECTILE);
  }

  @Override
  public boolean isExplosion() {
    return super.isExplosion() || is(DamageTypeTags.IS_EXPLOSION);
  }

  @Override
  public boolean isBypassArmor() {
    return super.isBypassArmor() || is(DamageTypeTags.BYPASSES_ARMOR);
  }

  //? if >=1.17 {
  @Override
  public boolean isDamageHelmet() {
    return super.isDamageHelmet() || is(DamageTypeTags.DAMAGES_HELMET);
  }
  //?}

  @Override
  public boolean isBypassInvul() {
    return super.isBypassInvul() || is(DamageTypeTags.BYPASSES_INVULNERABILITY);
  }

  @Override
  public boolean isBypassMagic() {
    return super.isBypassMagic() || is(DamageTypeTags.BYPASSES_EFFECTS);
  }

  //? if >=1.19 {
  @Override
  public boolean isBypassEnchantments() {
    return super.isBypassEnchantments() || is(DamageTypeTags.BYPASSES_ENCHANTMENTS);
  }
  //?}

  @Override
  public boolean isFire() {
    return super.isFire() || is(DamageTypeTags.IS_FIRE);
  }

  //? if >=1.17 {
  @Override
  public boolean isNoAggro() {
    return super.isNoAggro() || is(DamageTypeTags.NO_ANGER);
  }
  //?}

  @Override
  public boolean isMagic() {
    return super.isMagic() || is(DamageTypeTags.WITCH_RESISTANT_TO);
  }

  //? if >=1.17 {
  @Override
  public boolean isFall() {
    return super.isFall() || is(DamageTypeTags.IS_FALL);
  }
  //?}

  @Override
  public float getFoodExhaustion() {
    return this.type.exhaustion();
  }

  @Override
  public boolean scalesWithDifficulty() {
    return switch (this.type.scaling()) {
      case DamageType.NEVER -> false;
      case DamageType.ALWAYS -> true;
      default -> this.causing instanceof LivingEntity && !(this.causing instanceof Player);
    };
  }

  @Nullable
  @Override
  public Vec3 getSourcePosition() {
    return this.causing != null ? this.causing.position() : null;
  }

  @Override
  public Component getLocalizedDeathMessage(LivingEntity killed) {
    Entity killer = this.causing != null ? this.causing : this.direct;
    if (killer == null) {
      return super.getLocalizedDeathMessage(killed);
    }
    String message = "death.attack." + this.msgId;
    ItemStack stack = this.causing instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
    return !stack.isEmpty() && stack.hasCustomHoverName()
      ? Component.translatable(message + ".item", killed.getDisplayName(), killer.getDisplayName(), stack.getDisplayName())
      : Component.translatable(message, killed.getDisplayName(), killer.getDisplayName());
  }

  @Override
  public String toString() {
    return "DamageSource (" + this.key.location() + ")";
  }
}
*///?}
