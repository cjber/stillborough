package net.stillborough.capture;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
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
  private static final String SEED =
      System.getProperty("stillborough.capture.seed", "stillborough");
  private static final int SITE_RADIUS_CHUNKS = 8;
  private static final int LOADED_CHUNKS = 12;
  private static final int MIN_RENDER_TICKS = 200;
  private static final int MAX_RENDER_TICKS = 2400;
  private static final int MAX_ARRIVAL_TICKS = 6000;
  // Opening a chest that holds a farm map searches the world for a farm, which stalls the server.
  private static final int MAX_ACTION_TICKS = 2400;
  private static final int SWING_TICKS = 2;
  private static final int MORNING = 2000;
  private static final int SUNSET = 12560;
  private static final int DUSK = 12700;
  private static final Vec3 UNDERGROWTH = new Vec3(-2505.5, 73, 3423.5);
  private static final Vec3 ACACIA = new Vec3(2741.5, 63, -4220.5);
  private static final Vec3 STREET = new Vec3(5222.9, 111, -3690.7);

  /**
   * How far the survivor's body turns from the head to show the Machete; living entities keep it
   * within 50 degrees.
   */
  private static final int BODY_TURN = 47;

  private static final Site PLAINS = new Site("city_plains", -1093, -983);
  private static final Site TOWN_HALL = new Site("city_plains", -1576, -1767);
  private static final Site DESERT = new Site("city_desert", 1656, 2760);
  private static final Site SNOWY = new Site("city_snowy", -1028, 282);
  private static final Site SAVANNA = new Site("city_savanna", 2753, -4296);
  private static final Site SAVANNA_HILL = new Site("city_savanna", -2473, 3352);
  private static final Site JUNGLE = new Site("city_jungle", -1016, -3756);
  private static final Site JUNGLE_STREET = new Site("city_jungle", 5225, -3687);
  private static final Site FOREST = new Site("city_forest", 1032, -2504);
  private static final Site FARM_DESERT = new Site("farm_desert", -366, 3780);
  private static final Site FARM_PLAINS = new Site("farm_plains", 2516, 1585);

  private static final List<Shot> ALL_SHOTS =
      List.of(
          near(
                  "street-dusk",
                  JUNGLE_STREET,
                  new Vec3(5231, 112.8, -3689.5),
                  new Vec3(5198.5, 114.8, -3689.9))
              .at(SUNSET)
              .doing(Action.SURVIVOR),
          orbit("street-plains", PLAINS, "square_well", 300, 13, 6),
          orbit("town-desert", DESERT, "square_", 225, 25, 22),
          orbit("town-snowy", SNOWY, "square_", 90, 27, 20),
          orbit("town-savanna", SAVANNA, "square_", 0, 28, 18),
          orbit("town-jungle", JUNGLE, "square_", 0, 27, 18),
          orbit("undead-dusk", FOREST, "square_", 60, 9, 5.5).at(DUSK).doing(Action.UNDEAD),
          orbit("farm-plains", FARM_PLAINS, "farm/plains/", 60, 28, 19),
          orbit("farm-desert", FARM_DESERT, "farm/desert/", 45, 18, 12),
          inside(
                  "rotten-planks",
                  TOWN_HALL,
                  "town_hall",
                  new Vec3(3.2, 6.7, 10.2),
                  new Vec3(5.6, 4.6, 5))
              .doing(Action.FALL),
          inside(
                  "town-hall-chest",
                  TOWN_HALL,
                  "town_hall",
                  new Vec3(6.2, 6.6, 9.6),
                  new Vec3(5.8, 5.4, 12.5))
              .doing(Action.LOOT),
          near(
                  "machete",
                  SAVANNA_HILL,
                  new Vec3(-2507, 76.2, 3428.2),
                  new Vec3(-2504.3, 73.75, 3423.5))
              .doing(Action.CLEAR),
          near("hatchet", SAVANNA, new Vec3(2740.6, 65.7, -4215.1), new Vec3(2740.6, 64.9, -4220.5))
              .doing(Action.FELL),
          orbit("advancement", SAVANNA, "square_", 180, 13, 6).doing(Action.ADVANCEMENT),
          inside(
                  "strongbox-pry",
                  TOWN_HALL,
                  "town_hall",
                  new Vec3(6.5, 2.5, 10.8),
                  new Vec3(6.5, 1.3, 12.5))
              .doing(Action.PRY),
          inside(
              "strongbox-locked",
              TOWN_HALL,
              "/shop",
              new Vec3(5.5, 2.1, 6.4),
              new Vec3(5.5, 1.2, 8.5)));

  private static final List<Shot> SHOTS = selectShots(ALL_SHOTS, captureOnly());

  private static String captureOnly() {
    String only = System.getenv("CAPTURE_ONLY");
    if (only != null && !only.isEmpty()) {
      return only;
    }
    return System.getProperty("stillborough.capture.only", "");
  }

  private static List<Shot> selectShots(List<Shot> shots, String only) {
    List<String> selected = CaptureShots.select(only, shots.stream().map(Shot::name).toList());
    return shots.stream().filter(shot -> selected.contains(shot.name())).toList();
  }

  private static volatile @Nullable Scene scene;

  private final Map<Site, StructureStart> starts = new HashMap<>();
  private Stage stage = Stage.TITLE;
  private int ticks;
  private int actedAt;
  private int waited;
  private int shot;
  private boolean frameDrawn;
  private CompletableFuture<Scene> framing;

  @Override
  public void onInitializeClient() {
    ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    WorldRenderEvents.END.register(context -> frameDrawn = true);
  }

  /** The scene the camera is held on, or null before the first one. */
  public static @Nullable Scene scene() {
    return scene;
  }

  private void tick(Minecraft client) {
    ticks++;
    switch (stage) {
      case TITLE -> {
        if (client.screen instanceof TitleScreen) {
          CreateWorldScreen.openFresh(client, client.screen);
          advance(Stage.CREATING);
        }
      }
      case CREATING -> {
        if (client.screen instanceof CreateWorldScreen screen) {
          WorldCreationUiState creator = screen.getUiState();
          creator.setName("capture");
          creator.setSeed(SEED);
          creator.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
          creator.setAllowCommands(true);
          pressCreate(screen);
          advance(Stage.LOADING);
        }
      }
      case LOADING -> {
        if (client.level != null
            && client.player != null
            && client.getSingleplayerServer() != null) {
          advance(Stage.SETUP);
        }
      }
      case SETUP -> {
        if (ticks >= 40) {
          MinecraftServer server = client.getSingleplayerServer();
          server.execute(() ->
              run(
                  server,
                  "gamemode spectator @a",
                  "gamerule doDaylightCycle false",
                  "weather clear 1000000",
                  "gamerule doWeatherCycle false",
                  "gamerule doMobSpawning false",
                  "gamerule announceAdvancements false",
                  "gamerule randomTickSpeed 0"));
          advance(Stage.NEXT_SHOT);
        }
      }
      case NEXT_SHOT -> {
        if (shot >= SHOTS.size()) {
          advance(Stage.FINISHING);
          return;
        }
        Shot current = SHOTS.get(shot);
        MinecraftServer server = client.getSingleplayerServer();
        framing = CompletableFuture.supplyAsync(() -> frame(server, current), server);
        advance(Stage.FRAMING);
      }
      case FRAMING -> {
        if (framing.isDone()) {
          Action action = SHOTS.get(shot).action();
          scene = framing.join();
          client.options.fov().set(action.fieldOfView);
          client.options.gamma().set(action == Action.SURVIVOR ? 0.5 : 1.0);
          client.options.hideGui = action != Action.ADVANCEMENT;
          client.options.setCameraType(
              action.showsPlayer ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
          advance(Stage.RENDERING);
        }
      }
      case RENDERING -> {
        boolean arrived = client.player.position().distanceTo(scene.stand()) < 8;
        if (!arrived || !surroundingsLoaded(client)) {
          ticks = 0;
          // A stand that moved into a drop or a wall would otherwise hold the run for ever.
          if (++waited >= MAX_ARRIVAL_TICKS) {
            throw new IllegalStateException(SHOTS.get(shot).name() + ": never reached the stand");
          }
        }
        if (ticks >= MIN_RENDER_TICKS && viewRendered(client) || ticks >= MAX_RENDER_TICKS) {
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
          throw new IllegalStateException(
              SHOTS.get(shot).name() + ": " + action + " never happened");
        }
        if (actedAt >= 0 && ticks == actedAt + action.delay - SWING_TICKS && action.usesTool()) {
          client.player.swing(InteractionHand.MAIN_HAND);
        }
        boolean due = actedAt >= 0 && ticks >= actedAt + action.delay;
        if (action == Action.FALL && actedAt >= 0) {
          // The survivor is held where the fall has got to, so a slow redraw cannot drop them out
          // of the frame.
          if (ticks == actedAt + action.delay) {
            client.player.setNoGravity(true);
            client.player.setDeltaMovement(Vec3.ZERO);
          }
          // Only a frame drawn after the next tick, which settles the old position that frames are
          // interpolated from, shows the held pose.
          if (ticks <= actedAt + action.delay + 1) {
            frameDrawn = false;
          }
          due &= frameDrawn;
        }
        if (due && viewRendered(client)) {
          String name = SHOTS.get(shot).name() + ".png";
          Screenshot.grab(
              client.gameDirectory,
              name,
              client.getMainRenderTarget(),
              message -> LOGGER.info("{}: {}", name, message.getString()));
          client.setScreen(null);
          client.player.setNoGravity(false);
          shot++;
          advance(Stage.NEXT_SHOT);
        }
      }
      case FINISHING -> {
        if (ticks >= 60) {
          LOGGER.info("Capture finished");
          advance(Stage.DONE);
          client.stop();
        }
      }
      case DONE -> {}
      default -> throw new IllegalStateException("unknown stage " + stage);
    }
  }

  private void advance(Stage next) {
    stage = next;
    ticks = 0;
    waited = 0;
  }

  private static void pressCreate(CreateWorldScreen screen) {
    for (var child : screen.children()) {
      if (child instanceof Button button
          && button.getMessage().getContents() instanceof TranslatableContents text
          && text.getKey().equals("selectWorld.create")) {
        button.onPress();
        return;
      }
    }
    throw new IllegalStateException("no Create New World button on the create world screen");
  }

  private static void run(MinecraftServer server, String... commands) {
    for (String command : commands) {
      server
          .getCommands()
          .performPrefixedCommand(
              server.createCommandSourceStack().withSuppressedOutput(), command);
    }
  }

  /** Plays the shot's action with the real item, block or screen. */
  private static void act(Minecraft client, Action action, Scene scene) {
    MinecraftServer server = client.getSingleplayerServer();
    switch (action) {
      case CLEAR, LOOT, PRY ->
          client.gameMode.useItemOn(
              client.player,
              InteractionHand.MAIN_HAND,
              new BlockHitResult(
                  scene.subject().getCenter(), Direction.UP, scene.subject(), false));
      case FELL -> server.execute(() -> player(server).gameMode.destroyBlock(scene.subject()));
      case FALL ->
          server.execute(() -> {
            Vec3 boards = Vec3.atBottomCenterOf(scene.subject().above());
            player(server)
                .teleportTo(server.overworld(), boards.x, boards.y, boards.z, scene.bodyYaw(), 25);
          });
      case ADVANCEMENT -> {
        client.getToasts().clear();
        server.execute(
            () -> run(server, "advancement revoke @a only stillborough:adventure/empty_streets"));
      }
      case SURVIVOR -> {
        client.player.setYBodyRot(scene.bodyYaw() - BODY_TURN);
        server.execute(() ->
            server
                .overworld()
                .getEntitiesOfClass(
                    Mob.class, AABB.ofSize(STREET, 96, 48, 96), mob -> !(mob instanceof Enemy))
                .forEach(Entity::discard));
      }
      case VIEW, UNDEAD -> {}
      default -> throw new IllegalStateException("unknown action " + action);
    }
  }

  /**
   * The subject's section is drawn and none are queued. An empty queue alone is also true just
   * after a long teleport, before the renderer has queued anything, which photographs a blank sky.
   */
  private static boolean viewRendered(Minecraft client) {
    return client.levelRenderer.isSectionCompiled(scene.subject())
        && client.levelRenderer.hasRenderedAllSections();
  }

  /** Every chunk in reach is a received full chunk; ClientLevel.hasChunk always returns true. */
  private static boolean surroundingsLoaded(Minecraft client) {
    ChunkPos centre = client.player.chunkPosition();
    return ChunkPos.rangeClosed(centre, LOADED_CHUNKS)
        .allMatch(pos ->
            client.level.getChunkSource().getChunk(pos.x, pos.z, ChunkStatus.FULL, false) != null);
  }

  private static boolean happened(Minecraft client, Action action, Scene scene) {
    return switch (action) {
      case CLEAR, FELL, FALL -> client.level.getBlockState(scene.subject()).isAir();
      case PRY -> client.level.getBlockState(scene.subject()).getValue(StrongboxBlock.PRIED);
      case LOOT -> client.screen != null;
      case ADVANCEMENT ->
          client.getToasts().getToast(AdvancementToast.class, Toast.NO_TOKEN) != null;
      case VIEW, UNDEAD, SURVIVOR -> true;
    };
  }

  /** Finds the shot's place in the world, sets the scene up and moves the player there. */
  private Scene frame(MinecraftServer server, Shot shot) {
    ServerLevel world = server.overworld();
    StructureStart start = starts.computeIfAbsent(shot.site(), site -> locate(world, site));
    PoolElementStructurePiece piece = found(piece(start, shot.piece()), shot.piece());
    Scene framed =
        switch (shot.action()) {
          case CLEAR -> Scene.of(shot.eye(), shot.look(), UNDERGROWTH, UNDERGROWTH.add(2.2, 0, 0));
          case FELL -> Scene.of(shot.eye(), shot.look(), ACACIA, ACACIA.add(-2.2, 0, 0));
          case SURVIVOR -> Scene.of(shot.eye(), shot.look(), STREET.add(-1.9, 0, 1), STREET);
          case FALL ->
              Scene.of(
                  local(piece, shot.eye()),
                  local(piece, shot.look()),
                  local(piece, new Vec3(5.5, 4.5, 4.5)),
                  local(piece, new Vec3(5.5, 5, 2.5)));
          case LOOT ->
              Scene.of(
                  local(piece, shot.eye()),
                  local(piece, shot.look()),
                  local(piece, new Vec3(3.5, 5.5, 12.5)),
                  local(piece, new Vec3(5.5, 5, 11.5)));
          case PRY ->
              Scene.of(
                  local(piece, shot.eye()),
                  local(piece, shot.look()),
                  local(piece, new Vec3(5.5, 1.5, 12.5)),
                  local(piece, shot.eye().subtract(0, 1.62, 0)));
          case ADVANCEMENT ->
              Scene.of(
                  local(piece, shot.eye()),
                  local(piece, shot.look()),
                  local(piece, shot.look()),
                  local(piece, new Vec3(3.5, 2, 8.5)));
          case VIEW, UNDEAD -> {
            Vec3 eye = local(piece, shot.eye());
            Vec3 look = local(piece, shot.look());
            yield Scene.of(eye, look, look, eye);
          }
        };
    run(
        server,
        "time set " + shot.time(),
        "clear @a",
        "kill @e[type=#minecraft:undead]",
        "kill @e[type=item]");
    ServerPlayer player = player(server);
    player.setGameMode(shot.action().playsAsSurvivor() ? GameType.SURVIVAL : GameType.SPECTATOR);
    Vec3 stand = framed.stand();
    player.teleportTo(world, stand.x, stand.y, stand.z, framed.bodyYaw(), 15);
    switch (shot.action()) {
      case CLEAR -> hold(player, StillboroughContent.MACHETE.get());
      case FELL -> hold(player, StillboroughContent.HATCHET.get());
      case PRY -> hold(player, StillboroughContent.CROWBAR.get());
      case UNDEAD -> undead(world, piece, framed.eye());
      case SURVIVOR -> survivor(server, world, player);
      default -> {}
    }
    LOGGER.info(
        "{}: eye {}, look {} {}, box {}",
        shot.name(),
        framed.eye(),
        framed.yaw(),
        framed.pitch(),
        start.getBoundingBox());
    return framed;
  }

  private static ServerPlayer player(MinecraftServer server) {
    return server.getPlayerList().getPlayers().getFirst();
  }

  private static void hold(ServerPlayer player, Item item) {
    player.getInventory().selected = 0;
    player.getInventory().setItem(0, new ItemStack(item));
  }

  /**
   * Dresses the player for the overgrown street, with zombies crossing the sinkhole towards them.
   */
  private static void survivor(MinecraftServer server, ServerLevel world, ServerPlayer player) {
    for (BlockPos pos : BlockPos.betweenClosed(5203, 109, -3692, 5232, 114, -3688)) {
      if (world.getBlockState(pos).getBlock() instanceof BushBlock) {
        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      }
    }
    // A vine hanging from the canopy over the road is seen edge on here, as a broken line across
    // the sky.
    for (BlockPos pos : BlockPos.betweenClosed(5203, 113, -3692, 5219, 125, -3691)) {
      if (world.getBlockState(pos).is(Blocks.VINE)) {
        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      }
    }
    hold(player, StillboroughContent.MACHETE.get());
    run(
        server,
        "item replace entity @a armor.chest with minecraft:leather_chestplate[dyed_color=8006178]",
        "item replace entity @a armor.legs with minecraft:leather_leggings[dyed_color=3883850]",
        "item replace entity @a armor.feet with minecraft:leather_boots[dyed_color=2761504]");
    for (Vec3 spot :
        List.of(
            new Vec3(5217.6, 111, -3688.9),
            new Vec3(5214.5, 111, -3690.6),
            new Vec3(5213, 111, -3688.4))) {
      pose(world, EntityType.ZOMBIE, spot, yaw(STREET.subtract(spot)));
    }
  }

  /** The town's own night spawns, standing in the square and turned towards the camera. */
  private static void undead(ServerLevel world, PoolElementStructurePiece square, Vec3 eye) {
    List<EntityType<? extends Mob>> types =
        List.of(
            EntityType.ZOMBIE,
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.ZOMBIE_VILLAGER,
            EntityType.ZOMBIE);
    double[][] spots = {{5.5, 4.5}, {11.5, 6.5}, {3.5, 9.5}, {9.5, 12.5}, {13.5, 11.5}};
    for (int i = 0; i < spots.length; i++) {
      Vec3 spot = local(square, new Vec3(spots[i][0], 1, spots[i][1]));
      pose(world, types.get(i), spot, yaw(eye.subtract(spot)) + (i - 2) * 18);
    }
  }

  private static void pose(
      ServerLevel world, EntityType<? extends Mob> type, Vec3 spot, float yaw) {
    Mob mob = type.spawn(world, BlockPos.containing(spot), MobSpawnType.COMMAND);
    mob.moveTo(spot.x, spot.y, spot.z, yaw, 0);
    mob.setYHeadRot(yaw);
    mob.setYBodyRot(yaw);
    mob.setNoAi(true);
  }

  private static <T> T found(@Nullable T value, String what) {
    if (value == null) {
      throw new IllegalStateException("no usable " + what + " within reach");
    }
    return value;
  }

  private static @Nullable PoolElementStructurePiece piece(StructureStart start, String name) {
    for (StructurePiece piece : start.getPieces()) {
      if (piece instanceof PoolElementStructurePiece placed
          && placed.getElement().toString().contains(name)) {
        return placed;
      }
    }
    return null;
  }

  /** A point in a piece's template, turned and moved to where the world generator placed it. */
  private static Vec3 local(PoolElementStructurePiece piece, Vec3 point) {
    return StructureTemplate.transform(point, Mirror.NONE, piece.getRotation(), BlockPos.ZERO)
        .add(Vec3.atLowerCornerOf(piece.getPosition()));
  }

  private static StructureStart locate(ServerLevel world, Site site) {
    Holder<Structure> structure =
        world
            .registryAccess()
            .registryOrThrow(Registries.STRUCTURE)
            .getHolder(ResourceLocation.fromNamespaceAndPath("stillborough", site.structure()))
            .orElseThrow();
    Pair<BlockPos, Holder<Structure>> nearest =
        found(
            world
                .getChunkSource()
                .getGenerator()
                .findNearestMapStructure(
                    world,
                    HolderSet.direct(structure),
                    new BlockPos(site.x(), 0, site.z()),
                    SITE_RADIUS_CHUNKS,
                    false),
            site.toString());
    ChunkPos chunk = new ChunkPos(nearest.getFirst());
    return world
        .getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS, true)
        .getStartForStructure(structure.value());
  }

  private static float yaw(Vec3 direction) {
    return (float) Math.toDegrees(Mth.atan2(-direction.x, direction.z));
  }

  /** A camera outside, turned around a point in a piece's centre. */
  private static Shot orbit(
      String name, Site site, String piece, double angle, double distance, double height) {
    Vec3 look = new Vec3(8.5, 2, 8.5);
    double turn = Math.toRadians(angle);
    Vec3 eye = look.add(Math.sin(turn) * distance, height - look.y, Math.cos(turn) * distance);
    return new Shot(name, site, piece, eye, look, MORNING, Action.VIEW);
  }

  private static Shot inside(String name, Site site, String piece, Vec3 eye, Vec3 look) {
    return new Shot(name, site, piece, eye, look, MORNING, Action.VIEW);
  }

  /** A camera in the open country by a town; eye and look are points in the world. */
  private static Shot near(String name, Site site, Vec3 eye, Vec3 look) {
    return new Shot(name, site, "square_", eye, look, MORNING, Action.VIEW);
  }

  private enum Stage {
    TITLE,
    CREATING,
    LOADING,
    SETUP,
    NEXT_SHOT,
    FRAMING,
    RENDERING,
    ACTING,
    FINISHING,
    DONE
  }

  /**
   * What happens in a shot, whether the player is in it, how many ticks later to take it, and the
   * field of view.
   */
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

  /**
   * A town or farm to photograph: its structure and a spot near its centre in the fixed seed's
   * world.
   */
  private record Site(String structure, int x, int z) {}

  /**
   * A shot to take; eye and look are points in the piece's own template, or in the world by a town.
   */
  private record Shot(
      String name, Site site, String piece, Vec3 eye, Vec3 look, int time, Action action) {
    Shot at(int newTime) {
      return new Shot(name, site, piece, eye, look, newTime, action);
    }

    Shot doing(Action newAction) {
      return new Shot(name, site, piece, eye, look, time, newAction);
    }
  }

  /** A shot placed in the world: the camera, the block it is about and where the player stands. */
  public record Scene(
      Vec3 eye, float yaw, float pitch, BlockPos subject, Vec3 stand, float bodyYaw) {
    static Scene of(Vec3 eye, Vec3 look, Vec3 subject, Vec3 stand) {
      Vec3 aim = look.subtract(eye);
      return new Scene(
          eye,
          CaptureMode.yaw(aim),
          (float) Math.toDegrees(-Mth.atan2(aim.y, aim.horizontalDistance())),
          BlockPos.containing(subject),
          stand,
          CaptureMode.yaw(subject.subtract(stand)));
    }
  }
}
