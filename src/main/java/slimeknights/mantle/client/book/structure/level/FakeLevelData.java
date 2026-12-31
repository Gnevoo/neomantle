// Credit to Immersive Engineering and blusunrize for this class
// See: https://github.com/BluSunrize/ImmersiveEngineering/blob/1.18/src/main/java/blusunrize/immersiveengineering/common/util/fakeworld/FakeSpawnInfo.java
package slimeknights.mantle.client.book.structure.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.WritableLevelData;

public class FakeLevelData implements WritableLevelData {

  private static final GameRules RULES = new GameRules(/*? if >=1.21.2 {*//*net.minecraft.world.flag.FeatureFlagSet.of()*//*?} else {*//*?}*/);

  //? if >=1.21.9 {
  /*private net.minecraft.world.level.storage.LevelData.RespawnData spawnData = net.minecraft.world.level.storage.LevelData.RespawnData.DEFAULT;
  *///?} else {
  private BlockPos spawnPos = BlockPos.ZERO;
  private float spawnAngle;
  //?}

  //? if >=1.21.9 {
  /*@Override
  public void setSpawn(net.minecraft.world.level.storage.LevelData.RespawnData respawnData) {
    this.spawnData = respawnData;
  }

  @Override
  public net.minecraft.world.level.storage.LevelData.RespawnData getRespawnData() {
    return this.spawnData;
  }
  *///?} elif >=1.20.5 {
  @Override
  public void setSpawn(BlockPos spawn, float angle) {
    this.spawnPos = spawn;
    this.spawnAngle = angle;
  }

  @Override
  public BlockPos getSpawnPos() {
    return this.spawnPos;
  }
  //?} else {
  /*@Override
  public void setXSpawn(int x) {
    this.spawnPos = new BlockPos(x, this.spawnPos.getY(), this.spawnPos.getZ());
  }

  @Override
  public void setYSpawn(int y) {
    this.spawnPos = new BlockPos(this.spawnPos.getX(), y, this.spawnPos.getZ());
  }

  @Override
  public void setZSpawn(int z) {
    this.spawnPos = new BlockPos(this.spawnPos.getX(), this.spawnPos.getY(), z);
  }

  @Override
  public void setSpawnAngle(float angle) {
    this.spawnAngle = angle;
  }

  @Override
  public int getXSpawn() {
    return this.spawnPos.getX();
  }

  @Override
  public int getYSpawn() {
    return this.spawnPos.getY();
  }

  @Override
  public int getZSpawn() {
    return this.spawnPos.getZ();
  }
  *///?}

  //? if <1.21.9 {
  @Override
  public float getSpawnAngle() {
    return this.spawnAngle;
  }
  //?}

  @Override
  public long getGameTime() {
    return 0;
  }

  /*? if <26.1 {*/@Override/*?}*/
  public long getDayTime() {
    return 0;
  }

  /*? if <26.1 {*/@Override/*?}*/
  public boolean isThundering() {
    return false;
  }

  /*? if <26.1 {*/@Override/*?}*/
  public boolean isRaining() {
    return false;
  }

  /*? if <26.1 {*/@Override/*?}*/
  public void setRaining(boolean isRaining) {

  }

  @Override
  public boolean isHardcore() {
    return false;
  }

  //? if <1.21.2
  @Override
  public GameRules getGameRules() {
    return RULES;
  }

  @Override
  public Difficulty getDifficulty() {
    return Difficulty.PEACEFUL;
  }

  @Override
  public boolean isDifficultyLocked() {
    return false;
  }
}
