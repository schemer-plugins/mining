package be.moens.schemer.mining;

import dev.twilite.game.common.Coord;
import dev.twilite.game.common.Rect;
import dev.twilite.game.facade.BankLocation;
import dev.twilite.game.id.ItemId;
import dev.twilite.game.id.ObjectId;
import java.util.ArrayDeque;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Location {
  BARRONITE(
      "Barronite - Ruins of Camdozaal",
      new Coord(2935, 5807, 0),
      new Rect(new Coord(2931, 5806), 11, 11),
      null,
      new Coord(2977, 5798, 0),
      new int[] {ObjectId.CAMDOZAALROCK1, ObjectId.CAMDOZAALROCK2},
      ItemId.CAMDOZAAL_BARRONITE_DEPOSIT,
      new ArrayDeque<>() {
        {
          add(new RockPosition(new Coord(2936, 5806, 0), new Coord(2936, 5807, 0)));
          add(new RockPosition(new Coord(2937, 5806, 0), new Coord(2937, 5807, 0)));
          add(new RockPosition(new Coord(2941, 5809, 0), new Coord(2940, 5809, 0)));
          add(new RockPosition(new Coord(2941, 5810, 0), new Coord(2940, 5810, 0)));
        }
      },
      false,
      false,
      false),
  IRON_MONASTERY(
      "Iron - Ardougne Monastery",
      new Coord(2605, 3236, 0),
      new Rect(new Coord(2602, 3233), 4, 5),
      BankLocation.ARDOUGNE_SOUTH,
      null,
      new int[] {
        ObjectId.IRONROCK1, ObjectId.IRONROCK2, ObjectId.PRIF_MINE_IRONROCK1, ObjectId.GIM_IRONROCK
      },
      ItemId.IRON_ORE,
      new ArrayDeque<>() {
        {
          add(new RockPosition(new Coord(2605, 3237, 0), new Coord(2604, 3237, 0)));
          add(new RockPosition(new Coord(2602, 3236, 0), new Coord(2603, 3236, 0)));
          add(new RockPosition(new Coord(2602, 3234, 0), new Coord(2603, 3234, 0)));
          add(new RockPosition(new Coord(2602, 3233, 0), new Coord(2603, 3233, 0)));
          add(new RockPosition(new Coord(2605, 3233, 0), new Coord(2604, 3233, 0)));
          add(new RockPosition(new Coord(2605, 3235, 0), new Coord(2604, 3235, 0)));
        }
      },
      true,
      true,
      false),
  COAL_MISCELLANIA(
      "Coal - Miscellania",
      new Coord(2528, 3894, 0),
      new Rect(new Coord(2527, 3894), 3, 2),
      null,
      null,
      new int[] {ObjectId.COALROCK1, ObjectId.COALROCK2},
      0,
      new ArrayDeque<>() {
        {
          add(new RockPosition(new Coord(2527, 3894, 0), new Coord(2528, 3894, 0)));
          add(new RockPosition(new Coord(2528, 3895, 0), new Coord(2528, 3894, 0)));
          add(new RockPosition(new Coord(2529, 3894, 0), new Coord(2528, 3894, 0)));
        }
      },
      false,
      false,
      false),
  VOLCANIC_ASH(
      "Volcanic ash - Fossil Island",
      new Coord(3794, 3772, 0),
      new Rect(new Coord(3781, 3767), 20, 8),
      null,
      null,
      new int[] {ObjectId.FOSSIL_ASHPILE},
      ItemId.FOSSIL_VOLCANIC_ASH,
      new ArrayDeque<>() {
        {
          add(new RockPosition(new Coord(3794, 3773, 0), new Coord(3794, 3772, 0)));
          add(new RockPosition(new Coord(3800, 3767, 0), new Coord(3800, 3768, 0)));
          add(new RockPosition(new Coord(3789, 3769, 0), new Coord(3789, 3770, 0)));
          add(new RockPosition(new Coord(3781, 3774, 0), new Coord(3782, 3774, 0)));
        }
      },
      false,
      false,
      false),
  ;

  private final String name;
  private final Coord miningCoord;
  private final Rect miningArea;
  private final BankLocation bankLocation;
  private final Coord bankCoordFallback;
  private final int[] rockIds;
  private final int oreId;
  private final ArrayDeque<RockPosition> rockPositions;
  private final boolean threeTickSupported;
  private final boolean superheatSupported;
  private final boolean humidifySupported;

  public Coord getMiningCoord() {
    if (miningCoord == null && miningArea != null) {
      return miningArea.center();
    }

    return miningCoord;
  }

  @Override
  public String toString() {
    return name;
  }
}
