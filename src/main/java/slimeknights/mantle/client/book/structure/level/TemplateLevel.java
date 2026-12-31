// Credit to Immersive Engineering and blusunrize for this class
// See: https://github.com/BluSunrize/ImmersiveEngineering/blob/1.18/src/main/java/blusunrize/immersiveengineering/common/util/fakeworld/TemplateWorld.java
package slimeknights.mantle.client.book.structure.level;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.InactiveProfiler;
//? if >=1.20.3 {
import net.minecraft.world.TickRateManager;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
//? if >=1.19.3
import net.minecraft.world.flag.FeatureFlagSet;
//? if >=1.20.5 <26.3
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
//? if >=1.17
import net.minecraft.world.level.entity.LevelEntityGetter;
//? if >=1.17
import net.minecraft.world.level.gameevent.GameEvent;
//? if >=1.19
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.Fluid;
//? if >=1.20.5
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
//? if >=1.18
import net.minecraft.world.ticks.BlackholeTickAccess;
//? if >=1.18
import net.minecraft.world.ticks.LevelTickAccess;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * World implementation for the book structures
 */
public class TemplateLevel extends Level /*? if >=26.1 {*//*implements net.minecraft.client.renderer.block.BlockAndTintGetter *//*?}*/{

  //? if >=1.20.5 {
  private final Map<MapId, MapItemSavedData> maps = new HashMap<>();
  //?} else {
  /*private final Map<String, MapItemSavedData> maps = new HashMap<>();
  *///?}
  private final Scoreboard scoreboard = new Scoreboard();
  //? if >=1.20.3 {
  private final TickRateManager tickRateManager = new TickRateManager();
  //? if >=1.21.9 {
  /*private final net.minecraft.world.level.border.WorldBorder worldBorder = new net.minecraft.world.level.border.WorldBorder();

  @Override
  public net.minecraft.world.level.border.WorldBorder getWorldBorder() {
    return this.worldBorder;
  }
  *///?}
  //? if >=26.1 {
  /*/^* The structures are drawn without shade ^/
  private static final net.minecraft.world.level.CardinalLighting NO_SHADE = new net.minecraft.world.level.CardinalLighting(1, 1, 1, 1, 1, 1);
  private net.minecraft.world.attribute.EnvironmentAttributeSystem environmentAttributes;

  @Override
  public net.minecraft.world.level.CardinalLighting cardinalLighting() {
    return NO_SHADE;
  }

  @Override
  public int getBlockTint(BlockPos pos, net.minecraft.world.level.ColorResolver resolver) {
    return resolver.getColor(getBiome(pos).value(), pos.getX(), pos.getZ());
  }

  @Override
  public net.minecraft.world.clock.ClockManager clockManager() {
    /^? if >=26.3 {^/
    /^return clock -> new net.minecraft.world.clock.ClockInstance() {
      @Override
      public long totalTicks() {
        return 0;
      }

      @Override
      public float partialTick() {
        return 0;
      }

      @Override
      public float rate() {
        return 0;
      }

      @Override
      public boolean isPaused() {
        return true;
      }
    };
    ^//^?} else {^/
    return clock -> 0;
    /^?}^/
  }

  @Override
  public net.minecraft.world.attribute.EnvironmentAttributeSystem environmentAttributes() {
    if (this.environmentAttributes == null) {
      this.environmentAttributes = net.minecraft.world.attribute.EnvironmentAttributeSystem.builder().addDefaultLayers(this).build();
    }
    return this.environmentAttributes;
  }
  *///?}
  //?}
  //? if >=1.21.4 {
  /*@Override
  public java.util.Collection<net.minecraft.world.entity.boss.EnderDragonPart> dragonParts() {
    return List.of();
  }
  *///?}

  //? if >=1.21.11 <26.1 {
  /*@Nullable
  private net.minecraft.world.attribute.EnvironmentAttributeSystem environmentAttributes;

  @Override
  public net.minecraft.world.attribute.EnvironmentAttributeSystem environmentAttributes() {
    // the constructor of the level may already ask for it
    if (this.environmentAttributes == null) {
      this.environmentAttributes = net.minecraft.world.attribute.EnvironmentAttributeSystem.builder().addDefaultLayers(this).build();
    }
    return this.environmentAttributes;
  }
  *///?}

  //? if <1.21.2
  private final RecipeManager recipeManager;
  private final TemplateChunkSource chunkSource;

  public TemplateLevel(List<StructureBlockInfo> blocks, Predicate<BlockPos> shouldShow) {
    super(
      new FakeLevelData(), Level.OVERWORLD,
      //? if <1.19.4 {
      /*// 1.19.3 levels take no registry access in the constructor
      *///?} else {
      Objects.requireNonNull(Minecraft.getInstance().level).registryAccess(),
      //?}
      //? if <1.18.2 {
      /*Objects.requireNonNull(Minecraft.getInstance().level).registryAccess().registryOrThrow(Registries.DIMENSION_TYPE).getOrThrow(net.minecraft.world.level.dimension.DimensionType.OVERWORLD_LOCATION),
      *///?} else
      Objects.requireNonNull(Minecraft.getInstance().level).registryAccess().registryOrThrow(Registries.DIMENSION_TYPE).getHolderOrThrow(BuiltinDimensionTypes.OVERWORLD),
      /*? if >=1.21.2 {*//**//*?} else {*/() -> InactiveProfiler.INSTANCE, /*?}*/true, /*? if <1.19 {*//*false, *//*?} elif <26.4 {*/false, 0, /*?}*/0
    );

    // RecipeManager now requires a registry lookup, reuse the client level's registries
    //? if >=1.20.5 <1.21.2 {
    this.recipeManager = new RecipeManager(Objects.requireNonNull(Minecraft.getInstance().level).registryAccess());
    //?} elif <1.20.5 {
    /*this.recipeManager = new RecipeManager();
    *///?}
    this.chunkSource = new TemplateChunkSource(blocks, this, shouldShow);
  }

  @Override
  public void sendBlockUpdated(@Nonnull BlockPos pos, @Nonnull BlockState oldState, @Nonnull BlockState newState, int flags) {}

  //? if <1.19 {
  /*@Override
  public void playSound(@Nullable Player player, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch) {}

  @Override
  public void playSound(@Nullable Player player, Entity entity, SoundEvent sound, SoundSource source, float volume, float pitch) {}
  *///?} else {
  @Override
  public void playSeededSound(@Nullable /*? if >=1.21.5 {*//*Entity*//*?} else {*/Player/*?}*/ pPlayer, double pX, double pY, double pZ, /*? if <1.19.3 {*//*SoundEvent*//*?} else {*/Holder<SoundEvent>/*?}*/ pSound, SoundSource pSource, float pVolume, float pPitch, long pSeed) {}

  @Override
  public void playSeededSound(@Nullable /*? if >=1.21.5 {*//*Entity*//*?} else {*/Player/*?}*/ pPlayer, Entity pEntity, /*? if <1.19.3 {*//*SoundEvent*//*?} else {*/Holder<SoundEvent>/*?}*/ pSound, SoundSource pCategory, float pVolume, float pPitch, long pSeed) {}
  //?}

  /*? if <26.4 {*/@Override/*?}*/
  public String gatherChunkSourceStats() {
    return chunkSource.gatherStats();
  }

  @Nullable
  @Override
  public Entity getEntity(int id) {
    return null;
  }

  //? if >=1.20.5 {
  @Nullable
  @Override
  public MapItemSavedData getMapData(@Nonnull MapId mapName) {
    return this.maps.get(mapName);
  }

  //? if <1.21.5 {
  @Override
  public void setMapData(MapId mapId, MapItemSavedData mapDataIn) {
    this.maps.put(mapId, mapDataIn);
  }

  @Override
  public MapId getFreeMapId() {
    return new MapId(this.maps.size());
  }
  //?}
  //?} else {
  /*@Nullable
  @Override
  public MapItemSavedData getMapData(@Nonnull String mapName) {
    return this.maps.get(mapName);
  }

  @Override
  public void setMapData(/^? if >=1.17 {^/String mapId, /^?}^/MapItemSavedData mapDataIn) {
    this.maps.put(/^? if <1.17 {^//^mapDataIn.getId()^//^?} else {^/mapId/^?}^/, mapDataIn);
  }

  @Override
  public int getFreeMapId() {
    return this.maps.size();
  }
  *///?}

  @Override
  public void destroyBlockProgress(int breakerId, @Nonnull BlockPos pos, int progress) {}

  @Nonnull
  @Override
  public Scoreboard getScoreboard() {
    return this.scoreboard;
  }

  @Nonnull
  @Override
  //? if >=1.21.2 {
  /*public net.minecraft.world.item.crafting.RecipeAccess recipeAccess() {
    return Objects.requireNonNull(Minecraft.getInstance().level).recipeAccess();
  }

  @Override
  public int getSeaLevel() {
    return 63;
  }

  /^? if <26.3 {^/
  @Nonnull
  @Override
  public net.minecraft.world.level.block.entity.FuelValues fuelValues() {
    return Objects.requireNonNull(Minecraft.getInstance().level).fuelValues();
  }
  /^?}^/

  @Override
  public void explode(@Nullable Entity source, @Nullable net.minecraft.world.damagesource.DamageSource damage, @Nullable net.minecraft.world.level.ExplosionDamageCalculator calculator, double x, double y, double z, float radius, boolean fire, ExplosionInteraction interaction, net.minecraft.core.particles.ParticleOptions smallParticles, net.minecraft.core.particles.ParticleOptions largeParticles, /^? if >=1.21.9 {^//^net.minecraft.util.random.WeightedList<net.minecraft.core.particles.ExplosionParticleInfo> blockParticles, ^//^?}^/Holder<SoundEvent> sound) {}
  *///?} else {
  public RecipeManager getRecipeManager() {
    return this.recipeManager;
  }
  //?}

  //? if >=1.20.5 <26.3 {
  @Nonnull
  @Override
  public PotionBrewing potionBrewing() {
    return PotionBrewing.EMPTY;
  }
  //?}

  //? if >=1.20.3 {
  @Nonnull
  @Override
  public TickRateManager tickRateManager() {
    return this.tickRateManager;
  }
  //?}

  //? if >=1.17 {
  @Override
  protected LevelEntityGetter<Entity> getEntities() {
    return FakeEntityGetter.INSTANCE;
  }
  //?}

  //? if <1.18 {
  /*@Override
  public net.minecraft.world.level.TickList<Block> getBlockTicks() {
    return net.minecraft.world.level.EmptyTickList.empty();
  }

  @Override
  public net.minecraft.world.level.TickList<Fluid> getLiquidTicks() {
    return net.minecraft.world.level.EmptyTickList.empty();
  }
  *///?} else {
  @Nonnull
  @Override
  public LevelTickAccess<Block> getBlockTicks() {
    return BlackholeTickAccess.emptyLevelList();
  }

  @Nonnull
  @Override
  public LevelTickAccess<Fluid> getFluidTicks() {
    return BlackholeTickAccess.emptyLevelList();
  }

  //?}

  //? if <1.18.2 {
  /*@Override
  public net.minecraft.tags.TagContainer getTagManager() {
    return net.minecraft.tags.SerializationTags.getInstance();
  }
  *///?}

  @Nonnull
  @Override
  public ChunkSource getChunkSource() {
    return this.chunkSource;
  }

  @Override
  public void levelEvent(@Nullable /*? if >=1.21.5 {*//*Entity*//*?} else {*/Player/*?}*/ player, int type, @Nonnull BlockPos pos, int data) {}

  //? if >=1.17 {
  @Override
  //? if >=1.20.5 {
  public void gameEvent(Holder<GameEvent> pEvent, Vec3 pPosition, Context pContext) {}
  //?} elif <1.19 {
  /*public void gameEvent(@Nullable Entity entity, GameEvent event, BlockPos pos) {}
  *///?} else {
  /*public void gameEvent(GameEvent pEvent, Vec3 pPosition, Context pContext) {}
  *///?}
  //?}

  //? if >=1.19.3 {
  @Override
  public FeatureFlagSet enabledFeatures() {
    return FeatureFlagSet.of();
  }
  //?}

  /*? if <26.1 {*/@Override/*?}*/
  public float getShade(@Nonnull Direction p_230487_1_, boolean p_230487_2_) {
    return 1;
  }

  @Nonnull
  @Override
  public List<? extends Player> players() {
    return List.of();
  }

  //? if <1.18.2 {
  /*@Override
  public Biome getUncachedNoiseBiome(int x, int y, int z) {
    return registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
  }
  *///?} else {
  @Nonnull
  @Override
  public Holder<Biome> /*? if >=26.4 {*//*getUncachedBiome*//*?} else {*/getUncachedNoiseBiome/*?}*/(int x, int y, int z) {
    return registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
  }
  //?}

  //? if >=1.21.9 {
  /*@Override
  public void setRespawnData(net.minecraft.world.level.storage.LevelData.RespawnData respawnData) {
    this.levelData.setSpawn(respawnData);
  }

  @Override
  public net.minecraft.world.level.storage.LevelData.RespawnData getRespawnData() {
    return this.levelData.getRespawnData();
  }
  *///?}

  //? if <1.19.4 {
  /*@Nonnull
  @Override
  public net.minecraft.core.RegistryAccess registryAccess() {
    return Objects.requireNonNull(Minecraft.getInstance().level).registryAccess();
  }
  *///?}
}
