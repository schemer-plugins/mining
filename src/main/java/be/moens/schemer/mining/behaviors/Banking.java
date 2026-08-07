package be.moens.schemer.mining.behaviors;

import be.moens.schemer.mining.Location;
import be.moens.schemer.mining.MiningPlugin;
import dev.twilite.client.config.ConfigEvent;
import dev.twilite.client.eventbus.Subscribe;
import dev.twilite.client.plugins.Behavior;
import dev.twilite.client.plugins.BehaviorResult;
import dev.twilite.game.Game;
import dev.twilite.game.common.Coord;
import dev.twilite.game.common.Text;
import dev.twilite.game.facade.Avatar;
import dev.twilite.game.facade.Bank;
import dev.twilite.game.facade.BankLocation;
import dev.twilite.game.facade.Inventory;
import dev.twilite.game.id.ItemId;
import dev.twilite.game.navigation.Collision;
import dev.twilite.game.navigation.Navigation;
import dev.twilite.game.trait.InteractableUnit;
import dev.twilite.game.wrapper.Npc;
import dev.twilite.game.wrapper.SceneObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Banking {
  private final MiningPlugin plugin;
  private String[] ignoreDepositItems = new String[] {"pickaxe", "barronite shards", "hammer"};

  public Banking(MiningPlugin plugin) {
    this.plugin = plugin;

    buildIgnoreDepositItemsArray();
  }

  private void buildIgnoreDepositItemsArray() {
    List<String> ignoreDepositItemsList = new ArrayList<>();
    ignoreDepositItemsList.add("pickaxe");
    ignoreDepositItemsList.add("barronite shards");
    ignoreDepositItemsList.add("hammer");

    if (plugin.getConfig().isThreeTick()) {
      ignoreDepositItemsList.add("pestle and mortar");
      ignoreDepositItemsList.add("swamp tar");
      ignoreDepositItemsList.add("guam leaf");
      ignoreDepositItemsList.add("marrentill");
      ignoreDepositItemsList.add("tarromin");
      ignoreDepositItemsList.add("harralander");
      ignoreDepositItemsList.add("irit leaf");
      ignoreDepositItemsList.add("knife");
      ignoreDepositItemsList.add("teak logs");
    }

    if (plugin.getConfig().isSuperheat()) {
      ignoreDepositItemsList.add("nature rune");
      ignoreDepositItemsList.add("fire rune");
    }

    ignoreDepositItems = ignoreDepositItemsList.toArray(new String[0]);
  }

  @Subscribe
  private void onConfig(ConfigEvent event) {
    if (event.key().equals("threeTick") || event.key().equals("superheat")) {
      buildIgnoreDepositItemsArray();
    }
  }

  public Behavior behavior() {
    return Behavior.sequence(
        Behavior.condition(this::hasBankLocation),
        Behavior.condition(this::shouldBank),
        Behavior.selector(
            Behavior.sequence(
                Behavior.condition(Bank::showing), Behavior.action("Deposit", this::deposit)),
            Behavior.selector(
                Behavior.sequence(
                    Behavior.condition(this::hasFinishedSuperheating),
                    Behavior.condition(this::canOpenBank),
                    Behavior.condition(() -> !Bank.showing()),
                    Behavior.action("Open bank", this::openBank)),
                Behavior.action("Go to bank", this::goToBank))));
  }

  private boolean hasBankLocation() {
    return plugin.getLocation().getBankLocation() != null
        || plugin.getLocation().getBankCoordFallback() != null;
  }

  private boolean shouldBank() {
    if (plugin.getLocation() == Location.BARRONITE) {
      return !Inventory.contains(ItemId.CAMDOZAAL_BARRONITE_DEPOSIT)
          && !plugin.getLocation().getMiningArea().contains(Avatar.coord())
          && Inventory.contains(
              ItemId.UNCUT_SAPPHIRE,
              ItemId.UNCUT_EMERALD,
              ItemId.UNCUT_RUBY,
              ItemId.UNCUT_DIAMOND,
              ItemId.UNCUT_DRAGONSTONE,
              ItemId.CAMDOZAAL_RELIC_1,
              ItemId.CAMDOZAAL_RELIC_2,
              ItemId.CAMDOZAAL_RELIC_3,
              ItemId.CAMDOZAAL_RELIC_4,
              ItemId.CAMDOZAAL_RELIC_5);
    }

    // this covers an edge case where we rum out of nature runes while walking to the bank and
    // superheating
    if (plugin.getLocation().isSuperheatSupported()
        && plugin.getConfig().isSuperheat()
        && Inventory.emptySlots() == 1
        && !Inventory.contains(ItemId.NATURERUNE)
        && canOpenBank()) {
      return true;
    }

    return Inventory.full();
  }

  private Optional<Npc> getNpc() {
    return Game.npcs()
        .named(BankLocation.NPC_NAMES::contains)
        .filter(Collision::reachable)
        .nearest();
  }

  private Optional<SceneObject> getObject() {
    return Game.objects()
        .named(
            name -> {
              for (String objectName : BankLocation.OBJECT_NAMES) {
                if (name.contains(Text.standardise(objectName))) {
                  return true;
                }
              }
              return false;
            })
        .filter(Collision::reachable)
        .nearest();
  }

  private boolean hasFinishedSuperheating() {
    if (!plugin.getLocation().isSuperheatSupported()
        || !plugin.getConfig().isSuperheat()
        || !Inventory.contains(ItemId.NATURERUNE)) {
      return true;
    }

    return !Inventory.contains(plugin.getLocation().getOreId());
  }

  private boolean canOpenBank() {
    return getObject().isPresent() || getNpc().isPresent();
  }

  private BehaviorResult goToBank() {
    if (Navigation.runEnergy() < 90) {
      Navigation.toggleRun(false);
    }

    Coord bankCoord;

    if (plugin.getLocation().getBankLocation() == null
        || !plugin.getLocation().getBankLocation().unlocked()) {
      bankCoord = plugin.getLocation().getBankCoordFallback();
    } else {
      bankCoord = plugin.getLocation().getBankLocation().coord();
    }

    Navigation.step(bankCoord);
    return BehaviorResult.running();
  }

  private String getAction(InteractableUnit unit) {
    for (String option : BankLocation.OBJECT_OPTIONS) {
      if (unit.option(option)) {
        return option;
      }
    }

    for (String option : BankLocation.NPC_OPTIONS) {
      if (unit.option(option)) {
        return option;
      }
    }

    return "";
  }

  private BehaviorResult openBank() {
    if (plugin.getLocation().getBankLocation() == null
        || !plugin.getLocation().getBankLocation().unlocked()) {
      Optional<SceneObject> object = getObject();
      if (object.isPresent()) {
        String action = getAction(object.get());
        Game.interactionScope()
            .object(objects -> object, plugin.getLocation().getBankCoordFallback(), action);
      }

      Optional<Npc> npc = getNpc();
      if (npc.isPresent()) {
        String action = getAction(npc.get());
        Game.interactionScope()
            .npc(npcs -> npc, plugin.getLocation().getBankCoordFallback(), action);
      }
    } else {
      plugin.getLocation().getBankLocation().interactLoaded();
    }

    return BehaviorResult.waitUntil(Bank::showing, 5);
  }

  private BehaviorResult deposit() {
    Bank.depositAll(
        items ->
            items.filter(
                item -> {
                  String name = Text.standardise(item.name());

                  for (String ignore : ignoreDepositItems) {
                    if (name.contains(ignore)) {
                      return false;
                    }
                  }

                  return true;
                }));
    return BehaviorResult.wait(1);
  }
}
