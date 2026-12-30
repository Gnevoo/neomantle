package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.util.ExtraCodecs;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.Optional;
import java.util.UUID;

// Minimal 1.20.5+ ResolvableProfile compatibility record.
public record ResolvableProfile(Optional<String> name, Optional<UUID> id, PropertyMap properties, GameProfile gameProfile) {
  public static final Codec<ResolvableProfile> CODEC = ExtraCodecs.GAME_PROFILE.xmap(ResolvableProfile::new, ResolvableProfile::gameProfile);
  public static final StreamCodec<RegistryFriendlyByteBuf, ResolvableProfile> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

  public ResolvableProfile(GameProfile profile) {
    this(
      profile.getName() == null || profile.getName().isEmpty() ? Optional.empty() : Optional.of(profile.getName()),
      profile.getId() == null || profile.getId().equals(Util.NIL_UUID) ? Optional.empty() : Optional.of(profile.getId()),
      profile.getProperties(),
      profile
    );
  }
}
*///?}
