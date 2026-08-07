package be.moens.schemer.mining;

import be.moens.schemer.utils.api.trackers.InventoryEvent;
import dev.twilite.client.eventbus.Subscribe;
import dev.twilite.client.ui.OverlayBinding;
import dev.twilite.client.ui.overlay.OverlayPanel;
import dev.twilite.client.ui.overlay.OverlayStats;
import dev.twilite.client.ui.overlay.OverlayTab;
import dev.twilite.client.ui.overlay.OverlayText;
import dev.twilite.game.common.Clockwork;
import dev.twilite.game.common.Text;
import dev.twilite.game.facade.Stat;
import dev.twilite.game.id.ItemId;
import java.util.function.Supplier;

@OverlayPanel(title = "Tette Mining", x = 12, y = 170, accent = 0xfffe019a)
@OverlayStats({Stat.MINING, Stat.MAGIC})
public class MiningOverlay implements OverlayBinding {
  private final Clockwork clock = Clockwork.open();

  private int barroniteShards;
  private int barroniteDeposit;
  private int volcanicAsh;
  private int ironOre;

  private int opals;
  private int jades;
  private int redTopazes;
  private int sapphires;
  private int emeralds;
  private int rubies;
  private int diamonds;

  @OverlayText(label = "Runtime")
  private Supplier<String> runtime = clock::ageText;

  @OverlayText(label = "Current")
  private String currentBehavior;

  @OverlayText(label = "Barronite shards", rate = true)
  private Supplier<Integer> barroniteShardsProvider =
      () -> barroniteShards == 0 ? null : barroniteShards;

  @OverlayText(label = "Barronite deposits", rate = true)
  private Supplier<Integer> barroniteDepositProvider =
      () -> barroniteDeposit == 0 ? null : barroniteDeposit;

  @OverlayText(label = "Volcanic ash", rate = true)
  private Supplier<Integer> volcanicAshProvider = () -> volcanicAsh == 0 ? null : volcanicAsh;

  @OverlayText(label = "Iron ore", rate = true)
  private Supplier<Integer> ironOreProvider = () -> ironOre == 0 ? null : ironOre;

  @OverlayTab("Gems")
  @OverlayText(label = "Opals")
  private Supplier<Integer> opalsProvider = () -> opals == 0 ? null : opals;

  @OverlayTab("Gems")
  @OverlayText(label = "Jades")
  private Supplier<Integer> jadesProvider = () -> jades == 0 ? null : jades;

  @OverlayTab("Gems")
  @OverlayText(label = "Red topazes")
  private Supplier<Integer> redTopazesProvider = () -> redTopazes == 0 ? null : redTopazes;

  @OverlayTab("Gems")
  @OverlayText(label = "Sapphires")
  private Supplier<Integer> sapphiresProvider = () -> sapphires == 0 ? null : sapphires;

  @OverlayTab("Gems")
  @OverlayText(label = "Emeralds")
  private Supplier<Integer> emeraldsProvider = () -> emeralds == 0 ? null : emeralds;

  @OverlayTab("Gems")
  @OverlayText(label = "Rubies")
  private Supplier<Integer> rubiesProvider = () -> rubies == 0 ? null : rubies;

  @OverlayTab("Gems")
  @OverlayText(label = "Diamonds")
  private Supplier<Integer> diamondsProvider = () -> diamonds == 0 ? null : diamonds;

  public void update(String currentBehavior) {
    if (!Text.blank(currentBehavior)) {
      this.currentBehavior = currentBehavior;
    }
  }

  @Subscribe
  public void onInventory(InventoryEvent event) {
    if (event.type() == InventoryEvent.Type.ADDED) {
      switch (event.id()) {
        case ItemId.CAMDOZAAL_BARRONITE_SHARD -> barroniteShards += event.amount();
        case ItemId.CAMDOZAAL_BARRONITE_DEPOSIT -> barroniteDeposit++;
        case ItemId.FOSSIL_VOLCANIC_ASH -> volcanicAsh += event.amount();
        case ItemId.IRON_ORE -> ironOre++;
        case ItemId.UNCUT_SAPPHIRE -> sapphires++;
        case ItemId.UNCUT_EMERALD -> emeralds++;
        case ItemId.UNCUT_RUBY -> rubies++;
        case ItemId.UNCUT_DIAMOND -> diamonds++;
        case ItemId.UNCUT_OPAL -> opals++;
        case ItemId.UNCUT_JADE -> jades++;
        case ItemId.UNCUT_RED_TOPAZ -> redTopazes++;
      }
    }
  }

  public void reset() {
    barroniteShards = 0;
    barroniteDeposit = 0;
    volcanicAsh = 0;
    ironOre = 0;
    opals = 0;
    jades = 0;
    redTopazes = 0;
    sapphires = 0;
    emeralds = 0;
    rubies = 0;
    diamonds = 0;
  }
}
