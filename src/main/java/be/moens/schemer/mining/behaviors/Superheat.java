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
public class Superheat {
  private final MiningPlugin plugin;
  private int lastCastTick;

  public Behavior behavior() {
    return Behavior.sequence(
        Behavior.condition(this::isSuperheatEnabled),
        Behavior.condition(this::canCast),
        Behavior.condition(() -> Inventory.contains(plugin.getLocation().getOreId())),
        Behavior.condition(this::dontInterfereWithThreeTick),
        Behavior.action("Superheat", this::superheat));
  }

  private boolean isSuperheatEnabled() {
    return plugin.getLocation().isSuperheatSupported() && plugin.getConfig().isSuperheat();
  }

  private boolean canCast() {
    return Magic.castable(Spell.Modern.SUPERHEAT_ITEM) && Game.tick() - lastCastTick > 3;
  }

  private boolean dontInterfereWithThreeTick() {
    if (!plugin.getLocation().isThreeTickSupported() || !plugin.getConfig().isThreeTick()) {
      return true;
    }

    return Inventory.full();
  }

  private BehaviorResult superheat() {
    Game.interactionScope().castSpellOnItem(Spell.Modern.SUPERHEAT_ITEM, ItemId.IRON_ORE);
    lastCastTick = Game.tick();
    return BehaviorResult.success();
  }
}
