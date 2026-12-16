package net.stillborough.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StillboroughConfigTest {
    @Test
    void defaultsRoundTrip() {
        assertEquals(StillboroughConfig.DEFAULTS, StillboroughConfig.parse(StillboroughConfig.DEFAULTS.toJson()));
    }

    @Test
    void missingSectionsKeepDefaults() {
        var config = StillboroughConfig.parse("{\"cities\": {\"spacing\": 60}}");
        assertEquals(new SpawnSpacing(60, 14), config.cities());
        assertEquals(StillboroughConfig.DEFAULTS.farms(), config.farms());
    }

    @Test
    void separationMustBeSmallerThanSpacing() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> StillboroughConfig.parse("{\"farms\": {\"spacing\": 10, \"separation\": 10}}"));
        assertTrue(error.getMessage().startsWith("farms:"), error.getMessage());
    }

    @Test
    void rejectsNonNumbersAndNonObjects() {
        assertThrows(IllegalArgumentException.class,
                () -> StillboroughConfig.parse("{\"cities\": {\"spacing\": \"far\"}}"));
        assertThrows(IllegalArgumentException.class, () -> StillboroughConfig.parse("{\"cities\": 40}"));
        assertThrows(IllegalArgumentException.class, () -> StillboroughConfig.parse("[]"));
        assertThrows(IllegalArgumentException.class, () -> new SpawnSpacing(0, 0));
    }

    @Test
    void loadWritesDefaultsThenReadsEdits(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("config/stillborough.json");
        StillboroughConfig.load(file);
        assertTrue(Files.exists(file));
        assertEquals(StillboroughConfig.DEFAULTS, StillboroughConfig.get());

        Files.writeString(file, "{\"cities\": {\"spacing\": 80, \"separation\": 30}}");
        StillboroughConfig.load(file);
        assertEquals(new SpawnSpacing(80, 30), StillboroughConfig.get().cities());

        Files.writeString(file, "{\"cities\": {\"spacing\": 5, \"separation\": 9}}");
        StillboroughConfig.load(file);
        assertEquals(StillboroughConfig.DEFAULTS, StillboroughConfig.get());
    }
}
