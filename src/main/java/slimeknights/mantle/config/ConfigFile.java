package slimeknights.mantle.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import lombok.Getter;
import net.fabricmc.loader.api.FabricLoader;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Options of a mod in a commented JSON file inside the config folder.
 * The file is written with the defaults if missing, and again when an option is missing or not valid.
 */
public final class ConfigFile {
  /** Which side decides the values */
  public enum Side {
    /** Each game uses its own file */
    LOCAL,
    /** Players use the values of the server while connected to it, see {@link ConfigSync} */
    SERVER
  }

  /** Full name of the config, unique between mods */
  @Getter
  private final String name;
  @Getter
  private final Side side;
  /** All options by their path */
  private final Map<String,Value<?>> values;
  /** Comments of the sections by their path */
  private final Map<String,List<String>> sectionComments;

  private ConfigFile(String name, Side side, Map<String,Value<?>> values, Map<String,List<String>> sectionComments) {
    this.name = name;
    this.side = side;
    this.values = values;
    this.sectionComments = sectionComments;
  }

  /**
   * Starts a config
   * @param name  Name of the file without extension, start it with the mod ID
   * @param side  Side that decides the values
   */
  public static Builder builder(String name, Side side) {
    return new Builder(name, side);
  }


  /* File */

  private Path getPath() {
    return FabricLoader.getInstance().getConfigDir().resolve(name + ".json5");
  }

  /** Reads the values from the config folder */
  public void load() {
    Path path = getPath();
    boolean save = true;
    if (Files.exists(path)) {
      try (Reader reader = Files.newBufferedReader(path)) {
        JsonReader json = new JsonReader(reader);
        json.setLenient(true);  // needed for the comments
        save = !read(JsonParser.parseReader(json).getAsJsonObject());
      } catch (IOException | JsonParseException | IllegalStateException e) {
        // keep the broken file, the user may only have missed a comma
        Mantle.logger.error("Failed to read config {}, using the default values", path, e);
        return;
      }
    }
    if (save) {
      try {
        Files.createDirectories(path.getParent());
        Files.writeString(path, write());
      } catch (IOException e) {
        Mantle.logger.error("Failed to write config {}", path, e);
      }
    }
  }

  /** Reads all values, returns true if all of them were present and valid */
  private boolean read(JsonObject root) {
    boolean complete = true;
    for (Value<?> value : values.values()) {
      JsonElement element = root;
      for (String part : value.path.split("\\.")) {
        element = element instanceof JsonObject object ? object.get(part) : null;
      }
      complete &= value.readLocal(element);
    }
    return complete;
  }

  /** Writes the options with their comments */
  private String write() {
    StringBuilder builder = new StringBuilder("{");
    Deque<String> open = new ArrayDeque<>();
    boolean first = true;
    for (Value<?> value : values.values()) {
      List<String> sections = value.sections;
      // close the sections this value is not in
      while (!isPrefix(open, sections)) {
        open.removeLast();
        builder.append('\n').append(indent(open.size() + 1)).append('}');
        first = false;
      }
      // open the new ones
      while (open.size() < sections.size()) {
        String section = sections.get(open.size());
        builder.append(first ? "\n" : ",\n");
        String path = String.join(".", sections.subList(0, open.size() + 1));
        writeComment(builder, sectionComments.getOrDefault(path, List.of()), open.size() + 1);
        builder.append(indent(open.size() + 1)).append(new JsonPrimitive(section)).append(": {");
        open.addLast(section);
        first = true;
      }
      builder.append(first ? "\n" : ",\n");
      writeComment(builder, value.comment, open.size() + 1);
      builder.append(indent(open.size() + 1)).append(new JsonPrimitive(value.key)).append(": ").append(value.toJson());
      first = false;
    }
    while (!open.isEmpty()) {
      builder.append('\n').append(indent(open.size())).append('}');
      open.removeLast();
    }
    return builder.append("\n}\n").toString();
  }

  private static boolean isPrefix(Deque<String> open, List<String> sections) {
    return open.size() <= sections.size() && List.copyOf(open).equals(sections.subList(0, open.size()));
  }

  private static void writeComment(StringBuilder builder, List<String> lines, int depth) {
    for (String line : lines) {
      builder.append(indent(depth)).append("// ").append(line).append('\n');
    }
  }

  private static String indent(int depth) {
    return "  ".repeat(depth);
  }


  /* Sync */

  /** Gets the values of this side to send them to the other */
  JsonObject toNetwork() {
    JsonObject json = new JsonObject();
    values.forEach((path, value) -> json.add(path, value.toJson()));
    return json;
  }

  /** Uses the values of the server until {@link #clearRemote()} */
  void setRemote(JsonObject json) {
    values.forEach((path, value) -> value.readRemote(json.get(path)));
  }

  /** Goes back to the values of the file */
  void clearRemote() {
    values.values().forEach(value -> value.remote = null);
  }


  /** Single option */
  public static final class Value<T> implements Supplier<T> {
    private final List<String> sections;
    private final String key;
    private final String path;
    private final List<String> comment;
    @Getter
    private final T defaultValue;
    private final Function<JsonElement,T> parser;
    private final Function<T,JsonElement> serializer;
    /** Value from the file */
    private volatile T local;
    /** Value from the server, null if not connected or not synced */
    @Nullable
    private volatile T remote = null;

    private Value(List<String> sections, String key, List<String> comment, T defaultValue, Function<JsonElement,T> parser, Function<T,JsonElement> serializer) {
      this.sections = sections;
      this.key = key;
      this.path = sections.isEmpty() ? key : String.join(".", sections) + '.' + key;
      this.comment = comment;
      this.defaultValue = defaultValue;
      this.parser = parser;
      this.serializer = serializer;
      this.local = defaultValue;
    }

    @Override
    public T get() {
      T remote = this.remote;
      return remote != null ? remote : local;
    }

    private JsonElement toJson() {
      return serializer.apply(local);
    }

    /** Reads the value from the file, returns false if missing or not valid */
    private boolean readLocal(@Nullable JsonElement element) {
      T parsed = parse(element);
      local = parsed != null ? parsed : defaultValue;
      return parsed != null;
    }

    private void readRemote(@Nullable JsonElement element) {
      remote = parse(element);
    }

    @Nullable
    private T parse(@Nullable JsonElement element) {
      if (element == null) {
        return null;
      }
      try {
        return parser.apply(element);
      } catch (RuntimeException e) {  // GSON throws several unrelated types when the JSON type does not match
        Mantle.logger.warn("Ignoring invalid value {} for config option {}: {}", element, path, e.getMessage());
        return null;
      }
    }
  }

  /** Defines the options in the order they are written */
  public static final class Builder {
    private final String name;
    private final Side side;
    private final Map<String,Value<?>> values = new LinkedHashMap<>();
    private final Map<String,List<String>> sectionComments = new LinkedHashMap<>();
    private final List<String> sections = new ArrayList<>();
    private List<String> comment = List.of();

    private Builder(String name, Side side) {
      this.name = name;
      this.side = side;
    }

    /** Sets the comment for the next option or section */
    public Builder comment(String... lines) {
      this.comment = List.of(lines);
      return this;
    }

    /** Starts a section */
    public Builder push(String section) {
      sections.add(checkKey(section));
      sectionComments.put(String.join(".", sections), takeComment(List.of()));
      return this;
    }

    /** Ends the current section */
    public Builder pop() {
      sections.remove(sections.size() - 1);
      return this;
    }

    private static String checkKey(String key) {
      if (key.isEmpty() || key.indexOf('.') != -1) {
        throw new IllegalArgumentException("Invalid config key '" + key + '\'');
      }
      return key;
    }

    private List<String> takeComment(List<String> extra) {
      List<String> lines = new ArrayList<>(comment);
      lines.addAll(extra);
      comment = List.of();
      return List.copyOf(lines);
    }

    private <T> Value<T> add(String key, T defaultValue, List<String> extraComment, Function<JsonElement,T> parser, Function<T,JsonElement> serializer) {
      Value<T> value = new Value<>(List.copyOf(sections), checkKey(key), takeComment(extraComment), defaultValue, parser, serializer);
      if (values.putIfAbsent(value.path, value) != null) {
        throw new IllegalArgumentException("Duplicate config option " + value.path);
      }
      return value;
    }

    /** Adds a boolean option */
    public Value<Boolean> define(String key, boolean defaultValue) {
      return add(key, defaultValue, List.of(), element -> {
        // GSON reads any string as false
        if (!element.getAsJsonPrimitive().isBoolean()) {
          throw new IllegalArgumentException("must be true or false");
        }
        return element.getAsBoolean();
      }, JsonPrimitive::new);
    }

    /** Adds an integer option, both limits are valid values */
    public Value<Integer> defineInRange(String key, int defaultValue, int min, int max) {
      return add(key, defaultValue, List.of("Range: " + min + " to " + max), element -> checkRange(element.getAsBigDecimal().intValueExact(), min, max), JsonPrimitive::new);
    }

    /** Adds a decimal option, both limits are valid values */
    public Value<Double> defineInRange(String key, double defaultValue, double min, double max) {
      return add(key, defaultValue, List.of("Range: " + min + " to " + max), element -> checkRange(element.getAsDouble(), min, max), JsonPrimitive::new);
    }

    private static <N extends Comparable<N>> N checkRange(N value, N min, N max) {
      if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
        throw new IllegalArgumentException("must be from " + min + " to " + max);
      }
      return value;
    }

    /** Adds an option to choose between the values of an enum */
    public <E extends Enum<E>> Value<E> defineEnum(String key, E defaultValue) {
      Class<E> type = defaultValue.getDeclaringClass();
      String allowed = Arrays.stream(type.getEnumConstants()).map(Enum::name).collect(Collectors.joining(", "));
      return add(key, defaultValue, List.of("Allowed values: " + allowed), element -> Enum.valueOf(type, element.getAsString()), value -> new JsonPrimitive(value.name()));
    }

    /** Adds a text option */
    public Value<String> define(String key, String defaultValue) {
      return add(key, defaultValue, List.of(), element -> {
        if (!element.getAsJsonPrimitive().isString()) {
          throw new IllegalArgumentException("must be text");
        }
        return element.getAsString();
      }, JsonPrimitive::new);
    }

    /** Adds a list of strings */
    public Value<List<String>> defineList(String key, List<String> defaultValue) {
      return add(key, List.copyOf(defaultValue), List.of(),
        element -> java.util.stream.StreamSupport.stream(element.getAsJsonArray().spliterator(), false).map(JsonElement::getAsString).toList(),
        list -> {
          JsonArray array = new JsonArray();
          list.forEach(array::add);
          return array;
        });
    }

    /** Creates the config, reads its file and syncs it if needed */
    public ConfigFile load() {
      if (!sections.isEmpty()) {
        throw new IllegalStateException("Section " + sections + " was not closed");
      }
      ConfigFile config = new ConfigFile(name, side, values, sectionComments);
      config.load();
      if (side == Side.SERVER) {
        ConfigSync.add(config);
      }
      return config;
    }
  }
}
