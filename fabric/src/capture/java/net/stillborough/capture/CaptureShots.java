package net.stillborough.capture;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Selects which gallery shots a capture run takes. */
final class CaptureShots {
  private CaptureShots() {}

  /**
   * The shot names selected by the comma-separated {@code CAPTURE_ONLY} value, or every name when
   * it is empty. An unknown name fails with the valid names listed.
   */
  static List<String> select(String only, List<String> available) {
    if (only == null || only.isBlank()) {
      return available;
    }
    Set<String> requested = new LinkedHashSet<>();
    for (String name : only.split(",")) {
      String trimmed = name.trim();
      if (!trimmed.isEmpty()) {
        requested.add(trimmed);
      }
    }
    if (requested.isEmpty()) {
      return available;
    }
    for (String name : requested) {
      if (!available.contains(name)) {
        throw new IllegalArgumentException(
            "Unknown capture shot '" + name + "'; valid shots: " + String.join(", ", available));
      }
    }
    return available.stream().filter(requested::contains).toList();
  }
}
