package be.moens.schemer.mining.behaviors;

import be.moens.schemer.mining.Location;
import be.moens.schemer.mining.MiningPlugin;
import be.moens.schemer.mining.RockPosition;
import be.moens.schemer.utils.api.game.CoordTette;
import be.moens.schemer.utils.api.trackers.InventoryEvent;
import dev.twilite.client.config.ConfigEvent;
import dev.twilite.client.eventbus.Subscribe;
import dev.twilite.client.events.DoActionEvent;
import dev.twilite.client.events.ServerTickEvent;
import dev.twilite.client.plugins.Behavior;
import dev.twilite.client.plugins.BehaviorResult;
import dev.twilite.game.Game;
import dev.twilite.game.common.Coord;
import dev.twilite.game.facade.Avatar;
import dev.twilite.game.facade.Inventory;
import dev.twilite.game.id.ItemId;
import dev.twilite.game.navigation.Navigation;
import dev.twilite.game.stream.SceneObjectView;
import dev.twilite.game.wrapper.Item;
import dev.twilite.game.wrapper.SceneObject;
import java.util.ArrayDeque;
import java.util.Optional;

public class Mine {
  private final MiningPlugin plugin;
  private ArrayDeque<RockPosition> rockPositions;
  private RockPosition currentRockPosition;
  private RockPosition nextRockPosition;
  private boolean isMining;
  private int lastMineTick;
  private int lastThreeTickAction;

  public Mine(MiningPlugin plugin) {
    this.plugin = plugin;
    resetQueue();
  }

  @Subscribe
  private void onConfig(ConfigEvent event) {
    if (event.key().equals("location")) {
      resetQueue();
    }
  }

  @Subscribe
  private void onDoActionEvent(DoActionEvent event) {
    for (int id : plugin.getLocation().getRockIds()) {
      if (event.id() == id) {
        isMining = true;
        lastMineTick = Game.tick();
        return;
      }
    }
  }

  @Subscribe(priority = 1)
  private void onServerTick(ServerTickEvent event) {
    if (isMining && Avatar.animating()) {
      lastMineTick = Game.tick();
    }
  }

  @Subscribe
  public void onInventory(InventoryEvent event) {
    if (Inventory.full()
        && plugin.getLocation() != Location.VOLCANIC_ASH
        && rockPositions != null) {
      resetQueue();
    }
  }

  public Behavior behavior() {
    return Behavior.sequence(
        dropBehavior(),
        Behavior.action(this::checkStillMining),
        Behavior.condition(this::shouldMine),
        Behavior.selector(
            Behavior.condition(this::shouldSkipGetRockPosition),
            Behavior.action(
                () -> {
                  currentRockPosition = getRockPosition(Game.objects());
                  return BehaviorResult.success();
                })),
        Behavior.selector(
            Behavior.sequence(
                Behavior.condition(this::shouldThreeTick),
                Behavior.action(this::doThreeTickAction),
                Behavior.action(this::walkToInteractFrom)),
            Behavior.sequence(
                Behavior.condition(
                    () -> getRockFromCurrentRockPosition(Game.objects()).isPresent()),
                Behavior.action("Mine", this::mine)),
            Behavior.sequence(
                Behavior.condition(this::shouldGoToNext),
                Behavior.action("Go to next", this::goToNext))));
  }

  private boolean shouldThreeTick() {
    return plugin.getLocation().isThreeTickSupported()
        && plugin.getConfig().isThreeTick()
        && plugin.isArrivedAtStart()
        && Game.tick() - lastThreeTickAction >= 3;
  }

  private BehaviorResult doThreeTickAction() {
    int herbId =
        Inventory.item(
                ItemId.GUAM_LEAF,
                ItemId.MARENTILL,
                ItemId.TARROMIN,
                ItemId.HARRALANDER,
                ItemId.IRIT_LEAF)
            .map(Item::id)
            .orElse(0);

    if (herbId != 0
        && Inventory.contains(ItemId.SWAMP_TAR)
        && Inventory.contains(ItemId.PESTLE_AND_MORTAR)) {
      Game.interactionScope().useItemOnItem(ItemId.SWAMP_TAR, herbId);
    } else if (Inventory.contains(ItemId.KNIFE) && Inventory.contains(ItemId.TEAK_LOGS)) {
      Game.interactionScope().useItemOnItem(ItemId.KNIFE, ItemId.TEAK_LOGS);
    } else {
      plugin
          .getLogger()
          .warn(
              "3-tick option is enabled but no supported 3-tick items were found. Cannot 3-tick mine.");
      return BehaviorResult.failure();
    }

    lastThreeTickAction = Game.tick();
    return BehaviorResult.success();
  }

  private BehaviorResult walkToInteractFrom() {
    Game.localWorld().ifPresent(world -> world.directWalk(currentRockPosition.interactFrom()));
    return BehaviorResult.success();
  }

  private BehaviorResult checkStillMining() {
    if (isMining && Game.tick() - lastMineTick < 20) {
      if (getRockFromCurrentRockPosition(Game.objects()).isEmpty()) {
        isMining = false;
        return BehaviorResult.success();
      }

      return BehaviorResult.failure();
    }

    isMining = false;
    return BehaviorResult.success();
  }

  private boolean shouldMine() {
    return !Inventory.full()
        || (plugin.getLocation() == Location.VOLCANIC_ASH
            && Inventory.contains(Location.VOLCANIC_ASH.getOreId()));
  }

  private Optional<SceneObject> getRockFromCurrentRockPosition(SceneObjectView objects) {
    if (currentRockPosition == null || currentRockPosition.rock() == null) {
      return Optional.empty();
    }

    return objects
        .id(plugin.getLocation().getRockIds())
        .filter(rock -> rock.coord().equals(currentRockPosition.rock()))
        .first();
  }

  private boolean shouldSkipGetRockPosition() {
    if (currentRockPosition == null) {
      return false;
    }

    return getRockFromCurrentRockPosition(Game.objects()).isPresent();
  }

  private RockPosition getRockPosition(SceneObjectView objects) {
    if (rockPositions == null || rockPositions.isEmpty()) {
      return objects
          .id(plugin.getLocation().getRockIds())
          .within(plugin.getLocation().getMiningArea())
          .nearest()
          .map(rock -> new RockPosition(rock.coord(), null))
          .orElse(null);
    } else {
      // return the first rockPosition with an available rock in queue, iterate the queue once
      for (int i = 0; i < rockPositions.size(); i++) {
        RockPosition rockPosition = rockPositions.poll();
        rockPositions.add(rockPosition);

        SceneObject rock =
            objects
                .id(plugin.getLocation().getRockIds())
                .filter(r -> r.coord().equals(rockPosition.rock()))
                .first()
                .orElse(null);

        if (rock != null) {
          nextRockPosition =
              rockPositions.peek() == null
                  ? plugin.getLocation().getRockPositions().peekFirst()
                  : rockPositions.peek();
          return rockPosition;
        }
      }

      return null;
    }
  }

  private BehaviorResult mine() {
    Navigation.toggleRun(true);

    Coord fallback =
        currentRockPosition.interactFrom() == null
            ? plugin.getLocation().getMiningCoord()
            : currentRockPosition.interactFrom();

    Game.interactionScope().object(this::getRockFromCurrentRockPosition, fallback, "mine", true);
    return BehaviorResult.success();
  }

  private boolean shouldGoToNext() {
    return currentRockPosition == null
        && nextRockPosition != null
        && !CoordTette.isAtOrMovingTo(nextRockPosition.interactFrom());
  }

  private BehaviorResult goToNext() {
    Game.localWorld().ifPresent(world -> world.directWalk(nextRockPosition.interactFrom()));
    return BehaviorResult.success();
  }

  private Behavior dropBehavior() {
    return Behavior.selector(
        Behavior.sequence(
            Behavior.condition(() -> plugin.getConfig().isDrop()),
            Behavior.condition(
                () ->
                    !plugin.getConfig().isThreeTick()
                        || !plugin.getLocation().isThreeTickSupported()),
            Behavior.condition(this::shouldDrop),
            Behavior.action("Drop", this::drop)),
        Behavior.condition(() -> true));
  }

  private boolean shouldDrop() {
    if (plugin.getLocation() == Location.VOLCANIC_ASH) {
      return Inventory.full() && Inventory.contains(ItemId.SODA_ASH);
    }

    return Inventory.contains(plugin.getLocation().getOreId());
  }

  private BehaviorResult drop() {
    if (plugin.getLocation() == Location.VOLCANIC_ASH) {
      Inventory.item(ItemId.SODA_ASH).ifPresent(sodaAsh -> sodaAsh.interact("drop"));
    } else {
      Inventory.items().id(plugin.getLocation().getOreId()).forEach(ore -> ore.interact("drop"));
    }

    lastMineTick = 0;

    return BehaviorResult.success();
  }

  private void resetQueue() {
    rockPositions = new ArrayDeque<>();
    rockPositions.addAll(plugin.getLocation().getRockPositions());
    currentRockPosition = null;
  }
}
