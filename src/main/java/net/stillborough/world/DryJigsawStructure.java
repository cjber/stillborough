package net.stillborough.world;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.JigsawStructure;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

/**
 * A jigsaw structure that only starts where its assembled plot stands on dry, level ground. Vanilla
 * checks only the biome at the start, so a start near a shore would put a rigid plot over water.
 */
public final class DryJigsawStructure extends Structure {
    public static final MapCodec<DryJigsawStructure> CODEC = JigsawStructure.CODEC.xmap(DryJigsawStructure::new,
            structure -> structure.jigsaw);
    public static final StructureType<DryJigsawStructure> TYPE = () -> CODEC;

    private final JigsawStructure jigsaw;

    private DryJigsawStructure(JigsawStructure jigsaw) {
        super(new Config(jigsaw.getValidBiomes(), jigsaw.getStructureSpawns(), jigsaw.getFeatureGenerationStep(),
                jigsaw.getTerrainAdaptation()));
        this.jigsaw = jigsaw;
    }

    @Override
    protected Optional<StructurePosition> getStructurePosition(Context context) {
        return jigsaw.getStructurePosition(context).flatMap(position -> {
            StructurePiecesCollector pieces = position.generate();
            BlockBox box = pieces.getBoundingBox();
            var generator = context.chunkGenerator();
            boolean suitable = PlotSite.suitable(box.getMinX(), box.getMinZ(), box.getMaxX(), box.getMaxZ(),
                    (x, z) -> generator.getHeight(x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(),
                            context.noiseConfig()),
                    (x, z) -> generator.getHeight(x, z, Heightmap.Type.OCEAN_FLOOR_WG, context.world(),
                            context.noiseConfig()));
            return suitable ? Optional.of(new StructurePosition(position.position(), Either.right(pieces)))
                    : Optional.empty();
        });
    }

    @Override
    public StructureType<?> getType() {
        return TYPE;
    }
}
