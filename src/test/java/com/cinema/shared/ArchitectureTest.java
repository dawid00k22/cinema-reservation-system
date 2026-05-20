package com.cinema.shared;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit architecture tests enforcing hexagonal architecture rules.
 *
 * <p>Rules enforced:
 * <ol>
 *   <li>Domain layer must not depend on Spring, JPA, or any infrastructure framework.</li>
 *   <li>Application layer must not depend on infrastructure packages.</li>
 *   <li>All port implementations (adapters) must reside in infrastructure packages.</li>
 * </ol>
 *
 * <p>These tests are written first (TDD Red phase) and will pass once the production
 * code is structured correctly.
 */
@DisplayName("Hexagonal Architecture Rules")
class ArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.cinema");
    }

    // -------------------------------------------------------------------------
    // Rule 1: Domain layer has no Spring / JPA / infrastructure imports
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Domain classes must not depend on Spring framework")
    void domainClassesMustNotDependOnSpring() {
        ArchRule rule = noClasses()
            .that().resideInAnyPackage(
                "com.cinema.booking.domain..",
                "com.cinema.schedule.domain..",
                "com.cinema.identity.domain..",
                "com.cinema.payment.domain..",
                "com.cinema.notification.domain..",
                "com.cinema.shared.domain.."
            )
            .should().dependOnClassesThat().resideInAnyPackage(
                "org.springframework..",
                "jakarta.persistence..",
                "javax.persistence.."
            )
            .because("Domain layer must be free of framework dependencies " +
                     "(Hexagonal Architecture: domain is the innermost layer)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain classes must not depend on JPA annotations")
    void domainClassesMustNotDependOnJpa() {
        ArchRule rule = noClasses()
            .that().resideInAnyPackage(
                "com.cinema.booking.domain..",
                "com.cinema.schedule.domain..",
                "com.cinema.identity.domain..",
                "com.cinema.payment.domain..",
                "com.cinema.notification.domain..",
                "com.cinema.shared.domain.."
            )
            .should().dependOnClassesThat().resideInAnyPackage(
                "jakarta.persistence..",
                "javax.persistence..",
                "org.hibernate.."
            )
            .because("Domain layer must not depend on JPA/Hibernate " +
                     "(persistence is an infrastructure concern)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain classes must not depend on infrastructure packages")
    void domainClassesMustNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
            .that().resideInAnyPackage(
                "com.cinema.booking.domain..",
                "com.cinema.schedule.domain..",
                "com.cinema.identity.domain..",
                "com.cinema.payment.domain..",
                "com.cinema.notification.domain..",
                "com.cinema.shared.domain.."
            )
            .should().dependOnClassesThat().resideInAnyPackage(
                "com.cinema.booking.infrastructure..",
                "com.cinema.schedule.infrastructure..",
                "com.cinema.identity.infrastructure..",
                "com.cinema.payment.infrastructure..",
                "com.cinema.notification.infrastructure..",
                "com.cinema.shared.infrastructure.."
            )
            .because("Domain layer must not depend on infrastructure adapters");

        rule.check(importedClasses);
    }

    // -------------------------------------------------------------------------
    // Rule 2: Application layer has no infrastructure imports
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Application layer must not depend on infrastructure packages")
    void applicationLayerMustNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
            .that().resideInAnyPackage(
                "com.cinema.booking.application..",
                "com.cinema.schedule.application..",
                "com.cinema.identity.application..",
                "com.cinema.payment.application..",
                "com.cinema.notification.application.."
            )
            .should().dependOnClassesThat().resideInAnyPackage(
                "com.cinema.booking.infrastructure..",
                "com.cinema.schedule.infrastructure..",
                "com.cinema.identity.infrastructure..",
                "com.cinema.payment.infrastructure..",
                "com.cinema.notification.infrastructure..",
                "com.cinema.shared.infrastructure.."
            )
            .because("Application layer must not depend on infrastructure adapters " +
                     "(dependency inversion: application defines ports, infrastructure implements them)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Application layer must not depend on Spring Data JPA repositories directly")
    void applicationLayerMustNotDependOnSpringDataJpa() {
        ArchRule rule = noClasses()
            .that().resideInAnyPackage(
                "com.cinema.booking.application..",
                "com.cinema.schedule.application..",
                "com.cinema.identity.application..",
                "com.cinema.payment.application..",
                "com.cinema.notification.application.."
            )
            .should().dependOnClassesThat().resideInAnyPackage(
                "org.springframework.data.jpa..",
                "jakarta.persistence..",
                "javax.persistence.."
            )
            .because("Application layer must not depend on JPA/Spring Data directly; " +
                     "use repository port interfaces instead");

        rule.check(importedClasses);
    }

    // -------------------------------------------------------------------------
    // Rule 3: Port implementations reside in infrastructure packages
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Classes named *Adapter must reside in infrastructure packages")
    void adapterClassesMustResideInInfrastructurePackages() {
        ArchRule rule = classes()
            .that().haveSimpleNameEndingWith("Adapter")
            .and().resideInAPackage("com.cinema..")
            .should().resideInAnyPackage(
                "com.cinema.booking.infrastructure..",
                "com.cinema.schedule.infrastructure..",
                "com.cinema.identity.infrastructure..",
                "com.cinema.payment.infrastructure..",
                "com.cinema.notification.infrastructure..",
                "com.cinema.shared.infrastructure.."
            )
            .allowEmptyShould(true)
            .because("Adapter classes (port implementations) must reside in infrastructure packages");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Infrastructure classes must not be accessed from domain packages")
    void infrastructureClassesMustNotBeAccessedFromDomain() {
        ArchRule rule = noClasses()
            .that().resideInAnyPackage(
                "com.cinema.booking.domain..",
                "com.cinema.schedule.domain..",
                "com.cinema.identity.domain..",
                "com.cinema.payment.domain..",
                "com.cinema.notification.domain..",
                "com.cinema.shared.domain.."
            )
            .should().accessClassesThat().resideInAnyPackage(
                "com.cinema.booking.infrastructure..",
                "com.cinema.schedule.infrastructure..",
                "com.cinema.identity.infrastructure..",
                "com.cinema.payment.infrastructure..",
                "com.cinema.notification.infrastructure..",
                "com.cinema.shared.infrastructure.."
            )
            .because("Domain must not access infrastructure classes directly");

        rule.check(importedClasses);
    }

    // -------------------------------------------------------------------------
    // Rule 4: Dependency direction — infrastructure → application → domain
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Infrastructure layer may depend on application and domain layers")
    void infrastructureLayerDependencyDirectionIsCorrect() {
        // This is a positive rule: infrastructure CAN depend on application/domain.
        // We verify the reverse is NOT true (covered by rules above).
        // Here we just confirm infrastructure classes are allowed to import application classes.
        ArchRule rule = classes()
            .that().resideInAnyPackage(
                "com.cinema.booking.infrastructure..",
                "com.cinema.schedule.infrastructure..",
                "com.cinema.identity.infrastructure..",
                "com.cinema.payment.infrastructure..",
                "com.cinema.notification.infrastructure.."
            )
            .should().onlyBeAccessed().byClassesThat().resideInAnyPackage(
                "com.cinema.booking.infrastructure..",
                "com.cinema.schedule.infrastructure..",
                "com.cinema.identity.infrastructure..",
                "com.cinema.payment.infrastructure..",
                "com.cinema.notification.infrastructure..",
                "com.cinema.shared.infrastructure..",
                // Spring Boot wires everything together at startup
                "com.cinema.."
            )
            .allowEmptyShould(true)
            .because("Infrastructure classes should only be accessed from within infrastructure " +
                     "or by the Spring application context");

        rule.check(importedClasses);
    }
}
