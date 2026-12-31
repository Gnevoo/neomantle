package slimeknights.mantle.registration.deferred;

//? if >=26.4 {
/*import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.Registries;
import slimeknights.mantle.registration.RegistryEntry;

import java.util.function.Supplier;

/^* Register for argument types ^/
public class ArgumentTypeDeferredRegister extends DeferredRegisterWrapper<SerializableArgument.Type<?>> {
  public ArgumentTypeDeferredRegister(String modID) {
    super(Registries.COMMAND_ARGUMENT_TYPE, modID);
  }

  /^* Registers an argument type, the argument has to return it in {@link SerializableArgument#type()} ^/
  public <A extends SerializableArgument<?>> RegistryEntry<SerializableArgument.Type<?>, SerializableArgument.Type<A>> register(String name, Supplier<SerializableArgument.Type<A>> supplier) {
    return register.register(name, supplier);
  }
}
*///?} elif <1.19 {
/*import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.commands.synchronization.ArgumentTypes;
import net.minecraft.commands.synchronization.EmptyArgumentSerializer;

import java.util.function.Supplier;

/^* Register for argument types, which had no registry ^/
public class ArgumentTypeDeferredRegister {
  private final String modID;

  public ArgumentTypeDeferredRegister(String modID) {
    this.modID = modID;
  }

  /^* Registers an argument type ^/
  public <A extends ArgumentType<?>> void register(String name, Class<A> argumentClass, Supplier<ArgumentSerializer<A>> supplier) {
    ArgumentTypes.register(modID + ":" + name, argumentClass, supplier.get());
  }

  /^* Registers an argument type without properties ^/
  public <A extends ArgumentType<?>> void registerSingleton(String name, Class<A> argumentClass, Supplier<A> supplier) {
    register(name, argumentClass, () -> new EmptyArgumentSerializer<>(supplier));
  }
}
*///?} else {
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import slimeknights.mantle.registration.RegistryEntry;

import java.util.function.Supplier;

/** Register for argument types that automatically handles registering with the class of the argument */
@SuppressWarnings("UnusedReturnValue")
public class ArgumentTypeDeferredRegister extends DeferredRegisterWrapper<ArgumentTypeInfo<?,?>> {
  public ArgumentTypeDeferredRegister(String modID) {
    super(Registries.COMMAND_ARGUMENT_TYPE, modID);
  }

  /**
   * Registers an argument type
   * @param name           Name of the argument
   * @param argumentClass  Class of the argument
   * @param supplier       Supplier to the argument info
   * @param <A>  Argument type
   * @param <T>  Argument info template type
   * @param <I>  Argument info type
   * @return  Registry object
   */
  public <A extends ArgumentType<?>,T extends ArgumentTypeInfo.Template<A>,I extends ArgumentTypeInfo<A,T>> RegistryEntry<ArgumentTypeInfo<?,?>, I> register(String name, Class<? super A> argumentClass, Supplier<I> supplier) {
    return register.register(name, () -> {
      I info = supplier.get();
      ArgumentTypeInfos.BY_CLASS.put(argumentClass, info);
      return info;
    });
  }

  /**
   * Registers a context free singleton argument
   * @param name           Name of the argument
   * @param argumentClass  Class of the argument
   * @param supplier       Supplier to the argument default
   * @param <A>  Argument type
   * @return  Registry object
   */
  public <A extends ArgumentType<?>> RegistryEntry<ArgumentTypeInfo<?,?>, SingletonArgumentInfo<A>> registerSingleton(String name, Class<A> argumentClass, Supplier<A> supplier) {
    return register(name, argumentClass, () -> SingletonArgumentInfo.contextFree(supplier));
  }
}
//?}
