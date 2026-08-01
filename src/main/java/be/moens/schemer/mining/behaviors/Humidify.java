package be.moens.schemer.mining.behaviors;

import be.moens.schemer.mining.MiningPlugin;
import dev.twilite.client.plugins.Behavior;
import dev.twilite.client.plugins.BehaviorResult;
import dev.twilite.game.Game;
import dev.twilite.game.facade.Inventory;
import dev.twilite.game.facade.Magic;
import dev.twilite.game.facade.Spell;
import dev.twilite.game.id.ItemId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Humidify {
  private final MiningPlugin plugin;
  private int lastCastTick;

  public Behavior behavior() {
    return Behavior.sequence(
        Behavior.condition(this::isEnabled),
        Behavior.condition(this::canCast),
        Behavior.condition(this::shouldReplenishWaterskins),
        Behavior.action(this::cast));
  }

  private boolean isEnabled() {
    return plugin.getLocation().isHumidifySupported() && plugin.getConfig().isHumidify();
  }

  private boolean canCast() {
    return Magic.castable(Spell.Lunar.HUMIDIFY) && Game.tick() - lastCastTick > 5;
  }

  private boolean shouldReplenishWaterskins() {
    return Inventory.contains(ItemId.WATER_SKIN0)
        && !Inventory.contains(
            ItemId.WATER_SKIN1, ItemId.WATER_SKIN2, ItemId.WATER_SKIN3, ItemId.WATER_SKIN4);
  }

  private BehaviorResult cast() {
    Magic.cast(Spell.Lunar.HUMIDIFY);
    lastCastTick = Game.tick();
    return BehaviorResult.success();
  }
}
