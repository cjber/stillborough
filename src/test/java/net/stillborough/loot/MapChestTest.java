package net.stillborough.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MapChestTest {
  /** The search blocks the server thread, and a wide one runs past the watchdog's 60 seconds. */
  private static final int MAX_SEARCH_RADIUS = 12;

  @Test
  void townHallsMapFarmsWithinABoundedSearch() throws IOException {
    assertMap("city_town_hall", "stillborough:farms");
  }

  @Test
  void farmhousesMapTownsWithinABoundedSearch() throws IOException {
    assertMap("farm_house", "stillborough:cities");
  }

  private static void assertMap(String chest, String destination) throws IOException {
    JsonObject map = findMap(read(chest));
    assertNotNull(map, chest + " has no map");
    assertEquals(destination, map.get("destination").getAsString().replace("#", ""));
    // Without the field vanilla searches 50 rings.
    assertTrue(
        map.has("search_radius") && map.get("search_radius").getAsInt() <= MAX_SEARCH_RADIUS,
        chest + " searches too far: " + map);
  }

  private static JsonElement read(String chest) throws IOException {
    // Minecraft 1.20.1 names the folder in the plural.
    for (String folder : new String[] {"loot_table", "loot_tables"}) {
      String path = "/data/stillborough/" + folder + "/chests/" + chest + ".json";
      try (InputStream in = MapChestTest.class.getResourceAsStream(path)) {
        if (in != null) {
          return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
      }
    }
    throw new IOException("missing chest table " + chest);
  }

  private static JsonObject findMap(JsonElement node) {
    if (node.isJsonArray()) {
      for (JsonElement child : node.getAsJsonArray()) {
        JsonObject found = findMap(child);
        if (found != null) {
          return found;
        }
      }
    } else if (node.isJsonObject()) {
      JsonObject object = node.getAsJsonObject();
      if (object.has("destination")) {
        return object;
      }
      for (var entry : object.entrySet()) {
        JsonObject found = findMap(entry.getValue());
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }
}
