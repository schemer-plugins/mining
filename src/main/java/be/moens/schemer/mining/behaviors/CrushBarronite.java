package be.moens.schemer.mining.behaviors;

import be.moens.schemer.mining.Location;
import be.moens.schemer.mining.MiningPlugin;
import dev.twilite.client.plugins.Behavior;
import dev.twilite.client.plugins.BehaviorResult;
import dev.twilite.game.Game;
import dev.twilite.game.common.Coord;
import dev.twilite.game.facade.Avatar;
import dev.twilite.game.facade.Equipment;
import dev.twilite.game.facade.Inventory;
import dev.twilite.game.id.ItemId;
import dev.twilite.game.id.ObjectId;
import dev.twilite.game.navigation.Navigation;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CrushBarronite {
  private final MiningPlugin plugin;
  private final Coord crusherArea = new Coord(2957, 5807, 0);

  public Behavior behavior() {
    return Behavior.sequence(
        Behavior.condition(this::shouldCrushBarronite),
        Behavior.selector(
            Behavior.sequence(
                Behavior.condition(() -> Avatar.distanceTo(crusherArea) > 10),
                Behavior.action(this::goToCrusher)),
            Behavior.sequence(
                Behavior.condition(this::hasHammer),
                Behavior.action("Crush barronite", this::crush)),
            Behavior.action("Take hammer", this::takeHammer)));
  }

  private BehaviorResult goToCrusher() {
    Navigation.step(crusherArea);
    return BehaviorResult.success();
  }

  private BehaviorResult takeHammer() {
    if (Inventory.full()
        && Inventory.item(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT).isPresent()
        && Avatar.distanceTo(crusherArea) < 10) {
      Inventory.item(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT).get().interact("drop");
      return BehaviorResult.wait(1);
    }

    Game.interactionScope().pickUp(ItemId.HAMMER, crusherArea);
    return BehaviorResult.waitUntil(this::hasHammer, 5);
  }

  public boolean hasHammer() {
    return Inventory.contains(ItemId.HAMMER, ItemId.IMCANDO_HAMMER, ItemId.IMCANDO_HAMMER_OFFHAND)
        || Equipment.worn(ItemId.IMCANDO_HAMMER, ItemId.IMCANDO_HAMMER_OFFHAND);
  }

  public boolean shouldCrushBarronite() {
    return plugin.getLocation() == Location.BARRONITE
        && ((Inventory.full() && Inventory.contains(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT))
            || (Inventory.contains(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT)
                && Game.objects().id(ObjectId.CAMDOZAAL_ANVIL).within(10).first().isPresent()));
  }

  private BehaviorResult crush() {
    Game.interactionScope()
        .object(objects -> objects.id(ObjectId.CAMDOZAAL_ANVIL).nearest(), crusherArea, "smith");

    return BehaviorResult.waitUntil(
        () -> !Inventory.contains(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT),
        () -> Avatar.animating() || Avatar.moving(),
        3);
  }
}
