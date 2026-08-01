package be.moens.schemer.mining;

import be.moens.schemer.mining.behaviors.*;
import be.moens.schemer.utils.api.trackers.Activity;
import be.moens.schemer.utils.api.trackers.Trackers;
import com.google.inject.Inject;
import com.google.inject.Provider;
import dev.twilite.client.eventbus.Subscribe;
import dev.twilite.client.events.ServerTickEvent;
import dev.twilite.client.plugins.Behavior;
import dev.twilite.client.plugins.BehaviorPlugin;
import dev.twilite.client.plugins.PluginDescriptor;
import dev.twilite.game.Game;
import dev.twilite.game.common.Clockwork;
import dev.twilite.game.facade.Avatar;
import dev.twilite.game.facade.Inventory;
import dev.twilite.game.facade.Tab;
import dev.twilite.game.facade.Tabs;
import dev.twilite.game.id.ItemId;
import dev.twilite.game.id.VarbitId;
import lombok.Getter;
import org.slf4j.Logger;

@PluginDescriptor(
    name = "Tette Mining",
    version = "1.1.0",
    description = "Diggy, diggy hole.",
    tags = {"tette", "mining", "3 tick"},
    config = MiningConfig.class,
    overlay = MiningOverlay.class,
    enabledByDefault = false)
public class MiningPlugin extends BehaviorPlugin {
  public static final Activity CRUSHING_BARRONITE = new Activity("Crushing Barronite");

  @Getter private final MiningConfig config;
  private final Provider<MiningOverlay> overlay;
  private Banking bankingBehavior;
  private Mine mineBehavior;
  private int waitForInventoryTabTick;
  @Getter private boolean arrivedAtStart;

  @Inject
  public MiningPlugin(MiningConfig config, Provider<MiningOverlay> overlay) {
    this.config = config;
    this.overlay = overlay;
  }

  public Logger getLogger() {
    return log;
  }

  @Override
  public void startUp() {
    try {
      super.startUp();
    } catch (Exception ignored) {
    }

    Trackers.initialize(eventBus(), log);

    overlay.get().reset();
    overlay.get().setClock(Clockwork.open());
    bankingBehavior = new Banking(this);
    mineBehavior = new Mine(this);
    eventBus().register(bankingBehavior);
    eventBus().register(mineBehavior);
    Trackers.getInventoryTracker().register(mineBehavior);
    Trackers.getInventoryTracker().register(overlay.get());
  }

  @Override
  public void shutDown() {
    eventBus().unregister(bankingBehavior);
    eventBus().unregister(mineBehavior);
    Trackers.getInventoryTracker().unregister(mineBehavior);
    Trackers.getInventoryTracker().unregister(overlay.get());
    Trackers.cleanUp();

    try {
      super.startUp();
    } catch (Exception ignored) {
    }
  }

  @Override
  protected Behavior behavior() {
    return Behavior.selector(
        new Superheat(this).behavior(),
        bankingBehavior.behavior(),
        new CrushBarronite(this).behavior(),
        new GoToMineArea(this).behavior(),
        mineBehavior.behavior());
  }

  @Subscribe(priority = 2)
  private void onServerTick(ServerTickEvent event) {
    if (!Tabs.active(Tab.INVENTORY) && Game.tick() > waitForInventoryTabTick) {
      waitForInventoryTabTick = Game.tick() + 20;
      Tabs.open(Tab.INVENTORY);
    }

    overlay.get().update(currentBehavior());

    if (config.getLocation() == Location.COAL_MISCELLANIA
        && Game.varbit(VarbitId.MISC_APPROVAL) == 127) {
      log.info("Reached maximum approval. Stopping plugin.");
      controller().disable();
    }

    if (Trackers.getActivityTracker().isCurrentActivity(CRUSHING_BARRONITE)
        && !Inventory.contains(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT)) {
      Trackers.getActivityTracker().changeActivity(Activity.IDLE);
    }

    if (Avatar.coord().equals(getLocation().getMiningCoord())) {
      arrivedAtStart = true;
    } else if (arrivedAtStart && Inventory.full()) {
      arrivedAtStart = false;
    }
  }

  public Location getLocation() {
    return config.getLocation();
  }
}
