package io.quarkus.workshop.superheroes.fight;

import java.util.HashMap;
import java.util.Map;

/**
 * Adds deterministic fight outcomes to the integration-test timeout overrides.
 */
public class FightResourceITProfile extends ShorterTimeoutsProfile {

  @Override
  public Map<String, String> getConfigOverrides() {
    var configOverrides = new HashMap<>(super.getConfigOverrides());
    configOverrides.put("fight.hero.adjust-bound", "1");
    configOverrides.put("fight.villain.adjust-bound", "1");
    return configOverrides;
  }
}