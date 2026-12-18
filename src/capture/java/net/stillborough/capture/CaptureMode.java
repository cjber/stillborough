package net.stillborough.capture;

import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlantBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.WorldCreator;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.toast.AdvancementToast;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.structure.Structure;
import net.stillborough.StillboroughContent;
import net.stillborough.block.StrongboxBlock;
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
    private static final int SUNSET = 12560;
    private static final int DUSK = 12700;
    private static final Vec3d UNDERGROWTH = new Vec3d(-2505.5, 73, 3423.5);
    private static final Vec3d ACACIA = new Vec3d(2741.5, 63, -4220.5);
    private static final Vec3d STREET = new Vec3d(5253.9, 110, -3690.2);
    /** How far the survivor's body turns from the head to show the Machete; living entities keep it within 50 degrees. */
    private static final int BODY_TURN = 47;

    private static final Site PLAINS = new Site("city_plains", -1093, -983);
    private static final Site TOWN_HALL = new Site("city_plains", -616, -3662);
    private static final Site DESERT = new Site("city_desert", 1656, 2760);
    private static final Site SNOWY = new Site("city_snowy", -1028, 282);
    private static final Site SAVANNA = new Site("city_savanna", 2753, -4296);
    private static final Site SAVANNA_HILL = new Site("city_savanna", -2473, 3352);
    private static final Site JUNGLE = new Site("city_jungle", -1016, -3756);
    private static final Site JUNGLE_STREET = new Site("city_jungle", 5225, -3687);
    private static final Site FOREST = new Site("city_forest", 1032, -2504);
    private static final Site FARM_PLAINS = new Site("farm_plains", 2516, 1585);
    private static final Site FARM_DESERT = new Site("farm_desert", -366, 3780);

    private static final List<Shot> ALL_SHOTS = List.of(
            near("street-dusk", JUNGLE_STREET, new Vec3d(5262, 111.6, -3689.1), new Vec3d(5229.5, 113.6, -3689.5))
                    .at(SUNSET).doing(Action.SURVIVOR),
            orbit("street-plains", PLAINS, "square_well", 300, 13, 6),
            orbit("town-desert", DESERT, "square_", 225, 25, 22),
            orbit("town-snowy", SNOWY, "square_", 90, 27, 20),
            orbit("town-savanna", SAVANNA, "square_", 0, 28, 18),
            orbit("town-jungle", JUNGLE, "square_", 0, 27, 18),
            orbit("undead-dusk", FOREST, "square_", 60, 9, 5.5).at(DUSK).doing(Action.UNDEAD),
            orbit("farm-plains", FARM_PLAINS, "farm/plains/", 60, 28, 19),
            orbit("farm-desert", FARM_DESERT, "farm/desert/", 45, 18, 12),
            inside("rotten-planks", TOWN_HALL, "town_hall", new Vec3d(3.2, 6.7, 10.2), new Vec3d(5.6, 4.6, 5))
                    .doing(Action.FALL),
            inside("town-hall-chest", TOWN_HALL, "town_hall", new Vec3d(6.2, 6.6, 9.6), new Vec3d(5.8, 5.4, 12.5))
                    .doing(Action.LOOT),
            near("machete", SAVANNA_HILL, new Vec3d(-2507, 76.2, 3428.2), new Vec3d(-2504.3, 73.75, 3423.5))
                    .doing(Action.CLEAR),
            near("hatchet", SAVANNA, new Vec3d(2740.6, 65.7, -4215.1), new Vec3d(2740.6, 64.9, -4220.5))
                    .doing(Action.FELL),
            orbit("advancement", SAVANNA, "square_", 180, 13, 6).doing(Action.ADVANCEMENT),
            inside("strongbox-pry-a", TOWN_HALL, "town_hall", new Vec3d(6.5, 2.5, 10.8), new Vec3d(6.5, 1.3, 12.5))
                    .doing(Action.PRY),
            inside("strongbox-pry-b", TOWN_HALL, "town_hall", new Vec3d(5.6, 2.2, 10.6), new Vec3d(5.9, 1.2, 12.5))
                    .doing(Action.PRY),
            inside("strongbox-pry-c", TOWN_HALL, "town_hall", new Vec3d(7.2, 2.3, 10.8), new Vec3d(6.0, 1.3, 12.5))
                    .doing(Action.PRY),
            inside("strongbox-locked-a", TOWN_HALL, "shop", new Vec3d(5.5, 2.1, 6.4), new Vec3d(5.5, 1.2, 8.5)),
            inside("strongbox-locked-b", TOWN_HALL, "shop", new Vec3d(4.6, 2.2, 6.5), new Vec3d(5.5, 1.2, 8.5)),
            inside("strongbox-locked-c", TOWN_HALL, "shop", new Vec3d(6.4, 2.0, 6.5), new Vec3d(5.5, 1.2, 8.5)));

    /** All shots, or only the ones named one per line in run/capture/only.txt while a shot is being staged. */
    private static final List<Shot> SHOTS = chosen();

    private static List<Shot> chosen() {
        Path only = Path.of("only.txt");
        if (!Files.exists(only)) {
            return ALL_SHOTS;
        }
        try {
            List<String> names = Files.readAllLines(only).stream().map(String::strip).filter(n -> !n.isEmpty()).toList();
            return ALL_SHOTS.stream().filter(shot -> names.contains(shot.name())).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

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
                    client.options.getFov().setValue(action.fieldOfView);
                    client.options.getGamma().setValue(action == Action.SURVIVOR ? 0.5 : 1.0);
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
            case CLEAR, LOOT, PRY ->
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
            case SURVIVOR -> {
                client.player.setBodyYaw(scene.bodyYaw() - BODY_TURN);
                server.execute(() -> server.getOverworld()
                        .getEntitiesByClass(MobEntity.class, Box.of(STREET, 96, 48, 96), mob -> !(mob instanceof Monster))
                        .forEach(Entity::discard));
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
            case PRY -> client.world.getBlockState(scene.subject()).get(StrongboxBlock.PRIED);
            case LOOT -> client.currentScreen != null;
            case ADVANCEMENT -> client.getToastManager().getToast(AdvancementToast.class, Toast.TYPE) != null;
            case VIEW, UNDEAD, SURVIVOR -> true;
        };
    }

    /** Finds the shot's place in the world, sets the scene up and moves the player there. */
    private Scene frame(MinecraftServer server, Shot shot) {
        ServerWorld world = server.getOverworld();
        StructureStart start = starts.computeIfAbsent(shot.site(), site -> locate(world, site));
        PoolStructurePiece piece = found(piece(start, shot.piece()), shot.piece());
        Scene framed = switch (shot.action()) {
            case CLEAR -> Scene.of(shot.eye(), shot.look(), UNDERGROWTH, UNDERGROWTH.add(2.2, 0, 0));
            case FELL -> Scene.of(shot.eye(), shot.look(), ACACIA, ACACIA.add(-2.2, 0, 0));
            case SURVIVOR -> Scene.of(shot.eye(), shot.look(), STREET.add(-1.9, 0, 1), STREET);
            case FALL -> Scene.of(local(piece, shot.eye()), local(piece, shot.look()),
                    local(piece, new Vec3d(5.5, 4.5, 4.5)), local(piece, new Vec3d(5.5, 5, 2.5)));
            case LOOT -> Scene.of(local(piece, shot.eye()), local(piece, shot.look()),
                    local(piece, new Vec3d(3.5, 5.5, 12.5)), local(piece, new Vec3d(5.5, 5, 11.5)));
            case PRY -> Scene.of(local(piece, shot.eye()), local(piece, shot.look()),
                    local(piece, new Vec3d(5.5, 1.5, 12.5)), local(piece, shot.eye().subtract(0, 1.62, 0)));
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
            case PRY -> hold(player, StillboroughContent.CROWBAR);
            case UNDEAD -> undead(world, piece, framed.eye());
            case SURVIVOR -> survivor(server, world, player);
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

    /** Dresses the player for the overgrown street, with zombies crossing the sinkhole towards them. */
    private static void survivor(MinecraftServer server, ServerWorld world, ServerPlayerEntity player) {
        for (BlockPos pos : BlockPos.iterate(5233, 109, -3691, 5263, 113, -3687)) {
            if (world.getBlockState(pos).getBlock() instanceof PlantBlock) {
                world.setBlockState(pos, Blocks.AIR.getDefaultState());
            }
        }
        // A vine hanging from the canopy over the road is seen edge on here, as a broken line across the sky.
        for (BlockPos pos : BlockPos.iterate(5234, 112, -3691, 5250, 124, -3690)) {
            if (world.getBlockState(pos).isOf(Blocks.VINE)) {
                world.setBlockState(pos, Blocks.AIR.getDefaultState());
            }
        }
        hold(player, StillboroughContent.MACHETE);
        run(server, "item replace entity @a armor.chest with minecraft:leather_chestplate[dyed_color=8006178]",
                "item replace entity @a armor.legs with minecraft:leather_leggings[dyed_color=3883850]",
                "item replace entity @a armor.feet with minecraft:leather_boots[dyed_color=2761504]");
        for (Vec3d spot : List.of(new Vec3d(5248.6, 110, -3688.3), new Vec3d(5242.5, 110, -3689.6), new Vec3d(5241, 110, -3688.4))) {
            pose(world, EntityType.ZOMBIE, spot, yaw(STREET.subtract(spot)));
        }
    }

    /** The town's own night spawns, standing in the square and turned towards the camera. */
    private static void undead(ServerWorld world, PoolStructurePiece square, Vec3d eye) {
        List<EntityType<? extends MobEntity>> types = List.of(EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SKELETON,
                EntityType.ZOMBIE_VILLAGER, EntityType.ZOMBIE);
        double[][] spots = {{5.5, 4.5}, {11.5, 6.5}, {3.5, 9.5}, {9.5, 12.5}, {13.5, 11.5}};
        for (int i = 0; i < spots.length; i++) {
            Vec3d spot = local(square, new Vec3d(spots[i][0], 1, spots[i][1]));
            pose(world, types.get(i), spot, yaw(eye.subtract(spot)) + (i - 2) * 18);
        }
    }

    private static void pose(ServerWorld world, EntityType<? extends MobEntity> type, Vec3d spot, float yaw) {
        MobEntity mob = type.spawn(world, BlockPos.ofFloored(spot), SpawnReason.COMMAND);
        mob.refreshPositionAndAngles(spot.x, spot.y, spot.z, yaw, 0);
        mob.setHeadYaw(yaw);
        mob.setBodyYaw(yaw);
        mob.setAiDisabled(true);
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

    /** A camera in the open country by a town; eye and look are points in the world. */
    private static Shot near(String name, Site site, Vec3d eye, Vec3d look) {
        return new Shot(name, site, "square_", eye, look, MORNING, Action.VIEW);
    }

    private enum Stage { TITLE, CREATING, LOADING, SETUP, NEXT_SHOT, FRAMING, RENDERING, ACTING, FINISHING, DONE }

    /** What happens in a shot, whether the player is in it, how many ticks later to take it, and the field of view. */
    private enum Action {
        VIEW(false, 0, 70),
        UNDEAD(false, 0, 70),
        SURVIVOR(true, 20, 34),
        CLEAR(true, 12, 45),
        FELL(true, 5, 50),
        FALL(true, 4, 70),
        LOOT(false, 10, 70),
        PRY(false, 16, 70),
        ADVANCEMENT(false, 25, 70);

        private final boolean showsPlayer;
        private final int delay;
        private final int fieldOfView;

        Action(boolean showsPlayer, int delay, int fieldOfView) {
            this.showsPlayer = showsPlayer;
            this.delay = delay;
            this.fieldOfView = fieldOfView;
        }

        private boolean usesTool() {
            return this == CLEAR || this == FELL || this == PRY;
        }

        private boolean playsAsSurvivor() {
            return showsPlayer || this == LOOT || this == PRY;
        }
    }

    /** A town or farm to photograph: its structure and a spot near its centre in the fixed seed's world. */
    private record Site(String structure, int x, int z) {
    }

    /** A shot to take; eye and look are points in the piece's own template, or in the world by a town. */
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
