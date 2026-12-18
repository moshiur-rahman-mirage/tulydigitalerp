package com.moshiur.tulydigital;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Guards the modular-monolith boundaries. Fails when a module
 * depends on another module's internal packages, or when modules form a cycle.
 */
class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(TulyDigitalBackend.class);

    @Test
    void modulesRespectTheirBoundaries() {
        modules.verify();
    }

    @Test
    void writeModuleDocumentation() {
        // Writes PlantUML/C4 diagrams and module canvases to build/spring-modulith-docs
        new Documenter(modules)
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml()
                .writeModuleCanvases();
    }
}
