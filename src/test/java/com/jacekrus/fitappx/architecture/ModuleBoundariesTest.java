package com.jacekrus.fitappx.architecture;

import com.jacekrus.fitappx.FitappXApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModuleBoundariesTest {
  @Test
  void verifiesModules() {
    var modules = ApplicationModules.of(FitappXApplication.class);
    modules.getModuleByName("notes").orElseThrow();
    modules.getModuleByName("auth").orElseThrow();
    modules.getModuleByName("shared").orElseThrow();
    modules.verify();
  }
}
