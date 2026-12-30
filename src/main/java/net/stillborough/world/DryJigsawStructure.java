package net.stillborough.world;

import com.mojang.datafixers.util.Either;
//? if >=1.21 {
import com.mojang.serialization.MapCodec;
//?} else {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
*///?}
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.stillborough.Stillborough;
import net.stillborough.platform.Platform;

/**
 * A jigsaw structure that only starts where its assembled plot stands on dry, level ground. Vanilla
 * checks only the biome at the start, so a start near a shore would put a rigid plot over water.
 */
public final class DryJigsawStructure extends Structure {
//? if >=1.21 {
    public static final MapCodec<DryJigsawStructure> CODEC =
            JigsawStructure.CODEC.xmap(DryJigsawStructure::new, structure -> structure.jigsaw);
//?} else {
    /*public static final Codec<DryJigsawStructure> CODEC =
            jigsawMapCodec().xmap(DryJigsawStructure::new, structure -> structure.jigsaw).codec();

    @SuppressWarnings("unchecked")
    private static MapCodec<JigsawStructure> jigsawMapCodec() {
        return ((MapCodec.MapCodecCodec<JigsawStructure>) (Codec<?>) JigsawStructure.CODEC).codec();
    }
    *///?}
    public static final StructureType<DryJigsawStructure> TYPE = () -> CODEC;

    private final JigsawStructure jigsaw;

    public DryJigsawStructure(JigsawStructure jigsaw) {
        super(new StructureSettings(jigsaw.biomes(), jigsaw.spawnOverrides(), jigsaw.step(),
                jigsaw.terrainAdaptation()));
        this.jigsaw = jigsaw;
    }

    public static void register() {
        Platform.get().registerStructureType(Stillborough.id("dry_jigsaw"), TYPE);
    }

    /** The vanilla jigsaw whose pieces this structure wraps. */
    public JigsawStructure jigsaw() {
        return jigsaw;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return jigsaw.findGenerationPoint(context).flatMap(stub -> {
            // Most farm variants fail the biome check, so reject them before building pieces or
            // sampling the ground.
            if (!biomeValid(context, stub.position())) {
                return Optional.empty();
            }
            StructurePiecesBuilder pieces = stub.getPiecesBuilder();
            var box = pieces.getBoundingBox();
            var generator = context.chunkGenerator();
            boolean suitable = PlotSite.suitable(box.minX(), box.minZ(), box.maxX(), box.maxZ(),
                    (x, z) -> generator.getFirstFreeHeight(x, z,
                            Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(),
                            context.randomState()),
                    (x, z) -> generator.getFirstFreeHeight(x, z,
                            Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(),
                            context.randomState()));
            return suitable
                    ? Optional.of(new GenerationStub(stub.position(), Either.right(pieces)))
                    : Optional.empty();
        });
    }

    private static boolean biomeValid(GenerationContext context, BlockPos pos) {
        int x = QuartPos.fromBlock(pos.getX());
        int y = QuartPos.fromBlock(pos.getY());
        int z = QuartPos.fromBlock(pos.getZ());
//? if >=26.4 {
        /*return context.validBiome().test(context.noiseBiomeResolver().getNoiseBiome(x, y, z));
        *///?} elif >=26.3 {
        /*return context.validBiome().test(context.biomeResolver().getNoiseBiome(x, y, z));
        *///?} else {
        return context.validBiome().test(context.chunkGenerator().getBiomeSource().getNoiseBiome(
                x, y, z, context.randomState().sampler()));
        //?}
    }

    @Override
    public StructureType<?> type() {
        return TYPE;
    }
}
