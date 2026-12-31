package slimeknights.mantle.compat.damage;

//? if <1.19.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

// Names of the damage types of the game in 1.19.4
public interface DamageTypes {
  ResourceKey<DamageType> IN_FIRE = create("in_fire");
  ResourceKey<DamageType> LIGHTNING_BOLT = create("lightning_bolt");
  ResourceKey<DamageType> ON_FIRE = create("on_fire");
  ResourceKey<DamageType> LAVA = create("lava");
  ResourceKey<DamageType> HOT_FLOOR = create("hot_floor");
  ResourceKey<DamageType> IN_WALL = create("in_wall");
  ResourceKey<DamageType> CRAMMING = create("cramming");
  ResourceKey<DamageType> DROWN = create("drown");
  ResourceKey<DamageType> STARVE = create("starve");
  ResourceKey<DamageType> CACTUS = create("cactus");
  ResourceKey<DamageType> FALL = create("fall");
  ResourceKey<DamageType> FLY_INTO_WALL = create("fly_into_wall");
  ResourceKey<DamageType> OUT_OF_WORLD = create("out_of_world");
  ResourceKey<DamageType> GENERIC = create("generic");
  ResourceKey<DamageType> MAGIC = create("magic");
  ResourceKey<DamageType> WITHER = create("wither");
  ResourceKey<DamageType> DRAGON_BREATH = create("dragon_breath");
  ResourceKey<DamageType> DRY_OUT = create("dry_out");
  ResourceKey<DamageType> SWEET_BERRY_BUSH = create("sweet_berry_bush");
  ResourceKey<DamageType> FREEZE = create("freeze");
  ResourceKey<DamageType> STALAGMITE = create("stalagmite");
  ResourceKey<DamageType> FALLING_BLOCK = create("falling_block");
  ResourceKey<DamageType> FALLING_ANVIL = create("falling_anvil");
  ResourceKey<DamageType> FALLING_STALACTITE = create("falling_stalactite");
  ResourceKey<DamageType> STING = create("sting");
  ResourceKey<DamageType> MOB_ATTACK = create("mob_attack");
  ResourceKey<DamageType> MOB_ATTACK_NO_AGGRO = create("mob_attack_no_aggro");
  ResourceKey<DamageType> PLAYER_ATTACK = create("player_attack");
  ResourceKey<DamageType> ARROW = create("arrow");
  ResourceKey<DamageType> TRIDENT = create("trident");
  ResourceKey<DamageType> MOB_PROJECTILE = create("mob_projectile");
  ResourceKey<DamageType> FIREWORKS = create("fireworks");
  ResourceKey<DamageType> FIREBALL = create("fireball");
  ResourceKey<DamageType> UNATTRIBUTED_FIREBALL = create("unattributed_fireball");
  ResourceKey<DamageType> WITHER_SKULL = create("wither_skull");
  ResourceKey<DamageType> THROWN = create("thrown");
  ResourceKey<DamageType> INDIRECT_MAGIC = create("indirect_magic");
  ResourceKey<DamageType> THORNS = create("thorns");
  ResourceKey<DamageType> EXPLOSION = create("explosion");
  ResourceKey<DamageType> PLAYER_EXPLOSION = create("player_explosion");
  ResourceKey<DamageType> SONIC_BOOM = create("sonic_boom");
  ResourceKey<DamageType> BAD_RESPAWN_POINT = create("bad_respawn_point");

  private static ResourceKey<DamageType> create(String name) {
    return ResourceKey.create(DamageType.REGISTRY, new ResourceLocation(name));
  }
}
*///?}
