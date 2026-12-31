package slimeknights.mantle.command.argument;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
//? if >=1.19
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
//? if >=26.4 {
/*import net.minecraft.commands.suggestions.SuggestionContext.ElementSuggestionType;
*///?} else
//? if >=1.18.2
import net.minecraft.commands.SharedSuggestionProvider.ElementSuggestionType;
//? if <26.4
//? if >=1.19
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import slimeknights.mantle.command.argument.ResourceOrTagKeyArgument.Result;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/** Argument that can be either a tag or a value. Like {@link net.minecraft.commands.arguments.ResourceOrTagKeyArgument} but without a required registry. */
public record ResourceOrTagKeyArgument<T>(@Nullable ResourceKey<? extends Registry<T>> registry) implements /*? if >=26.4 {*//*net.minecraft.commands.arguments.SerializableArgument.ContextFree<Result>*//*?} else {*/ArgumentType<Result>/*?}*/ {
  private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012", "#skeletons", "#minecraft:skeletons");

  //? if >=26.4 {
  /*public static final net.minecraft.commands.arguments.SerializableArgument.Type<ResourceOrTagKeyArgument<?>> TYPE = createType();

  /^* Creates the type that saves and sends this argument ^/
  @SuppressWarnings({"unchecked", "rawtypes"})
  private static net.minecraft.commands.arguments.SerializableArgument.Type<ResourceOrTagKeyArgument<?>> createType() {
    com.mojang.serialization.MapCodec<ResourceOrTagKeyArgument<?>> codec = ResourceLocation.CODEC.optionalFieldOf("registry").xmap(
      name -> new ResourceOrTagKeyArgument(name.map(ResourceKey::createRegistryKey).orElse(null)),
      argument -> java.util.Optional.ofNullable(argument.registry).map(ResourceKey::location));
    net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, ResourceOrTagKeyArgument<?>> streamCodec = net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8.map(
      name -> new ResourceOrTagKeyArgument(name.isEmpty() ? null : ResourceKey.createRegistryKey(ResourceLocation.parse(name))),
      argument -> argument.registry == null ? "" : argument.registry.location().toString());
    return new net.minecraft.commands.arguments.SerializableArgument.Type<>(codec, streamCodec);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Override
  public net.minecraft.commands.arguments.SerializableArgument.Type<? extends net.minecraft.commands.arguments.SerializableArgument.ContextFree<Result>> type() {
    return (net.minecraft.commands.arguments.SerializableArgument.Type) TYPE;
  }

  /^* Creates an argument ^/
  public static ArgumentType<Result> key() {
    return new ResourceOrTagKeyArgument<>(null).toBrigadier();
  }

  /^* Creates an argument ^/
  public static <T> ArgumentType<Result> registry(ResourceKey<? extends Registry<T>> registry) {
    return new ResourceOrTagKeyArgument<>(registry).toBrigadier();
  }
  *///?} else {
  /** Creates an argument */
  public static ResourceOrTagKeyArgument<?> key() {
    return new ResourceOrTagKeyArgument<>(null);
  }

  /** Creates an argument */
  public static <T> ResourceOrTagKeyArgument<T> registry(ResourceKey<? extends Registry<T>> registry) {
    return new ResourceOrTagKeyArgument<>(registry);
  }
  //?}

  /** Gets the result */
  public static Result get(CommandContext<CommandSourceStack> context, String key) {
    return context.getArgument(key, Result.class);
  }

  @Override
  public Result parse(StringReader reader) throws CommandSyntaxException {
    // tag
    if (reader.canRead() && reader.peek() == '#') {
      int pos = reader.getCursor();
      try {
        reader.skip();
        return new Result(ResourceLocation.read(reader), true);
      } catch (CommandSyntaxException ex) {
        reader.setCursor(pos);
        throw ex;
      }
    }
    return new Result(ResourceLocation.read(reader), false);
  }

  //? if >=26.4 {
  /*@Override
  public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends net.minecraft.commands.suggestions.SuggestionContext> context, SuggestionsBuilder builder) {
    return registry == null ? Suggestions.empty() : context.getSource().suggestRegistryElements(context, registry, ElementSuggestionType.ALL, builder);
  }
  *///?} elif <1.18.2 {
  /*@Override
  public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
    if (registry != null && context.getSource() instanceof SharedSuggestionProvider suggestions) {
      return suggestions.registryAccess().registry(registry).map(values -> {
        SharedSuggestionProvider.suggestResource(slimeknights.mantle.compat.registry.Holders.tagNames(values).map(TagKey::location).toList(), builder, "#");
        return SharedSuggestionProvider.suggestResource(values.keySet(), builder);
      }).orElseGet(Suggestions::empty);
    }
    return Suggestions.empty();
  }
  *///?} else {
  @Override
  public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
    if (registry != null && context.getSource() instanceof SharedSuggestionProvider suggestions) {
      return suggestions.suggestRegistryElements(registry, ElementSuggestionType.ALL, builder, context/*? if >=26.3 {*//*, value -> true*//*?}*/);
    }
    return Suggestions.empty();
  }
  //?}

  @Override
  public Collection<String> getExamples() {
    return EXAMPLES;
  }

  /** Result for this argument type */
  public record Result(ResourceLocation location, boolean isTag) {
    /** Creates a resource key from the result */
    public <T> TagKey<T> resource(ResourceKey<? extends Registry<T>> registry) {
      if (isTag) {
        throw new IllegalStateException("Cannot create a resource key for a tag result");
      } else {
        return TagKey.create(registry, location);
      }
    }

    /** Creates a tag key from the result */
    public <T> TagKey<T> tag(ResourceKey<? extends Registry<T>> registry) {
      if (isTag) {
        return TagKey.create(registry, location);
      } else {
        throw new IllegalStateException("Cannot create a tag for a value result");
      }
    }

    /** Creates a tag entry from this result */
    public TagEntry tagEntry() {
      if (isTag) {
        return TagEntry.tag(location);
      } else {
        return TagEntry.element(location);
      }
    }

    /** Gets a string representation of this result */
    @Override
    public String toString() {
      if (isTag) {
        return '#' + location.toString();
      }
      return location.toString();
    }
  }

  //? if <1.19 {
  /*// Saves and sends the argument
  public static class Info<T> implements net.minecraft.commands.synchronization.ArgumentSerializer<ResourceOrTagKeyArgument<T>> {
    @Override
    public void serializeToJson(ResourceOrTagKeyArgument<T> argument, JsonObject json) {
      if (argument.registry != null) {
        json.addProperty("registry", argument.registry.location().toString());
      }
    }

    @Override
    public void serializeToNetwork(ResourceOrTagKeyArgument<T> argument, FriendlyByteBuf buffer) {
      buffer.writeUtf(argument.registry == null ? "" : argument.registry.location().toString());
    }

    @Override
    public ResourceOrTagKeyArgument<T> deserializeFromNetwork(FriendlyByteBuf buffer) {
      String name = buffer.readUtf(Short.MAX_VALUE);
      return new ResourceOrTagKeyArgument<>(name.isEmpty() ? null : ResourceKey.createRegistryKey(new ResourceLocation(name)));
    }
  }
  *///?} elif <26.4 {
  /** Apparently you need all this to serialize argument info */
  public static class Info<T> implements ArgumentTypeInfo<ResourceOrTagKeyArgument<T>, ResourceOrTagKeyArgument.Info<T>.Template> {
    @Override
    public void serializeToJson(Template template, JsonObject json) {
      if (template.registry != null) {
        json.addProperty("registry", template.registry.location().toString());
      }
    }

    @Override
    public void serializeToNetwork(Template template, FriendlyByteBuf buffer) {
      if (template.registry != null) {
        buffer.writeResourceLocation(template.registry.location());
      } else {
        buffer.writeUtf("");
      }
    }

    @Override
    public Template deserializeFromNetwork(FriendlyByteBuf buffer) {
      String str = buffer.readUtf(Short.MAX_VALUE);
      if (str.isEmpty()) {
        return new Template(null);
      }
      return new Template(ResourceKey.createRegistryKey(ResourceLocation.parse(str)));
    }

    @Override
    public Template unpack(ResourceOrTagKeyArgument<T> argument) {
      return new Template(argument.registry);
    }

    public class Template implements ArgumentTypeInfo.Template<ResourceOrTagKeyArgument<T>> {
      @Nullable
      private final ResourceKey<? extends Registry<T>> registry;

      public Template(@Nullable ResourceKey<? extends Registry<T>> registry) {
        this.registry = registry;
      }

      @Override
      public ResourceOrTagKeyArgument<T> instantiate(CommandBuildContext commandBuildContext) {
        return new ResourceOrTagKeyArgument<>(registry);
      }

      @Override
      public ArgumentTypeInfo<ResourceOrTagKeyArgument<T>, ?> type() {
        return Info.this;
      }
    }
  }
  //?}
}
