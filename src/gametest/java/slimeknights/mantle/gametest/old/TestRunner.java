package slimeknights.mantle.gametest.old;

//? if <1.17 {
/*import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// Runs the game tests in a world of the client, because the game has no test server before 1.17
public class TestRunner implements ModInitializer {
  private static final Logger LOGGER = LogManager.getLogger();
  private static final String ENABLE_PROPERTY = "fabric-api.gametest";
  private static final String REPORT_PROPERTY = "fabric-api.gametest.report-file";
  private static final String ENTRYPOINT_KEY = "fabric-gametest";
  private static final int SPACING_X = 32;
  private static final int ORIGIN_Y = 100;
  private static final int AREA_SIZE = 8;

  private final List<TestCase> tests = new ArrayList<>();
  private final List<TestResult> results = new ArrayList<>();
  private int nextIndex;
  private int failedCount;
  private ActiveTest active;
  private boolean finished;
  private boolean worldCreated;
  private int exitCode;

  @Override
  public void onInitialize() {
    if (System.getProperty(ENABLE_PROPERTY) == null) {
      return;
    }
    ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    ServerLifecycleEvents.SERVER_STARTED.register(this::onServerStarted);
    ServerTickEvents.END_SERVER_TICK.register(this::onEndServerTick);
    ServerLifecycleEvents.SERVER_STOPPED.register(this::onServerStopped);
  }

  private void onEndClientTick(Minecraft client) {
    if (this.worldCreated || !(client.screen instanceof TitleScreen) || client.getOverlay() != null) {
      return;
    }
    this.worldCreated = true;
    // the server stops while the game is paused
    client.options.pauseOnLostFocus = false;
    RegistryAccess.RegistryHolder registries = RegistryAccess.builtin();
    Registry<DimensionType> dimensions = registries.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
    Registry<Biome> biomes = registries.registryOrThrow(Registry.BIOME_REGISTRY);
    Registry<NoiseGeneratorSettings> noise = registries.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY);
    LevelSettings settings = new LevelSettings("Game tests", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), DataPackConfig.DEFAULT);
    client.createLevel("game_tests_" + System.currentTimeMillis(), settings, registries, new WorldGenSettings(0, false, false,
      WorldGenSettings.withOverworld(dimensions, DimensionType.defaultDimensions(dimensions, biomes, noise, 0), new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(biomes)))));
  }

  private void onServerStarted(MinecraftServer server) {
    this.tests.clear();
    this.results.clear();
    this.nextIndex = 0;
    this.failedCount = 0;
    this.active = null;
    this.finished = false;

    List<Object> entrypoints = FabricLoader.getInstance().getEntrypoints(ENTRYPOINT_KEY, Object.class);
    for (Object entrypoint : entrypoints) {
      Class<?> cls = entrypoint.getClass();
      for (Method method : cls.getMethods()) {
        GameTest annotation = method.getAnnotation(GameTest.class);
        if (annotation == null) {
          continue;
        }
        Class<?>[] params = method.getParameterTypes();
        if (params.length != 1 || !GameTestHelper.class.isAssignableFrom(params[0])) {
          continue;
        }
        this.tests.add(new TestCase(entrypoint, method, cls.getName(), cls.getSimpleName() + "." + method.getName(), annotation.timeoutTicks()));
      }
    }
  }

  private void onEndServerTick(MinecraftServer server) {
    if (this.finished) {
      return;
    }
    if (this.active == null) {
      if (this.nextIndex >= this.tests.size()) {
        this.finishRun(server);
        return;
      }
      this.startNextTest(server);
      return;
    }

    this.active.ticks++;
    if (this.active.helper.hasSucceedCondition()) {
      this.active.helper.tickCondition();
    }
    if (this.active.helper.isSucceeded()) {
      this.completeActive(null);
    } else if (this.active.ticks >= this.active.test.timeoutTicks) {
      Throwable last = this.active.helper.getLastFailure();
      Throwable failure = last != null
        ? new AssertionError("Test timed out after " + this.active.test.timeoutTicks + " ticks: " + last.getMessage(), last)
        : new AssertionError("Test timed out after " + this.active.test.timeoutTicks + " ticks");
      this.completeActive(failure);
    }
  }

  private void startNextTest(MinecraftServer server) {
    int index = this.nextIndex++;
    TestCase test = this.tests.get(index);
    ServerLevel level = server.overworld();
    BlockPos origin = new BlockPos(index * SPACING_X, ORIGIN_Y, 0);
    ChunkPos chunkPos = new ChunkPos(origin);
    level.setChunkForced(chunkPos.x, chunkPos.z, true);
    this.prepareArea(level, origin);

    GameTestHelper helper = new GameTestHelper(level, origin);
    this.active = new ActiveTest(test, helper, System.nanoTime());

    try {
      test.method.invoke(test.instance, helper);
      if (helper.isSucceeded()) {
        this.completeActive(null);
      }
    } catch (InvocationTargetException e) {
      this.completeActive(e.getCause() != null ? e.getCause() : e);
    } catch (Throwable t) {
      this.completeActive(t);
    }
  }

  private void prepareArea(ServerLevel level, BlockPos origin) {
    for (int x = 0; x < AREA_SIZE; x++) {
      for (int z = 0; z < AREA_SIZE; z++) {
        level.setBlock(origin.offset(x, 0, z), Blocks.STONE.defaultBlockState(), 3);
        for (int y = 1; y <= AREA_SIZE; y++) {
          level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
      }
    }
  }

  private void completeActive(Throwable error) {
    ActiveTest current = this.active;
    this.active = null;
    double seconds = (System.nanoTime() - current.startNanos) / 1_000_000_000.0;
    if (error == null) {
      LOGGER.info("Test {} passed", current.test.name);
      this.results.add(new TestResult(current.test, seconds, null));
    } else {
      this.failedCount++;
      LOGGER.error("Test {} failed", current.test.name, error);
      this.results.add(new TestResult(current.test, seconds, error));
    }
  }

  private void finishRun(MinecraftServer server) {
    this.finished = true;
    int total = this.tests.size();
    if (total == 0) {
      LOGGER.error("There are no tests");
      this.exitCode = 1;
    } else if (this.failedCount == 0) {
      LOGGER.info("All {} required tests passed :)", total);
      this.exitCode = 0;
    } else {
      LOGGER.error("{} of {} required tests failed", this.failedCount, total);
      this.exitCode = 1;
    }

    String reportPath = System.getProperty(REPORT_PROPERTY);
    if (reportPath != null && !reportPath.isEmpty()) {
      this.writeJUnitReport(Paths.get(reportPath), total);
    }
    server.halt(false);
  }

  private void onServerStopped(MinecraftServer server) {
    if (this.finished) {
      Runtime.getRuntime().halt(this.exitCode);
    }
  }

  private void writeJUnitReport(Path path, int total) {
    double totalSeconds = 0.0;
    for (TestResult result : this.results) {
      totalSeconds += result.seconds;
    }
    StringBuilder xml = new StringBuilder();
    xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
    xml.append("<testsuite name=\"gametest\" tests=\"").append(total)
      .append("\" failures=\"").append(this.failedCount)
      .append("\" errors=\"0\" time=\"").append(formatSeconds(totalSeconds)).append("\">\n");
    for (TestResult result : this.results) {
      xml.append("  <testcase classname=\"").append(escapeXml(result.test.className))
        .append("\" name=\"").append(escapeXml(result.test.method.getName()))
        .append("\" time=\"").append(formatSeconds(result.seconds)).append("\"");
      if (result.error == null) {
        xml.append("/>\n");
      } else {
        xml.append(">\n");
        String message = result.error.getMessage() != null ? result.error.getMessage() : result.error.toString();
        xml.append("    <failure message=\"").append(escapeXml(message)).append("\">")
          .append(escapeXml(stackTrace(result.error))).append("</failure>\n");
        xml.append("  </testcase>\n");
      }
    }
    xml.append("</testsuite>\n");

    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      Files.writeString(path, xml.toString(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      LOGGER.error("Failed to write JUnit report to {}", path, e);
    }
  }

  private static String formatSeconds(double seconds) {
    return String.format(Locale.ROOT, "%.3f", seconds);
  }

  private static String stackTrace(Throwable t) {
    StringWriter sw = new StringWriter();
    PrintWriter pw = new PrintWriter(sw);
    t.printStackTrace(pw);
    pw.flush();
    return sw.toString();
  }

  private static String escapeXml(String value) {
    StringBuilder out = new StringBuilder(value.length());
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      switch (c) {
        case '&':
          out.append("&amp;");
          break;
        case '<':
          out.append("&lt;");
          break;
        case '>':
          out.append("&gt;");
          break;
        case '"':
          out.append("&quot;");
          break;
        case '\'':
          out.append("&apos;");
          break;
        default:
          out.append(c);
          break;
      }
    }
    return out.toString();
  }

  private static final class TestCase {
    final Object instance;
    final Method method;
    final String className;
    final String name;
    final int timeoutTicks;

    TestCase(Object instance, Method method, String className, String name, int timeoutTicks) {
      this.instance = instance;
      this.method = method;
      this.className = className;
      this.name = name;
      this.timeoutTicks = timeoutTicks;
    }
  }

  private static final class ActiveTest {
    final TestCase test;
    final GameTestHelper helper;
    final long startNanos;
    int ticks;

    ActiveTest(TestCase test, GameTestHelper helper, long startNanos) {
      this.test = test;
      this.helper = helper;
      this.startNanos = startNanos;
    }
  }

  private static final class TestResult {
    final TestCase test;
    final double seconds;
    final Throwable error;

    TestResult(TestCase test, double seconds, Throwable error) {
      this.test = test;
      this.seconds = seconds;
      this.error = error;
    }
  }
}
*///?}
