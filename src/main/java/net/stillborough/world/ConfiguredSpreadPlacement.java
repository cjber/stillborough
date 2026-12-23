package net.stillborough.world;

//? if >=1.21 {
import com.mojang.serialization.MapCodec;
//?} else {
/*import com.mojang.serialization.Codec;
*///?}
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}
import net.stillborough.Stillborough;
import net.stillborough.config.StructureSpread;
import net.stillborough.config.StillboroughConfig;
import net.stillborough.platform.Platform;

/**
 * Vanilla random spread placement whose on switch, spacing and separation come from the config file
 * instead of the structure set JSON, so server owners can change them without a data pack.
 */
// Vanilla marks exclusion zones deprecated but still honours them, and the inherited codec reads
// one; the city set uses it to keep towns away from villages.
@SuppressWarnings("deprecation")
public final class ConfiguredSpreadPlacement extends RandomSpreadStructurePlacement {
//? if >=1.21 {
    public static final MapCodec<ConfiguredSpreadPlacement> CODEC = RecordCodecBuilder.mapCodec(instance ->
            placementCodec(instance)
                    .and(Setting.CODEC.fieldOf("setting").forGetter(placement -> placement.setting))
                    .apply(instance, ConfiguredSpreadPlacement::new));
//?} else {
    /*public static final Codec<ConfiguredSpreadPlacement> CODEC = RecordCodecBuilder.create(instance ->
            placementCodec(instance)
                    .and(Setting.CODEC.fieldOf("setting").forGetter(placement -> placement.setting))
                    .apply(instance, ConfiguredSpreadPlacement::new));
    *///?}
//? if <26.4.1 {
    public static final StructurePlacementType<ConfiguredSpreadPlacement> TYPE = () -> CODEC;
//?}

    private final Setting setting;
    private final boolean enabled;

    private ConfiguredSpreadPlacement(Vec3i locateOffset,
//? if >=26.4.1 {
            /*net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt,
            Optional<net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone> exclusionZone,
            *///?} else {
            StructurePlacement.FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt, Optional<StructurePlacement.ExclusionZone> exclusionZone,
            //?}
            Setting setting) {
        this(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, setting,
                setting.spread(StillboroughConfig.get()));
    }

    private ConfiguredSpreadPlacement(Vec3i locateOffset,
//? if >=26.4.1 {
            /*net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt,
            Optional<net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone> exclusionZone,
            *///?} else {
            StructurePlacement.FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt, Optional<StructurePlacement.ExclusionZone> exclusionZone,
            //?}
            Setting setting, StructureSpread spread) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone,
                spread.spacing(), spread.separation(), RandomSpreadType.LINEAR);
        this.setting = setting;
        this.enabled = spread.enabled();
    }

    /** A placement for {@code setting} that reads {@code spread} instead of the config file. */
    public static ConfiguredSpreadPlacement of(Setting setting, StructureSpread spread, int salt) {
        return new ConfiguredSpreadPlacement(Vec3i.ZERO,
//? if >=26.4.1 {
                /*net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.FrequencyReductionMethod.DEFAULT,
                1.0F, salt, Optional.empty(), setting, spread);
        *///?} else {
                StructurePlacement.FrequencyReductionMethod.DEFAULT,
                1.0F, salt, Optional.empty(), setting, spread);
        //?}
    }

    public boolean enabled() {
        return enabled;
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState calculator, int chunkX,
            int chunkZ) {
        return enabled && super.isPlacementChunk(calculator, chunkX, chunkZ);
    }

    public Setting setting() {
        return setting;
    }

    public static void register() {
        Platform.get().registerStructurePlacement(Stillborough.id("configured_spread"),
//? if >=26.4.1 {
                /*CODEC);
                *///?} else {
                TYPE);
                //?}
    }

//? if >=26.4.1 {
    /*@Override
    @SuppressWarnings("unchecked")
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return (MapCodec<RandomSpreadStructurePlacement>) (MapCodec<?>) CODEC;
    }
    *///?} else {
    @Override
    public StructurePlacementType<?> type() {
        return TYPE;
    }
    //?}

    /** Which config section a structure set reads. */
    public enum Setting implements StringRepresentable {
        CITY("city"),
        FARM("farm");

        public static final com.mojang.serialization.Codec<Setting> CODEC =
                StringRepresentable.fromEnum(Setting::values);

        private final String name;

        Setting(String name) {
            this.name = name;
        }

        /** The structure set of this kind, and the tag its exploration maps search. */
        public ResourceLocation id() {
            return Stillborough.id(this == CITY ? "cities" : "farms");
        }

        public StructureSpread spread(StillboroughConfig config) {
            return this == CITY ? config.cities() : config.farms();
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
