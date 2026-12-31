package slimeknights.mantle.recipe.helper;

//? if >=1.21.2 {
/*import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import slimeknights.mantle.Mantle;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/^*
 * Sends recipes to the client, which Minecraft stopped doing in 1.21.2. Books, screens and recipe viewers read them
 * from {@link RecipeHelper#recipes(net.minecraft.world.level.Level)}.
 ^/
public final class RecipeSync {
  /^* Recipes in each packet, to stay below the size limit of 1 MiB ^/
  private static final int BATCH = 250;
  private static final Set<RecipeType<?>> TYPES = ConcurrentHashMap.newKeySet();
  private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

  /^* Recipes received by the client ^/
  private static volatile RecipeMap received = RecipeMap.EMPTY;
  /^* Recipes of the packets that arrived so far, only used in the client thread ^/
  private static final List<RecipeHolder<?>> PENDING = new ArrayList<>();

  private RecipeSync() {}

  /^* Makes the server send all recipes of the type ^/
  public static void addType(RecipeType<?> type) {
    TYPES.add(type);
  }

  /^* Adds an action to run in the client each time it receives the recipes ^/
  public static void addListener(Runnable listener) {
    LISTENERS.add(listener);
  }

  public static RecipeMap getReceived() {
    return received;
  }

  /^* Called from the mod initializer ^/
  public static void init() {
    PayloadTypeRegistry.playS2C().register(Payload.TYPE, Payload.CODEC);
    // books show these
    TYPES.addAll(List.of(RecipeType.CRAFTING, RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING, RecipeType.STONECUTTING, RecipeType.SMITHING));
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
      if (!ServerPlayNetworking.canSend(player, Payload.TYPE)) {
        return;
      }
      List<RecipeHolder<?>> recipes = new ArrayList<>();
      for (RecipeHolder<?> holder : player.level().getServer().getRecipeManager().getRecipes()) {
        if (TYPES.contains(holder.value().getType())) {
          recipes.add(holder);
        }
      }
      for (int i = 0; i == 0 || i < recipes.size(); i += BATCH) {
        int end = Math.min(i + BATCH, recipes.size());
        ServerPlayNetworking.send(player, new Payload(i == 0, end == recipes.size(), List.copyOf(recipes.subList(i, end))));
      }
    });
  }

  /^* Handles the packet in the client ^/
  public static void handle(Payload payload) {
    if (payload.first) {
      PENDING.clear();
    }
    PENDING.addAll(payload.recipes);
    if (payload.last) {
      received = /^? if >=26.3 {^//^createMap(PENDING)^//^?} else {^/RecipeMap.create(PENDING)/^?}^/;
      PENDING.clear();
      IngredientHelper.invalidate();
      LISTENERS.forEach(Runnable::run);
    }
  }

  //? if >=26.3 {
  /^private static RecipeMap createMap(List<RecipeHolder<?>> recipes) {
    com.google.common.collect.ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> byType = com.google.common.collect.ImmutableMultimap.builder();
    java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>>, RecipeHolder<?>> byKey = new java.util.HashMap<>();
    for (RecipeHolder<?> holder : recipes) {
      byType.put(holder.value().getType(), holder);
      byKey.put(holder.id(), holder);
    }
    return new RecipeMap(byType.build(), byKey);
  }
  ^///?}

  /^* Forgets the recipes when leaving a server ^/
  public static void clear() {
    PENDING.clear();
    received = RecipeMap.EMPTY;
  }

  /^* Some of the recipes ^/
  public record Payload(boolean first, boolean last, List<RecipeHolder<?>> recipes) implements CustomPacketPayload {
    public static final Type<Payload> TYPE = new Type<>(Mantle.getResource("recipes"));
    public static final StreamCodec<RegistryFriendlyByteBuf,Payload> CODEC = StreamCodec.composite(
      ByteBufCodecs.BOOL, Payload::first,
      ByteBufCodecs.BOOL, Payload::last,
      RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list()), Payload::recipes,
      Payload::new);

    @Override
    public Type<Payload> type() {
      return TYPE;
    }
  }
}
*///?}
