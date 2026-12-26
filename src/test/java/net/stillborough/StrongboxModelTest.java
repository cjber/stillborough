package net.stillborough;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Strongbox models use the shared 32x16 sheet in the 0..16 units Minecraft reads. */
class StrongboxModelTest {
  private static final Set<String> FACES =
      Set.of("north", "south", "west", "east", "up", "down");

  @Test
  void strongboxModelsUseTheSharedSheetWithinSixteenUnits()
      throws IOException, URISyntaxException {
    for (String modelName : new String[] {"strongbox", "strongbox_pried"}) {
      JsonObject model =
          JsonParser.parseString(Files.readString(model(modelName))).getAsJsonObject();
      assertFalse(model.has("texture_size"), modelName + " relies on texture_size");
      JsonArray elements = model.getAsJsonArray("elements");
      assertTrue(elements != null && !elements.isEmpty(), modelName + " has no elements");
      for (JsonElement element : elements) {
        JsonObject faces = element.getAsJsonObject().getAsJsonObject("faces");
        assertEquals(FACES, faces.keySet(), modelName + " faces");
        for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
          JsonArray uv = entry.getValue().getAsJsonObject().getAsJsonArray("uv");
          assertEquals(4, uv.size(), modelName + " " + entry.getKey() + " uv");
          for (int i = 0; i < uv.size(); i++) {
            int value = uv.get(i).getAsInt();
            assertTrue(
                value >= 0 && value <= 16,
                modelName + " " + entry.getKey() + " uv[" + i + "] is " + value);
          }
          assertTrue(
              uv.get(0).getAsInt() < uv.get(2).getAsInt(),
              modelName + " " + entry.getKey() + " has no width");
          assertTrue(
              uv.get(1).getAsInt() < uv.get(3).getAsInt(),
              modelName + " " + entry.getKey() + " has no height");
        }
      }
    }
  }

  private static Path model(String name) throws URISyntaxException {
    URL url =
        StrongboxModelTest.class.getResource(
            "/assets/stillborough/models/block/" + name + ".json");
    assertTrue(url != null, name + " model is missing from resources");
    return Path.of(url.toURI());
  }
}
