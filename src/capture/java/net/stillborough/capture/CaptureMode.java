package net.stillborough.capture;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.WorldCreator;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.structure.Structure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Drives the client for scripts/capture.sh: creates a world from a fixed seed, finds each town and
 * farm variant, frames it from above in daylight with the HUD hidden, saves a screenshot, and quits.
 */
public final class CaptureMode implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("stillborough-capture");
    private static final String SEED = System.getProperty("stillborough.capture.seed", "stillborough");
    private static final int SEARCH_RADIUS_CHUNKS = 160;
    private static final int LEVEL_RANGE = 10;
    private static final int MIN_RENDER_TICKS = 300;
    private static final int MAX_RENDER_TICKS = 2400;

    private static final List<Shot> SHOTS = List.of(
            new Shot("town-plains", "city_plains", View.OVERVIEW, 35),
            new Shot("street-plains", "city_plains", View.STREET, 200),
            new Shot("town-desert", "city_desert", View.OVERVIEW, 140),
            new Shot("town-snowy", "city_snowy", View.OVERVIEW, 300),
            new Shot("town-taiga", "city_taiga", View.OVERVIEW, 60),
            new Shot("town-savanna", "city_savanna", View.OVERVIEW, 220),
            new Shot("town-forest", "city_forest", View.CLOSE, 120, true),
            new Shot("town-jungle", "city_jungle", View.OVERVIEW, 40, true),
            new Shot("town-swamp", "city_swamp", View.CLOSE, 200, true),
            new Shot("farm-plains", "farm_plains", View.FARM, 45),
            new Shot("farm-desert", "farm_desert", View.FARM, 250));

    private Stage stage = Stage.TITLE;
    private int ticks;
    private int shot;
    private CompletableFuture<Boolean> framing;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        ticks++;
        switch (stage) {
            case TITLE -> {
                if (client.currentScreen instanceof TitleScreen) {
                    CreateWorldScreen.create(client, client.currentScreen);
                    advance(Stage.CREATING);
                }
            }
            case CREATING -> {
                if (client.currentScreen instanceof CreateWorldScreen screen) {
                    WorldCreator creator = screen.getWorldCreator();
                    creator.setWorldName("capture");
                    creator.setSeed(SEED);
                    creator.setGameMode(WorldCreator.Mode.CREATIVE);
                    creator.setCheatsEnabled(true);
                    pressCreate(screen);
                    advance(Stage.LOADING);
                }
            }
            case LOADING -> {
                if (client.world != null && client.player != null && client.getServer() != null) {
                    advance(Stage.SETUP);
                }
            }
            case SETUP -> {
                if (ticks >= 40) {
                    MinecraftServer server = client.getServer();
                    server.execute(() -> {
                        for (String command : List.of("gamemode spectator @a", "time set 1000",
                                "gamerule doDaylightCycle false", "weather clear 1000000",
                                "gamerule doWeatherCycle false", "gamerule doMobSpawning false")) {
                            server.getCommandManager().executeWithPrefix(server.getCommandSource(), command);
                        }
                    });
                    client.options.hudHidden = true;
                    advance(Stage.NEXT_SHOT);
                }
            }
            case NEXT_SHOT -> {
                if (shot >= SHOTS.size()) {
                    advance(Stage.FINISHING);
                    return;
                }
                Shot current = SHOTS.get(shot);
                MinecraftServer server = client.getServer();
                framing = CompletableFuture.supplyAsync(() -> frame(server, current), server);
                advance(Stage.FRAMING);
            }
            case FRAMING -> {
                if (framing.isDone()) {
                    if (framing.join()) {
                        advance(Stage.RENDERING);
                    } else {
                        shot++;
                        advance(Stage.NEXT_SHOT);
                    }
                }
            }
            case RENDERING -> {
                boolean rendered = client.worldRenderer.isTerrainRenderComplete();
                if (ticks >= MIN_RENDER_TICKS && rendered || ticks >= MAX_RENDER_TICKS) {
                    String name = SHOTS.get(shot).name() + ".png";
                    ScreenshotRecorder.saveScreenshot(client.runDirectory, name, client.getFramebuffer(),
                            message -> LOGGER.info("{}: {}", name, message.getString()));
                    shot++;
                    advance(Stage.NEXT_SHOT);
                }
            }
            case FINISHING -> {
                if (ticks >= 60) {
                    LOGGER.info("Capture finished");
                    advance(Stage.DONE);
                    client.scheduleStop();
                }
            }
            case DONE -> {
            }
            default -> throw new IllegalStateException("unknown stage " + stage);
        }
    }

    private void advance(Stage next) {
        stage = next;
        ticks = 0;
    }

    private static void pressCreate(CreateWorldScreen screen) {
        for (var child : screen.children()) {
            if (child instanceof ButtonWidget button
                    && button.getMessage().getContent() instanceof TranslatableTextContent text
                    && text.getKey().equals("selectWorld.create")) {
                button.onPress();
                return;
            }
        }
        throw new IllegalStateException("no Create New World button on the create world screen");
    }

    /** Finds the shot's structure and moves the player to its camera spot; false when none is near. */
    private static boolean frame(MinecraftServer server, Shot shot) {
        ServerWorld world = server.getOverworld();
        Identifier id = Identifier.of("stillborough", shot.structure());
        RegistryEntry<Structure> structure = world.getRegistryManager().get(RegistryKeys.STRUCTURE)
                .getEntry(id).orElseThrow();
        StructureStart start = shot.inBiome() ? locateSettled(world, structure) : locateNearest(world, structure);
        if (start == null || !start.hasChildren()) {
            LOGGER.error("{} has no usable start within {} chunks", id, SEARCH_RADIUS_CHUNKS);
            return false;
        }
        BlockBox box = shot.view() == View.STREET ? start.getChildren().get(0).getBoundingBox() : start.getBoundingBox();
        double centreX = (box.getMinX() + box.getMaxX() + 1) / 2.0;
        double centreZ = (box.getMinZ() + box.getMaxZ() + 1) / 2.0;
        int ground = surface(world, (int) centreX, (int) centreZ);
        double radius = Math.max(box.getBlockCountX(), box.getBlockCountZ()) / 2.0;
        double angle = Math.toRadians(shot.angle());
        double distance = switch (shot.view()) {
            case OVERVIEW -> radius * 0.75 + 12;
            case CLOSE -> radius * 0.4 + 6;
            case FARM -> radius + 10;
            case STREET -> radius + 2;
        };
        double cameraX = centreX + Math.sin(angle) * distance;
        double cameraZ = centreZ + Math.cos(angle) * distance;
        int cameraGround = surface(world, (int) cameraX, (int) cameraZ);
        double cameraY = switch (shot.view()) {
            case OVERVIEW -> Math.max(ground, cameraGround) + radius * 0.45 + 12;
            case CLOSE -> Math.max(ground, cameraGround) + radius * 0.25 + 8;
            case FARM -> Math.max(ground, cameraGround) + radius * 0.5 + 8;
            case STREET -> Math.max(ground, cameraGround) + 3.5;
        };
        double targetY = shot.view() == View.STREET ? cameraY - 2 : ground;
        double dx = centreX - cameraX;
        double dz = centreZ - cameraZ;
        float yaw = (float) Math.toDegrees(MathHelper.atan2(-dx, dz));
        float pitch = (float) Math.toDegrees(-MathHelper.atan2(targetY - cameraY, Math.sqrt(dx * dx + dz * dz)));
        Optional<ServerPlayerEntity> player = server.getPlayerManager().getPlayerList().stream().findFirst();
        if (player.isEmpty()) {
            return false;
        }
        player.get().teleport(world, cameraX, cameraY, cameraZ, yaw, pitch);
        LOGGER.info("{}: {} at {} {} {}, box {}", shot.name(), id, (int) cameraX, (int) cameraY, (int) cameraZ, box);
        return true;
    }

    private static StructureStart locateNearest(ServerWorld world, RegistryEntry<Structure> structure) {
        Pair<BlockPos, RegistryEntry<Structure>> found = world.getChunkManager().getChunkGenerator()
                .locateStructure(world, RegistryEntryList.of(structure), BlockPos.ORIGIN, SEARCH_RADIUS_CHUNKS, false);
        return found == null ? null : startAt(world, structure, found.getFirst());
    }

    /**
     * Searches outwards from rings of origins for a start whose centre is in one of the structure's own
     * biomes and whose area is level, so the gallery shows the town where a player will find it.
     */
    private static StructureStart locateSettled(ServerWorld world, RegistryEntry<Structure> structure) {
        StructureStart best = null;
        int bestRange = Integer.MAX_VALUE;
        for (BlockPos origin : searchOrigins()) {
            Pair<BlockPos, RegistryEntry<Structure>> found = world.getChunkManager().getChunkGenerator()
                    .locateStructure(world, RegistryEntryList.of(structure), origin, SEARCH_RADIUS_CHUNKS, false);
            StructureStart start = found == null ? null : startAt(world, structure, found.getFirst());
            if (start == null || !start.hasChildren()) {
                continue;
            }
            BlockBox box = start.getBoundingBox();
            int x = (box.getMinX() + box.getMaxX()) / 2;
            int z = (box.getMinZ() + box.getMaxZ()) / 2;
            BlockPos centre = new BlockPos(x, surface(world, x, z), z);
            if (!structure.value().getValidBiomes().contains(world.getBiome(centre))) {
                continue;
            }
            int range = heightRange(world, box);
            if (range <= LEVEL_RANGE) {
                return start;
            }
            if (range < bestRange) {
                best = start;
                bestRange = range;
            }
        }
        return best;
    }

    private static List<BlockPos> searchOrigins() {
        List<BlockPos> origins = new ArrayList<>();
        origins.add(BlockPos.ORIGIN);
        for (int ring = 1; ring <= 2; ring++) {
            for (int i = 0; i < 8 * ring; i++) {
                double angle = 2 * Math.PI * i / (8 * ring);
                origins.add(new BlockPos((int) (Math.cos(angle) * ring * 1200), 0, (int) (Math.sin(angle) * ring * 1200)));
            }
        }
        return origins;
    }

    private static int heightRange(ServerWorld world, BlockBox box) {
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 4; j++) {
                int x = box.getMinX() + box.getBlockCountX() * i / 4;
                int z = box.getMinZ() + box.getBlockCountZ() * j / 4;
                int y = surface(world, Math.min(x, box.getMaxX()), Math.min(z, box.getMaxZ()));
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
        }
        return high - low;
    }

    private static StructureStart startAt(ServerWorld world, RegistryEntry<Structure> structure, BlockPos pos) {
        ChunkPos chunk = new ChunkPos(pos);
        return world.getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS).getStructureStart(structure.value());
    }

    /** The heightmap is empty until the chunk is fully generated, so load it before reading it. */
    private static int surface(ServerWorld world, int x, int z) {
        world.getChunk(new BlockPos(x, 0, z));
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private enum Stage { TITLE, CREATING, LOADING, SETUP, NEXT_SHOT, FRAMING, RENDERING, FINISHING, DONE }

    private enum View { OVERVIEW, CLOSE, STREET, FARM }

    private record Shot(String name, String structure, View view, double angle, boolean inBiome) {
        Shot(String name, String structure, View view, double angle) {
            this(name, structure, view, angle, false);
        }
    }
}
