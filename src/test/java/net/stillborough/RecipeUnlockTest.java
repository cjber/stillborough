package net.stillborough;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** A recipe without an unlock advancement never appears in the recipe book. */
class RecipeUnlockTest {
  @Test
  void everyRecipeHasAnUnlockAdvancement() throws IOException, URISyntaxException {
    Path data = directory("/data/stillborough/recipe").getParent();
    boolean plural = Files.isDirectory(data.resolve("recipes"));
    List<Path> recipes = files(data.resolve(plural ? "recipes" : "recipe"));
    StringBuilder unlocks = new StringBuilder();
    for (Path file : files(data.resolve(plural ? "advancements" : "advancement"))) {
      unlocks.append(Files.readString(file));
    }
    assertFalse(recipes.isEmpty());
    for (Path recipe : recipes) {
      String id = "stillborough:" + recipe.getFileName().toString().replace(".json", "");
      assertTrue(unlocks.indexOf('"' + id + '"') >= 0, id + " has no unlock advancement");
    }
  }

  private static Path directory(String name) throws URISyntaxException {
    URL url = RecipeUnlockTest.class.getResource(name);
    if (url == null) {
      url = RecipeUnlockTest.class.getResource(name + "s");
    }
    return Path.of(url.toURI());
  }

  private static List<Path> files(Path root) throws IOException {
    try (Stream<Path> paths = Files.walk(root)) {
      return paths.filter(Files::isRegularFile).toList();
    }
  }
}
