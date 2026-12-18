package com.moshiur.tulydigital;

import com.moshiur.tulydigital.audit.service.ChangeLogService;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Controllers only translate HTTP to service calls. Business rules, persistence and change
 * logging belong in the service layer.
 */
class LayeringTests {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.moshiur.tulydigital");

    @Test
    void controllersDoNotUseRepositories() {
        noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .because("controllers go through services")
                .check(CLASSES);
    }

    @Test
    void controllersDoNotRunQueries() {
        noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().areAssignableTo(JdbcTemplate.class)
                .orShould().dependOnClassesThat().areAssignableTo(NamedParameterJdbcTemplate.class)
                .orShould().dependOnClassesThat().areAssignableTo(EntityManager.class)
                .check(CLASSES);
    }

    @Test
    void controllersDoNotWriteTheChangeLog() {
        noClasses().that().resideInAPackage("..web..")
                .should().callMethod(ChangeLogService.class, "logChanges",
                        String.class, String.class, String.class, String.class, Object.class, Object.class)
                .because("recording a change is part of the business operation")
                .check(CLASSES);
    }
}
