package edu.sumdu.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.*;

import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

class ArchitectureTest {
    private static final JavaClasses app = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests()).importPackages("edu.sumdu");

    @Test void webUsesPorts() {
        noClasses().that().resideInAPackage("..web..").should().dependOnClassesThat()
                .resideInAPackage("..persistence..").check(app);
    }

    @Test void independentCore() {
        noClasses().that().resideInAPackage("..core..").should().dependOnClassesThat()
                .resideInAnyPackage("java.sql..", "javax.sql..", "jakarta.servlet..",
                        "javax.servlet..", "..persistence..", "..web..").check(app);
    }

    @Test void controllersInWeb() {
        classes().that().haveSimpleNameEndingWith("Controller")
                .or().haveSimpleNameEndingWith("Servlet").should().resideInAPackage("..web..").check(app);
    }

    @Test void repositoriesInPersistence() {
        classes().that().haveSimpleNameEndingWith("Repository").or().haveSimpleNameEndingWith("Dao")
                .or().haveSimpleNameEndingWith("DAO").or().implement(edu.sumdu.core.CatalogRepositoryPort.class)
                .or().implement(edu.sumdu.core.CommentRepositoryPort.class)
                .should().resideInAPackage("..persistence..").check(app);
    }

    @Test void publicConstructors() {
        constructors().that().areDeclaredInClassesThat().resideInAPackage("..core..")
                .should().bePublic().check(app);
    }
}
