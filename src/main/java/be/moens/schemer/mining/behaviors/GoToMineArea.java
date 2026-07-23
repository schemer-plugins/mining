package be.moens.schemer.mining.behaviors;

import be.moens.schemer.mining.Location;
import be.moens.schemer.mining.MiningPlugin;
import dev.twilite.client.plugins.Behavior;
import dev.twilite.client.plugins.BehaviorResult;
import dev.twilite.game.facade.Avatar;
import dev.twilite.game.facade.Equipment;
import dev.twilite.game.facade.Inventory;
import dev.twilite.game.navigation.Navigation;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class GoToMineArea {
  private final MiningPlugin plugin;

  public Behavior behavior() {
    return Behavior.sequence(
        Behavior.condition(this::shouldGoToMineArea),
        Behavior.action("Go to mine area", this::goToMineArea));
  }

  private boolean shouldGoToMineArea() {
    if (Inventory.full()) {
      return false;
    }

    if (plugin.getLocation().isThreeTickSupported() && plugin.getConfig().isThreeTick()) {
      return !Avatar.coord().equals(plugin.getLocation().getMiningCoord())
          && !plugin.isArrivedAtStart();
    }

    return Avatar.distanceTo(plugin.getLocation().getMiningCoord()) > 15 && !Inventory.full();
  }

  private BehaviorResult goToMineArea() {
    if (Navigation.runEnergy() >= 20) {
      Navigation.toggleRun(true);
    }

    if (plugin.getLocation() == Location.IRON_MONASTERY) {
      if (teleportWithCloak()) {
        return BehaviorResult.wait(3);
      }
    }

    Navigation.step(plugin.getLocation().getMiningCoord());
    return BehaviorResult.success();
  }

  private boolean teleportWithCloak() {
    if (Avatar.regionId() == 10290) {
      return false;
    }

    return Equipment.items().option("kandarin monastery").stream()
        .map(
            item -> {
              item.interact("kandarin monastery");
              return true;
            })
        .findFirst()
        .orElse(false);
  }
}
