package slimeknights.mantle.registration.deferred;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import slimeknights.mantle.registration.RegistryEntry;
import slimeknights.mantle.registration.object.EntityObject;

import java.util.function.Supplier;

/**
 * Deferred register for an entity, building the type from a builder instance and adding an egg
 */
@SuppressWarnings("unused")
public class EntityTypeDeferredRegister extends DeferredRegisterWrapper<EntityType<?>> {

  private final SynchronizedDeferredRegister<Item> itemRegistry;
  public EntityTypeDeferredRegister(String modID) {
    super(Registries.ENTITY_TYPE, modID);
    itemRegistry = SynchronizedDeferredRegister.create(Registries.ITEM, modID);
  }


  /**
   * Registers a entity type for the given entity type builder
   * @param name  Entity name
   * @param sup   Entity builder instance
   * @param <T>   Entity class type
   * @return  Entity registry object
   */
  public <T extends Entity> RegistryEntry<EntityType<?>, EntityType<T>> register(String name, Supplier<EntityType.Builder<T>> sup) {
    //? if >=1.20.5 {
    return register.register(name, () -> sup.get().build(/*? if >=1.21.2 {*//*net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, resource(name))*//*?}*/));
    //?} else {
    /*return register.register(name, () -> {
      // the game reports an error for every entity that is not in its data fixers
      boolean check = net.minecraft.SharedConstants.CHECK_DATA_FIXER_SCHEMA;
      net.minecraft.SharedConstants.CHECK_DATA_FIXER_SCHEMA = false;
      try {
        return sup.get().build(resource(name).toString());
      } finally {
        net.minecraft.SharedConstants.CHECK_DATA_FIXER_SCHEMA = check;
      }
    });
    *///?}
  }

  /**
   * Registers a entity type for the given entity type builder, and registers a spawn egg for it
   * @param name       Entity name
   * @param sup        Entity builder instance
   * @param primary    Primary egg color
   * @param secondary  Secondary egg color
   * @param <T>   Entity class type
   * @return  Entity registry object
   */
  public <T extends Mob> EntityObject<T> registerWithEgg(String name, Supplier<EntityType.Builder<T>> sup, int primary, int secondary) {
    RegistryEntry<EntityType<?>, EntityType<T>> object = register(name, sup);
    //? if >=1.21.9 {
    /*return new EntityObject<>(object, itemRegistry.register(name + "_spawn_egg", () -> {
      SpawnEggItem egg = new SpawnEggItem(new Item.Properties()./^? if >=26.4 {^//^spawns^//^?} else {^/spawnEgg/^?}^/(object.get()));
      slimeknights.mantle.client.model.item.ItemColorRegistry.register((stack, index) -> 0xFF000000 | (index == 0 ? primary : secondary), egg);
      return egg;
    }));
    *///?} elif >=1.21.4 {
    /*return new EntityObject<>(object, itemRegistry.register(name + "_spawn_egg", () -> {
      SpawnEggItem egg = new SpawnEggItem(object.get(), new Item.Properties());
      slimeknights.mantle.client.model.item.ItemColorRegistry.register((stack, index) -> 0xFF000000 | (index == 0 ? primary : secondary), egg);
      return egg;
    }));
    *///?} else {
    return new EntityObject<>(object, itemRegistry.register(name + "_spawn_egg", () -> new SpawnEggItem(object.get(), primary, secondary, new Item.Properties())));
    //?}
  }
}
