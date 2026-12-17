package net.stillborough.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.SpreadType;
import net.minecraft.world.gen.chunk.placement.StructurePlacementType;
import net.stillborough.config.StructureSpread;
import net.stillborough.config.StillboroughConfig;

/**
 * Vanilla random spread placement whose on switch, spacing and separation come from the config file
 * instead of the structure set JSON, so server owners can change them without a data pack.
 */
// Vanilla marks exclusion zones deprecated but still honours them, and the inherited codec reads
// one; the city set uses it to keep towns away from villages.
@SuppressWarnings("deprecation")
public final class ConfiguredSpreadPlacement extends RandomSpreadStructurePlacement {
    public static final MapCodec<ConfiguredSpreadPlacement> CODEC = RecordCodecBuilder.mapCodec(instance ->
            buildCodec(instance)
                    .and(Setting.CODEC.fieldOf("setting").forGetter(placement -> placement.setting))
                    .apply(instance, ConfiguredSpreadPlacement::new));
    public static final StructurePlacementType<ConfiguredSpreadPlacement> TYPE = () -> CODEC;

    private final Setting setting;
    private final boolean enabled;

    private ConfiguredSpreadPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt, Optional<ExclusionZone> exclusionZone, Setting setting) {
        this(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, setting,
                setting.spread(StillboroughConfig.get()));
    }

    private ConfiguredSpreadPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt, Optional<ExclusionZone> exclusionZone, Setting setting, StructureSpread spread) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone,
                spread.spacing(), spread.separation(), SpreadType.LINEAR);
        this.setting = setting;
        this.enabled = spread.enabled();
    }

    /** A placement for {@code setting} that reads {@code spread} instead of the config file. */
    public static ConfiguredSpreadPlacement of(Setting setting, StructureSpread spread, int salt) {
        return new ConfiguredSpreadPlacement(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt,
                Optional.empty(), setting, spread);
    }

    public boolean enabled() {
        return enabled;
    }

    @Override
    protected boolean isStartChunk(StructurePlacementCalculator calculator, int chunkX, int chunkZ) {
        return enabled && super.isStartChunk(calculator, chunkX, chunkZ);
    }

    public Setting setting() {
        return setting;
    }

    @Override
    public StructurePlacementType<?> getType() {
        return TYPE;
    }

    /** Which config section a structure set reads. */
    public enum Setting implements StringIdentifiable {
        CITY("city"),
        FARM("farm");

        public static final Codec<Setting> CODEC = StringIdentifiable.createCodec(Setting::values);

        private final String name;

        Setting(String name) {
            this.name = name;
        }

        public StructureSpread spread(StillboroughConfig config) {
            return this == CITY ? config.cities() : config.farms();
        }

        @Override
        public String asString() {
            return name;
        }
    }
}
