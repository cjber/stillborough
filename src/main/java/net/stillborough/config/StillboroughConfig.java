package net.stillborough.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The server-side settings in {@code config/stillborough.json}. */
public record StillboroughConfig(SpawnSpacing cities, SpawnSpacing farms) {
    public static final StillboroughConfig DEFAULTS =
            new StillboroughConfig(new SpawnSpacing(40, 14), new SpawnSpacing(28, 9));

    private static final Logger LOGGER = LoggerFactory.getLogger("stillborough");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static StillboroughConfig current = DEFAULTS;

    public static StillboroughConfig get() {
        return current;
    }

    /** Reads the file, writing the defaults first when it does not exist yet. */
    public static void load(Path file) {
        if (Files.notExists(file)) {
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULTS.toJson());
            } catch (IOException e) {
                LOGGER.warn("Could not write default config {}", file, e);
            }
            current = DEFAULTS;
            return;
        }
        try {
            current = parse(Files.readString(file));
        } catch (IOException | IllegalArgumentException | JsonParseException e) {
            LOGGER.error("Ignoring {} and using the default spawn spacing: {}", file, e.getMessage());
            current = DEFAULTS;
        }
    }

    /** Parses a config file; a missing section keeps its default, a bad value throws. */
    public static StillboroughConfig parse(String json) {
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonObject()) {
            throw new IllegalArgumentException("the config must be a JSON object");
        }
        JsonObject object = root.getAsJsonObject();
        return new StillboroughConfig(section(object, "cities", DEFAULTS.cities),
                section(object, "farms", DEFAULTS.farms));
    }

    private static SpawnSpacing section(JsonObject root, String name, SpawnSpacing fallback) {
        if (!root.has(name)) {
            return fallback;
        }
        if (!root.get(name).isJsonObject()) {
            throw new IllegalArgumentException(name + " must be an object with spacing and separation");
        }
        JsonObject section = root.getAsJsonObject(name);
        try {
            return new SpawnSpacing(
                    section.has("spacing") ? section.get("spacing").getAsInt() : fallback.spacing(),
                    section.has("separation") ? section.get("separation").getAsInt() : fallback.separation());
        } catch (NumberFormatException | UnsupportedOperationException | IllegalStateException e) {
            throw new IllegalArgumentException(name + " spacing and separation must be whole numbers", e);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(name + ": " + e.getMessage(), e);
        }
    }

    public String toJson() {
        JsonObject root = new JsonObject();
        root.add("cities", sectionJson(cities));
        root.add("farms", sectionJson(farms));
        return GSON.toJson(root) + "\n";
    }

    private static JsonObject sectionJson(SpawnSpacing spacing) {
        JsonObject section = new JsonObject();
        section.addProperty("spacing", spacing.spacing());
        section.addProperty("separation", spacing.separation());
        return section;
    }
}
