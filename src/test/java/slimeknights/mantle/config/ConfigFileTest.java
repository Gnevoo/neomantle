package slimeknights.mantle.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import net.fabricmc.loader.api.FabricLoader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests reading and writing commented config files with {@link ConfigFile}. */
public class ConfigFileTest {
  private enum Level {
    LOW, HIGH
  }

  private final List<Path> createdFiles = new ArrayList<>();

  private static String uniqueName() {
    return "mantle_config_test_" + UUID.randomUUID();
  }

  private Path pathFor(String name) {
    Path path = FabricLoader.getInstance().getConfigDir().resolve(name + ".json5");
    createdFiles.add(path);
    return path;
  }

  private Path writeFile(String name, String content) throws IOException {
    Path path = pathFor(name);
    Files.createDirectories(path.getParent());
    Files.writeString(path, content);
    return path;
  }

  @AfterEach
  void deleteCreatedFiles() throws IOException {
    for (Path path : createdFiles) {
      Files.deleteIfExists(path);
    }
    createdFiles.clear();
  }

  @Test
  void loadCreatesFileWithCommentsAndDefaults() throws IOException {
    String name = uniqueName();
    Path path = pathFor(name);
    ConfigFile.Builder builder = ConfigFile.builder(name, ConfigFile.Side.LOCAL);
    builder.comment("General options");
    ConfigFile.Value<Boolean> enabled = builder.define("enabled", true);
    builder.comment("Maximum count");
    ConfigFile.Value<Integer> count = builder.defineInRange("count", 5, 0, 10);
    builder.comment("Advanced section");
    builder.push("advanced");
    builder.comment("Log level");
    ConfigFile.Value<Level> level = builder.defineEnum("level", Level.HIGH);
    builder.pop();
    builder.load();

    assertTrue(Files.exists(path));
    String content = Files.readString(path);
    assertTrue(content.contains("// General options"));
    assertTrue(content.contains("// Maximum count"));
    assertTrue(content.contains("// Range: 0 to 10"));
    assertTrue(content.contains("// Advanced section"));
    assertTrue(content.contains("// Log level"));
    assertTrue(content.contains("// Allowed values: LOW, HIGH"));
    assertTrue(content.contains("\"enabled\": true"));
    assertTrue(content.contains("\"count\": 5"));
    assertTrue(content.contains("\"advanced\": {"));
    assertTrue(content.contains("\"level\": \"HIGH\""));

    assertTrue(enabled.get());
    assertEquals(5, count.get());
    assertEquals(Level.HIGH, level.get());
  }

  @Test
  void editedValueInFileIsRead() throws IOException {
    String name = uniqueName();
    String original = "{\n"
      + "  // edited by user\n"
      + "  \"enabled\": false,\n"
      + "  \"count\": 9,\n"
      + "  \"advanced\": {\n"
      + "    \"level\": \"LOW\"\n"
      + "  }\n"
      + "}\n";
    Path path = writeFile(name, original);

    ConfigFile.Builder builder = ConfigFile.builder(name, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Boolean> enabled = builder.define("enabled", true);
    ConfigFile.Value<Integer> count = builder.defineInRange("count", 5, 0, 10);
    builder.push("advanced");
    ConfigFile.Value<Level> level = builder.defineEnum("level", Level.HIGH);
    builder.pop();
    builder.load();

    assertFalse(enabled.get());
    assertEquals(9, count.get());
    assertEquals(Level.LOW, level.get());
    assertEquals(original, Files.readString(path));
  }

  @Test
  void outOfRangeNumberFallsBackToDefault() throws IOException {
    String name = uniqueName();
    Path path = writeFile(name, "{\"enabled\": true, \"count\": 11}");

    ConfigFile.Builder builder = ConfigFile.builder(name, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Boolean> enabled = builder.define("enabled", true);
    ConfigFile.Value<Integer> count = builder.defineInRange("count", 5, 0, 10);
    builder.load();

    assertTrue(enabled.get());
    assertEquals(5, count.get());
    String rewritten = Files.readString(path);
    assertTrue(rewritten.contains("\"count\": 5"));
    assertFalse(rewritten.contains("11"));
  }

  @Test
  void wrongTypeFallsBackToDefault() throws IOException {
    String name = uniqueName();
    Path path = writeFile(name, "{\"enabled\": \"yes\", \"count\": \"many\"}");

    ConfigFile.Builder builder = ConfigFile.builder(name, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Boolean> enabled = builder.define("enabled", true);
    ConfigFile.Value<Integer> count = builder.defineInRange("count", 5, 0, 10);
    builder.load();

    assertTrue(enabled.get());
    assertEquals(5, count.get());
    String rewritten = Files.readString(path);
    assertTrue(rewritten.contains("\"enabled\": true"));
    assertTrue(rewritten.contains("\"count\": 5"));
  }

  @Test
  void sectionsNestWhenWrittenAndRead() throws IOException {
    String writtenName = uniqueName();
    Path writtenPath = pathFor(writtenName);
    ConfigFile.Builder builder = ConfigFile.builder(writtenName, ConfigFile.Side.LOCAL);
    builder.defineInRange("top", 1, 0, 10);
    builder.comment("Outer section");
    builder.push("outer");
    builder.define("outerFlag", true);
    builder.comment("Inner section");
    builder.push("inner");
    builder.defineList("names", List.of("a", "b"));
    builder.pop();
    builder.pop();
    builder.load();

    String content = Files.readString(writtenPath);
    assertTrue(content.contains("// Outer section"));
    assertTrue(content.contains("// Inner section"));
    try (JsonReader reader = new JsonReader(new StringReader(content))) {
      reader.setLenient(true);
      JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
      assertEquals(1, root.get("top").getAsInt());
      JsonObject outer = root.getAsJsonObject("outer");
      assertTrue(outer.get("outerFlag").getAsBoolean());
      JsonObject inner = outer.getAsJsonObject("inner");
      List<String> names = java.util.stream.StreamSupport.stream(inner.getAsJsonArray("names").spliterator(), false).map(JsonElement::getAsString).toList();
      assertEquals(List.of("a", "b"), names);
    }

    String editedName = uniqueName();
    writeFile(editedName, "{\n"
      + "  \"top\": 7,\n"
      + "  \"outer\": {\n"
      + "    \"outerFlag\": false,\n"
      + "    \"inner\": {\n"
      + "      \"names\": [\"x\", \"y\"]\n"
      + "    }\n"
      + "  }\n"
      + "}\n");
    ConfigFile.Builder editedBuilder = ConfigFile.builder(editedName, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Integer> editedTop = editedBuilder.defineInRange("top", 1, 0, 10);
    editedBuilder.push("outer");
    ConfigFile.Value<Boolean> editedOuterFlag = editedBuilder.define("outerFlag", true);
    editedBuilder.push("inner");
    ConfigFile.Value<List<String>> editedNames = editedBuilder.defineList("names", List.of("a", "b"));
    editedBuilder.pop();
    editedBuilder.pop();
    editedBuilder.load();

    assertEquals(7, editedTop.get());
    assertFalse(editedOuterFlag.get());
    assertEquals(List.of("x", "y"), editedNames.get());
  }

  @Test
  void unknownKeysAreIgnoredWithoutCrashing() throws IOException {
    String name = uniqueName();
    String original = "{\n"
      + "  \"enabled\": false,\n"
      + "  \"unknownRoot\": 42,\n"
      + "  \"advanced\": {\n"
      + "    \"level\": \"LOW\",\n"
      + "    \"unknownNested\": [\"a\", \"b\"]\n"
      + "  }\n"
      + "}\n";
    Path path = writeFile(name, original);

    ConfigFile.Builder builder = ConfigFile.builder(name, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Boolean> enabled = builder.define("enabled", true);
    builder.push("advanced");
    ConfigFile.Value<Level> level = builder.defineEnum("level", Level.HIGH);
    builder.pop();
    builder.load();

    assertFalse(enabled.get());
    assertEquals(Level.LOW, level.get());
    assertEquals(original, Files.readString(path));
  }

  @Test
  void brokenFileIsKeptAndDefaultsAreUsed() throws IOException {
    String malformedName = uniqueName();
    String malformed = "{ \"enabled\": true, \"count\": }\n";
    Path malformedPath = writeFile(malformedName, malformed);
    ConfigFile.Builder malformedBuilder = ConfigFile.builder(malformedName, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Boolean> enabled = malformedBuilder.define("enabled", true);
    ConfigFile.Value<Integer> count = malformedBuilder.defineInRange("count", 5, 0, 10);
    malformedBuilder.load();

    assertTrue(enabled.get());
    assertEquals(5, count.get());
    assertEquals(malformed, Files.readString(malformedPath));

    String arrayName = uniqueName();
    String arrayContent = "[1, 2, 3]\n";
    Path arrayPath = writeFile(arrayName, arrayContent);
    ConfigFile.Builder arrayBuilder = ConfigFile.builder(arrayName, ConfigFile.Side.LOCAL);
    ConfigFile.Value<Boolean> arrayEnabled = arrayBuilder.define("enabled", true);
    arrayBuilder.load();

    assertTrue(arrayEnabled.get());
    assertEquals(arrayContent, Files.readString(arrayPath));
  }
}
