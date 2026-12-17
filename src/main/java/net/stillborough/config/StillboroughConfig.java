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
public record StillboroughConfig(StructureSpread cities, StructureSpread farms, int hatchetMaxLogs) {
    public static final int MAX_HATCHET_LOGS = 512;
    public static final StillboroughConfig DEFAULTS =
            new StillboroughConfig(new StructureSpread(true, 40, 14), new StructureSpread(true, 28, 9), 64);

    private static final Logger LOGGER = LoggerFactory.getLogger("stillborough");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static StillboroughConfig current = DEFAULTS;

    public StillboroughConfig {
        if (hatchetMaxLogs < 1 || hatchetMaxLogs > MAX_HATCHET_LOGS) {
            throw new IllegalArgumentException(
                    "hatchetMaxLogs must be between 1 and " + MAX_HATCHET_LOGS + ", got " + hatchetMaxLogs);
        }
    }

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
            LOGGER.error("Ignoring {} and using the defaults: {}", file, e.getMessage());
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
                section(object, "farms", DEFAULTS.farms), logLimit(object));
    }

    private static int logLimit(JsonObject root) {
        if (!root.has("hatchetMaxLogs")) {
            return DEFAULTS.hatchetMaxLogs;
        }
        try {
            return whole(root.get("hatchetMaxLogs"));
        } catch (ArithmeticException | NumberFormatException | UnsupportedOperationException
                | IllegalStateException e) {
            throw new IllegalArgumentException("hatchetMaxLogs must be a whole number", e);
        }
    }

    private static StructureSpread section(JsonObject root, String name, StructureSpread fallback) {
        if (!root.has(name)) {
            return fallback;
        }
        if (!root.get(name).isJsonObject()) {
            throw new IllegalArgumentException(name + " must be an object with enabled, spacing and separation");
        }
        JsonObject section = root.getAsJsonObject(name);
        try {
            return new StructureSpread(
                    section.has("enabled") ? flag(name, section.get("enabled")) : fallback.enabled(),
                    section.has("spacing") ? whole(section.get("spacing")) : fallback.spacing(),
                    section.has("separation") ? whole(section.get("separation")) : fallback.separation());
        } catch (ArithmeticException | NumberFormatException | UnsupportedOperationException
                | IllegalStateException e) {
            throw new IllegalArgumentException(name + " spacing and separation must be whole numbers", e);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(name + ": " + e.getMessage(), e);
        }
    }

    /** The integer a number holds; 2.5 and "2" are not whole numbers here. */
    private static int whole(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalStateException("not a number");
        }
        return value.getAsBigDecimal().intValueExact();
    }

    private static boolean flag(String name, JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(name + ": enabled must be true or false");
        }
        return value.getAsBoolean();
    }

    public String toJson() {
        JsonObject root = new JsonObject();
        root.add("cities", sectionJson(cities));
        root.add("farms", sectionJson(farms));
        root.addProperty("hatchetMaxLogs", hatchetMaxLogs);
        return GSON.toJson(root) + "\n";
    }

    private static JsonObject sectionJson(StructureSpread spacing) {
        JsonObject section = new JsonObject();
        section.addProperty("enabled", spacing.enabled());
        section.addProperty("spacing", spacing.spacing());
        section.addProperty("separation", spacing.separation());
        return section;
    }
}
