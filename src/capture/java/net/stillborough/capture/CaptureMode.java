package net.stillborough.capture;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.WorldCreator;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.toast.AdvancementToast;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.Heightmap;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.structure.Structure;
import net.stillborough.StillboroughContent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Drives the client for scripts/capture.sh: creates a world from a fixed seed, goes to each town
 * and farm where the world generator put it, plays out what the shot shows, saves a screenshot, and
 * quits. A shot that cannot be staged stops the client with an error, so the script fails.
 */
public final class CaptureMode implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("stillborough-capture");
    private static final String SEED = System.getProperty("stillborough.capture.seed", "stillborough");
    private static final int SITE_RADIUS_CHUNKS = 8;
    private static final int LOADED_CHUNKS = 12;
    private static final int MIN_RENDER_TICKS = 200;
    private static final int MAX_RENDER_TICKS = 2400;
    private static final int MAX_ACTION_TICKS = 200;
    private static final int SWING_TICKS = 2;
    private static final int MORNING = 2000;
    private static final int DUSK = 12700;
    private static final int SPOT_RADIUS = 56;
    private static final double SWING_REACH = 2.2;

    private static final Site PLAINS = new Site("city_plains", -1093, -983);
    private static final Site TOWN_HALL = new Site("city_plains", -616, -3662);
    private static final Site DESERT = new Site("city_desert", 1656, 2760);
    private static final Site SNOWY = new Site("city_snowy", -1028, 282);
    private static final Site SAVANNA = new Site("city_savanna", 2753, -4296);
    private static final Site SAVANNA_HILL = new Site("city_savanna", -2473, 3352);
    private static final Site JUNGLE = new Site("city_jungle", -1016, -3756);
    private static final Site FOREST = new Site("city_forest", 1032, -2504);
    private static final Site FARM_PLAINS = new Site("farm_plains", 2516, 1585);
    private static final Site FARM_DESERT = new Site("farm_desert", -366, 3780);

    private static final List<Shot> SHOTS = List.of(
            orbit("town-plains", PLAINS, "square_well", 45, 31, 20),
            orbit("street-plains", PLAINS, "square_well", 300, 13, 6),
            orbit("town-desert", DESERT, "square_", 225, 25, 22),
            orbit("town-snowy", SNOWY, "square_", 90, 27, 20),
            orbit("town-savanna", SAVANNA, "square_", 0, 28, 18),
            orbit("town-jungle", JUNGLE, "square_", 0, 27, 18),
            orbit("undead-dusk", FOREST, "square_", 60, 9, 5.5).at(DUSK).doing(Action.UNDEAD),
            orbit("farm-plains", FARM_PLAINS, "farm/plains/farmstead", 60, 28, 19),
            orbit("farm-desert", FARM_DESERT, "farm/desert/", 45, 18, 12),
            inside("rotten-planks", TOWN_HALL, "town_hall", new Vec3d(3.2, 6.7, 10.2), new Vec3d(5.6, 4.6, 5))
                    .doing(Action.FALL),
            inside("town-hall-chest", TOWN_HALL, "town_hall", new Vec3d(6.2, 6.6, 9.6), new Vec3d(5.8, 5.4, 12.5))
                    .doing(Action.LOOT),
            orbit("machete", SAVANNA_HILL, "square_", 0, 0, 0).doing(Action.CLEAR),
            orbit("hatchet", SAVANNA, "square_", 0, 0, 0).doing(Action.FELL),
            orbit("advancement", SAVANNA, "square_", 180, 13, 6).doing(Action.ADVANCEMENT));

    private static volatile @Nullable Scene scene;

    private final Map<Site, StructureStart> starts = new HashMap<>();
    private Stage stage = Stage.TITLE;
    private int ticks;
    private int actedAt;
    private int shot;
    private CompletableFuture<Scene> framing;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    /** The scene the camera is held on, or null before the first one. */
    public static @Nullable Scene scene() {
        return scene;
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
                    server.execute(() -> run(server, "gamemode spectator @a", "gamerule doDaylightCycle false",
                            "weather clear 1000000", "gamerule doWeatherCycle false", "gamerule doMobSpawning false",
                            "gamerule announceAdvancements false", "gamerule randomTickSpeed 0"));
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
                    Action action = SHOTS.get(shot).action();
                    scene = framing.join();
                    client.options.hudHidden = action != Action.ADVANCEMENT;
                    client.options.setPerspective(action.showsPlayer ? Perspective.THIRD_PERSON_BACK : Perspective.FIRST_PERSON);
                    advance(Stage.RENDERING);
                }
            }
            case RENDERING -> {
                if (!surroundingsLoaded(client)) {
                    ticks = 0;
                }
                boolean rendered = client.worldRenderer.isTerrainRenderComplete();
                if (ticks >= MIN_RENDER_TICKS && rendered || ticks >= MAX_RENDER_TICKS) {
                    act(client, SHOTS.get(shot).action(), scene);
                    actedAt = -1;
                    advance(Stage.ACTING);
                }
            }
            case ACTING -> {
                Action action = SHOTS.get(shot).action();
                if (actedAt < 0 && happened(client, action, scene)) {
                    actedAt = ticks;
                }
                if (actedAt < 0 && ticks >= MAX_ACTION_TICKS) {
                    throw new IllegalStateException(SHOTS.get(shot).name() + ": " + action + " never happened");
                }
                if (actedAt >= 0 && ticks == actedAt + action.delay - SWING_TICKS && action.usesTool()) {
                    client.player.swingHand(Hand.MAIN_HAND);
                }
                if (actedAt >= 0 && ticks >= actedAt + action.delay && client.worldRenderer.isTerrainRenderComplete()) {
                    String name = SHOTS.get(shot).name() + ".png";
                    ScreenshotRecorder.saveScreenshot(client.runDirectory, name, client.getFramebuffer(),
                            message -> LOGGER.info("{}: {}", name, message.getString()));
                    client.setScreen(null);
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

    private static void run(MinecraftServer server, String... commands) {
        for (String command : commands) {
            server.getCommandManager().executeWithPrefix(server.getCommandSource().withSilent(), command);
        }
    }

    /** Plays the shot's action with the real item, block or screen. */
    private static void act(MinecraftClient client, Action action, Scene scene) {
        MinecraftServer server = client.getServer();
        switch (action) {
            case CLEAR, LOOT ->
                client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND,
                        new BlockHitResult(scene.subject().toCenterPos(), Direction.UP, scene.subject(), false));
            case FELL -> server.execute(() -> player(server).interactionManager.tryBreakBlock(scene.subject()));
            case FALL -> server.execute(() -> {
                Vec3d boards = scene.subject().up().toBottomCenterPos();
                player(server).teleport(server.getOverworld(), boards.x, boards.y, boards.z, scene.bodyYaw(), 25);
            });
            case ADVANCEMENT -> {
                client.getToastManager().clear();
                server.execute(() -> run(server, "advancement revoke @a only stillborough:adventure/empty_streets"));
            }
            case VIEW, UNDEAD -> {
            }
            default -> throw new IllegalStateException("unknown action " + action);
        }
    }

    /** A client with no chunks yet reports its terrain as rendered, so check they have arrived. */
    private static boolean surroundingsLoaded(MinecraftClient client) {
        ChunkPos centre = client.player.getChunkPos();
        return ChunkPos.stream(centre, LOADED_CHUNKS)
                .allMatch(pos -> client.world.getChunkManager().isChunkLoaded(pos.x, pos.z));
    }

    private static boolean happened(MinecraftClient client, Action action, Scene scene) {
        return switch (action) {
            case CLEAR, FELL, FALL -> client.world.getBlockState(scene.subject()).isAir();
            case LOOT -> client.currentScreen != null;
            case ADVANCEMENT -> client.getToastManager().getToast(AdvancementToast.class, Toast.TYPE) != null;
            case VIEW, UNDEAD -> true;
        };
    }

    /** Finds the shot's place in the world, sets the scene up and moves the player there. */
    private Scene frame(MinecraftServer server, Shot shot) {
        ServerWorld world = server.getOverworld();
        StructureStart start = starts.computeIfAbsent(shot.site(), site -> locate(world, site));
        PoolStructurePiece piece = found(piece(start, shot.piece()), shot.piece());
        Scene framed = switch (shot.action()) {
            case CLEAR -> undergrowth(world, start, piece);
            case FELL -> tree(world, start, piece);
            case FALL -> Scene.of(local(piece, shot.eye()), local(piece, shot.look()),
                    local(piece, new Vec3d(5.5, 4.5, 4.5)), local(piece, new Vec3d(5.5, 5, 2.5)));
            case LOOT -> Scene.of(local(piece, shot.eye()), local(piece, shot.look()),
                    local(piece, new Vec3d(3.5, 5.5, 12.5)), local(piece, new Vec3d(5.5, 5, 11.5)));
            case ADVANCEMENT -> Scene.of(local(piece, shot.eye()), local(piece, shot.look()),
                    local(piece, shot.look()), local(piece, new Vec3d(3.5, 2, 8.5)));
            case VIEW, UNDEAD -> {
                Vec3d eye = local(piece, shot.eye());
                Vec3d look = local(piece, shot.look());
                yield Scene.of(eye, look, look, eye);
            }
        };
        run(server, "time set " + shot.time(), "clear @a", "kill @e[type=#minecraft:undead]", "kill @e[type=item]");
        ServerPlayerEntity player = player(server);
        player.changeGameMode(shot.action().playsAsSurvivor() ? GameMode.SURVIVAL : GameMode.SPECTATOR);
        Vec3d stand = framed.stand();
        player.teleport(world, stand.x, stand.y, stand.z, framed.bodyYaw(), 15);
        switch (shot.action()) {
            case CLEAR -> hold(player, StillboroughContent.MACHETE);
            case FELL -> hold(player, StillboroughContent.HATCHET);
            case UNDEAD -> undead(world, piece, framed.eye());
            default -> {
            }
        }
        LOGGER.info("{}: eye {}, look {} {}, box {}", shot.name(), framed.eye(), framed.yaw(), framed.pitch(),
                start.getBoundingBox());
        return framed;
    }

    private static ServerPlayerEntity player(MinecraftServer server) {
        return server.getPlayerManager().getPlayerList().getFirst();
    }

    private static void hold(ServerPlayerEntity player, Item item) {
        player.getInventory().selectedSlot = 0;
        player.getInventory().setStack(0, new ItemStack(item));
    }

    /** The town's own night spawns, standing in the square and turned towards the camera. */
    private static void undead(ServerWorld world, PoolStructurePiece square, Vec3d eye) {
        List<EntityType<? extends MobEntity>> types = List.of(EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SKELETON,
                EntityType.ZOMBIE_VILLAGER, EntityType.ZOMBIE);
        double[][] spots = {{5.5, 4.5}, {11.5, 6.5}, {3.5, 9.5}, {9.5, 12.5}, {13.5, 11.5}};
        for (int i = 0; i < spots.length; i++) {
            Vec3d spot = local(square, new Vec3d(spots[i][0], 1, spots[i][1]));
            MobEntity mob = types.get(i).spawn(world, BlockPos.ofFloored(spot), SpawnReason.COMMAND);
            float yaw = yaw(eye.subtract(spot)) + (i - 2) * 18;
            mob.refreshPositionAndAngles(spot.x, spot.y, spot.z, yaw, 0);
            mob.setHeadYaw(yaw);
            mob.setBodyYaw(yaw);
            mob.setAiDisabled(true);
        }
    }

    /** The thickest natural undergrowth near the town with room for the player and a clear view. */
    private static Scene undergrowth(ServerWorld world, StructureStart start, PoolStructurePiece near) {
        Scene best = null;
        int most = 0;
        for (BlockPos column : naturalColumns(start, near)) {
            BlockPos pos = column.withY(surface(world, column.getX(), column.getZ()));
            if (!world.getBlockState(pos).isIn(StillboroughContent.MACHETE_CLEARABLE)) {
                continue;
            }
            int brush = 0;
            for (BlockPos each : BlockPos.iterate(pos.add(-1, -1, -1), pos.add(1, 1, 1))) {
                if (world.getBlockState(each).isIn(StillboroughContent.MACHETE_CLEARABLE)) {
                    brush++;
                }
            }
            if (brush <= most) {
                continue;
            }
            Scene found = beside(world, pos, 3.6, 2.1, 0.6);
            if (found != null) {
                best = found;
                most = brush;
            }
        }
        return found(best, "undergrowth");
    }

    /** The nearest natural tree with a bare trunk, room for the player and a clear view. */
    private static Scene tree(ServerWorld world, StructureStart start, PoolStructurePiece near) {
        for (BlockPos column : naturalColumns(start, near)) {
            BlockPos base = column.withY(surface(world, column.getX(), column.getZ()) - 1);
            int height = 0;
            while (world.getBlockState(base).isIn(BlockTags.LOGS)) {
                base = base.down();
                height++;
            }
            base = base.up();
            if (height < 5 || !world.getBlockState(base.down()).isIn(BlockTags.DIRT)
                    || !leafy(world.getBlockState(base.up(height)))) {
                continue;
            }
            Scene found = beside(world, base, 5.5, 2.4, 2);
            if (found != null) {
                return found;
            }
        }
        return found(null, "tree");
    }

    private static boolean leafy(BlockState state) {
        return state.isIn(BlockTags.LEAVES) && !state.get(LeavesBlock.PERSISTENT);
    }

    /**
     * Stands the player next to a block, on its level, with the camera to one side of the pair; null
     * when the ground or the view is blocked from every side.
     */
    private static @Nullable Scene beside(ServerWorld world, BlockPos subject, double distance, double height, double aim) {
        Vec3d base = subject.toBottomCenterPos();
        for (Direction out : Direction.Type.HORIZONTAL) {
            Vec3d stand = base.add(Vec3d.of(out.getVector()).multiply(SWING_REACH));
            if (surface(world, (int) Math.floor(stand.x), (int) Math.floor(stand.z)) != subject.getY()) {
                continue;
            }
            for (Direction side : List.of(out.rotateYClockwise(), out.rotateYCounterclockwise())) {
                Vec3d eye = base.add(Vec3d.of(out.getVector()).multiply(-0.4))
                        .add(Vec3d.of(side.getVector()).multiply(distance)).add(0, height, 0);
                Vec3d look = base.lerp(stand, 0.4).add(0, aim, 0);
                if (clear(world, eye, stand.add(0, 1.6, 0)) && clear(world, eye, stand.add(0, 0.3, 0))
                        && clear(world, eye, base.add(Vec3d.of(side.getVector()).multiply(0.7)).add(0, 0.3, 0))
                        && clear(world, eye, base.add(Vec3d.of(side.getVector()).multiply(0.7)).add(0, aim + 1, 0))) {
                    return Scene.of(eye, look, subject.toCenterPos(), stand);
                }
            }
        }
        return null;
    }

    private static boolean clear(ServerWorld world, Vec3d from, Vec3d to) {
        return world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.ANY,
                ShapeContext.absent())).getType() == HitResult.Type.MISS;
    }

    /** Columns around a piece, nearest first, that no building or street of the town covers. */
    private static List<BlockPos> naturalColumns(StructureStart start, PoolStructurePiece near) {
        BlockPos centre = near.getBoundingBox().getCenter();
        List<BlockPos> columns = new ArrayList<>();
        for (BlockPos pos : BlockPos.iterateOutwards(centre.withY(0), SPOT_RADIUS, 0, SPOT_RADIUS)) {
            if (start.getChildren().stream().noneMatch(piece -> piece.getBoundingBox().expand(2)
                    .contains(pos.withY(piece.getBoundingBox().getMinY())))) {
                columns.add(pos.toImmutable());
            }
        }
        return columns;
    }

    private static <T> T found(@Nullable T value, String what) {
        if (value == null) {
            throw new IllegalStateException("no usable " + what + " within reach");
        }
        return value;
    }

    private static @Nullable PoolStructurePiece piece(StructureStart start, String name) {
        for (StructurePiece piece : start.getChildren()) {
            if (piece instanceof PoolStructurePiece placed && placed.getPoolElement().toString().contains(name)) {
                return placed;
            }
        }
        return null;
    }

    /** A point in a piece's template, turned and moved to where the world generator placed it. */
    private static Vec3d local(PoolStructurePiece piece, Vec3d point) {
        return StructureTemplate.transformAround(point, BlockMirror.NONE, piece.getRotation(), BlockPos.ORIGIN)
                .add(Vec3d.of(piece.getPos()));
    }

    private static StructureStart locate(ServerWorld world, Site site) {
        RegistryEntry<Structure> structure = world.getRegistryManager().get(RegistryKeys.STRUCTURE)
                .getEntry(Identifier.of("stillborough", site.structure())).orElseThrow();
        Pair<BlockPos, RegistryEntry<Structure>> nearest = found(world.getChunkManager().getChunkGenerator()
                .locateStructure(world, RegistryEntryList.of(structure), new BlockPos(site.x(), 0, site.z()),
                        SITE_RADIUS_CHUNKS, false), site.toString());
        ChunkPos chunk = new ChunkPos(nearest.getFirst());
        return world.getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS).getStructureStart(structure.value());
    }

    /** The heightmap is empty until the chunk is fully generated, so load it before reading it. */
    private static int surface(ServerWorld world, int x, int z) {
        world.getChunk(new BlockPos(x, 0, z));
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static float yaw(Vec3d direction) {
        return (float) Math.toDegrees(MathHelper.atan2(-direction.x, direction.z));
    }

    /** A camera outside, turned around a point in a piece's centre. */
    private static Shot orbit(String name, Site site, String piece, double angle, double distance, double height) {
        Vec3d look = new Vec3d(8.5, 2, 8.5);
        double turn = Math.toRadians(angle);
        Vec3d eye = look.add(Math.sin(turn) * distance, height - look.y, Math.cos(turn) * distance);
        return new Shot(name, site, piece, eye, look, MORNING, Action.VIEW);
    }

    private static Shot inside(String name, Site site, String piece, Vec3d eye, Vec3d look) {
        return new Shot(name, site, piece, eye, look, MORNING, Action.VIEW);
    }

    private enum Stage { TITLE, CREATING, LOADING, SETUP, NEXT_SHOT, FRAMING, RENDERING, ACTING, FINISHING, DONE }

    /** What happens in a shot, whether the player is in it, and how many ticks later to take it. */
    private enum Action {
        VIEW(false, 0),
        UNDEAD(false, 0),
        CLEAR(true, 5),
        FELL(true, 8),
        FALL(true, 4),
        LOOT(false, 10),
        ADVANCEMENT(false, 25);

        private final boolean showsPlayer;
        private final int delay;

        Action(boolean showsPlayer, int delay) {
            this.showsPlayer = showsPlayer;
            this.delay = delay;
        }

        private boolean usesTool() {
            return this == CLEAR || this == FELL;
        }

        private boolean playsAsSurvivor() {
            return showsPlayer || this == LOOT;
        }
    }

    /** A town or farm to photograph: its structure and a spot near its centre in the fixed seed's world. */
    private record Site(String structure, int x, int z) {
    }

    /** A shot to take; eye and look are points in the piece's own template. */
    private record Shot(String name, Site site, String piece, Vec3d eye, Vec3d look, int time, Action action) {
        Shot at(int newTime) {
            return new Shot(name, site, piece, eye, look, newTime, action);
        }

        Shot doing(Action newAction) {
            return new Shot(name, site, piece, eye, look, time, newAction);
        }
    }

    /** A shot placed in the world: the camera, the block it is about and where the player stands. */
    public record Scene(Vec3d eye, float yaw, float pitch, BlockPos subject, Vec3d stand, float bodyYaw) {
        static Scene of(Vec3d eye, Vec3d look, Vec3d subject, Vec3d stand) {
            Vec3d aim = look.subtract(eye);
            return new Scene(eye, CaptureMode.yaw(aim),
                    (float) Math.toDegrees(-MathHelper.atan2(aim.y, aim.horizontalLength())),
                    BlockPos.ofFloored(subject), stand, CaptureMode.yaw(subject.subtract(stand)));
        }
    }
}
