package net.stillborough;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Model data for the Strongbox matches the shared sheet and its open lid rises. */
class StrongboxModelTest {
  private static final Map<String, List<Integer>> LOCKED_UVS =
      Map.of(
          "north", List.of(0, 0, 5, 8),
          "south", List.of(5, 0, 10, 8),
          "west", List.of(10, 0, 13, 8),
          "east", List.of(13, 0, 16, 8),
          "up", List.of(0, 8, 5, 14),
          "down", List.of(5, 8, 10, 14));

  private static final Map<String, List<Integer>> PRIED_BASE_UVS =
      Map.of(
          "north", List.of(0, 3, 5, 8),
          "south", List.of(5, 3, 10, 8),
          "west", List.of(10, 3, 13, 8),
          "east", List.of(13, 3, 16, 8),
          "up", List.of(5, 8, 10, 14),
          "down", List.of(5, 8, 10, 14));

  private static final Map<String, List<Integer>> PRIED_LID_UVS =
      Map.of(
          "north", List.of(0, 0, 5, 3),
          "south", List.of(5, 0, 10, 3),
          "west", List.of(10, 0, 13, 3),
          "east", List.of(13, 0, 16, 3),
          "up", List.of(0, 8, 5, 14),
          "down", List.of(5, 8, 10, 14));

  @Test
  void modelsMapEveryFaceToTheSharedSheet() throws IOException, URISyntaxException {
    JsonArray lockedElements = model("strongbox").getAsJsonArray("elements");
    assertEquals(1, lockedElements.size());
    assertFaceUvs("strongbox", lockedElements.get(0).getAsJsonObject(), LOCKED_UVS);

    JsonArray priedElements = model("strongbox_pried").getAsJsonArray("elements");
    assertEquals(2, priedElements.size());
    assertFaceUvs("strongbox_pried base", priedElements.get(0).getAsJsonObject(), PRIED_BASE_UVS);
    assertFaceUvs("strongbox_pried lid", priedElements.get(1).getAsJsonObject(), PRIED_LID_UVS);
  }

  @Test
  void priedLidRisesAboveTheBase() throws IOException, URISyntaxException {
    JsonArray elements = model("strongbox_pried").getAsJsonArray("elements");
    JsonObject base = elements.get(0).getAsJsonObject();
    JsonObject lid = elements.get(1).getAsJsonObject();
    JsonObject rotation = lid.getAsJsonObject("rotation");
    assertEquals("x", rotation.get("axis").getAsString());
    double angle = rotation.get("angle").getAsDouble();

    JsonArray origin = rotation.getAsJsonArray("origin");
    JsonArray from = lid.getAsJsonArray("from");
    // The lid's front bottom edge is at north (z=from) and y=from.
    double dy = from.get(1).getAsDouble() - origin.get(1).getAsDouble();
    double dz = from.get(2).getAsDouble() - origin.get(2).getAsDouble();
    double radians = Math.toRadians(angle);
    double edgeY = origin.get(1).getAsDouble() + dy * Math.cos(radians) - dz * Math.sin(radians);
    double baseTop = base.getAsJsonArray("to").get(1).getAsDouble();
    assertTrue(
        edgeY > baseTop, "pried lid front edge ends at y=" + edgeY + ", base top is y=" + baseTop);
  }

  private static void assertFaceUvs(
      String model, JsonObject element, Map<String, List<Integer>> expected) {
    JsonObject faces = element.getAsJsonObject("faces");
    assertEquals(expected.keySet(), faces.keySet(), model + " faces");
    for (Map.Entry<String, List<Integer>> entry : expected.entrySet()) {
      JsonArray uv = faces.getAsJsonObject(entry.getKey()).getAsJsonArray("uv");
      String label = model + " " + entry.getKey() + " uv";
      assertEquals(4, uv.size(), label);
      for (int i = 0; i < uv.size(); i++) {
        assertEquals(entry.getValue().get(i).doubleValue(), uv.get(i).getAsDouble(), label);
      }
    }
  }

  private static JsonObject model(String name) throws IOException, URISyntaxException {
    URL url =
        StrongboxModelTest.class.getResource("/assets/stillborough/models/block/" + name + ".json");
    assertTrue(url != null, name + " model is missing from resources");
    JsonObject model =
        JsonParser.parseString(Files.readString(Path.of(url.toURI()))).getAsJsonObject();
    assertFalse(model.has("texture_size"), name + " relies on texture_size");
    return model;
  }
}
