package be.moens.schemer.mining;

import dev.twilite.client.config.Config;
import dev.twilite.client.config.annotation.component.CheckBox;
import dev.twilite.client.config.annotation.component.ComboBox;
import lombok.Getter;

@Getter
public class MiningConfig extends Config {
  @ComboBox(
      key = "location",
      label = "Location",
      tooltip = "What to mine and where.",
      type = Location.class)
  private Location location = Location.BARRONITE;

  @CheckBox(key = "drop", label = "Drop", tooltip = "Enable to drop ores.")
  private boolean drop = false;

  @CheckBox(key = "threeTick", label = "3-tick", tooltip = "Enable to use 3-tick mining method.")
  private boolean threeTick = true;

  @CheckBox(key = "superheat", label = "Superheat", tooltip = "Enable superheat ores while mining.")
  private boolean superheat = false;

  @CheckBox(
      key = "humidify",
      label = "Humidify",
      tooltip = "Enable casting humidify to replenish waterskins.")
  private boolean humidify = true;

  @Override
  public boolean shown(String key) {
    if (key.equals("threeTick")) {
      return location.isThreeTickSupported();
    } else if (key.equals("superheat")) {
      return location.isSuperheatSupported();
    } else if (key.equals("humidify")) {
      return location.isHumidifySupported();
    }

    return true;
  }
}
