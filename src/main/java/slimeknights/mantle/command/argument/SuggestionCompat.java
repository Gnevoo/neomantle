package slimeknights.mantle.command.argument;

//? if >=26.4 {
/*import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.util.concurrent.CompletableFuture;

/^* Suggestions that the server has to give, as Minecraft no longer accepts those it does not know how to send ^/
public class SuggestionCompat {
  private SuggestionCompat() {}

  /^* Gives suggestions from the server ^/
  public static <S> SuggestionProvider<S> server(SuggestionProvider<SuggestionContext> provider) {
    return new ServerOnlyCustomSuggestion() {
      @SuppressWarnings("unchecked")
      @Override
      public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        return provider.getSuggestions((CommandContext<SuggestionContext>) context, builder);
      }
    }.toBrigadier();
  }

  /^* Same as {@link #server(SuggestionProvider)}, they no longer have a name ^/
  public static <S> SuggestionProvider<S> register(ResourceLocation name, SuggestionProvider<SuggestionContext> provider) {
    return server(provider);
  }
}
*///?}
