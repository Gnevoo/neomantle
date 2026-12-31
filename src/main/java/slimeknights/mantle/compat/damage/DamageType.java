package slimeknights.mantle.compat.damage;

//? if <1.19.4 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

// The damage types of 1.19.4, which are data. DamageTypeManager reads them.
public record DamageType(String msgId, String scaling, float exhaustion, String effects, String deathMessageType) {
  // Name of the registry, which does not exist in the game
  public static final ResourceKey<Registry<DamageType>> REGISTRY = ResourceKey.createRegistryKey(new ResourceLocation("damage_type"));
  public static final String NEVER = "never";
  public static final String ALWAYS = "always";
  public static final String WHEN_CAUSED_BY_LIVING_NON_PLAYER = "when_caused_by_living_non_player";

  public static final Codec<DamageType> CODEC = RecordCodecBuilder.create(instance -> instance.group(
    Codec.STRING.fieldOf("message_id").forGetter(DamageType::msgId),
    Codec.STRING.fieldOf("scaling").forGetter(DamageType::scaling),
    Codec.FLOAT.fieldOf("exhaustion").forGetter(DamageType::exhaustion),
    Codec.STRING.optionalFieldOf("effects", "hurt").forGetter(DamageType::effects),
    Codec.STRING.optionalFieldOf("death_message_type", "default").forGetter(DamageType::deathMessageType)
  ).apply(instance, DamageType::new));

  public DamageType(String msgId, float exhaustion) {
    this(msgId, WHEN_CAUSED_BY_LIVING_NON_PLAYER, exhaustion, "hurt", "default");
  }
}
*///?}
