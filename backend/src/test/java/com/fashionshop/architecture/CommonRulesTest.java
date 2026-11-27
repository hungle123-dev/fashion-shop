package com.fashionshop.architecture;

import static com.fashionshop.architecture.ContextLayout.PACKAGE_INFO;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Luật 7 (SRS 12 mục 3.1): {@code common} là nền, không biết module nghiệp vụ; {@code common.domain} là Java thuần. */
@AnalyzeClasses(packages = "com.fashionshop", importOptions = ImportOption.DoNotIncludeTests.class)
class CommonRulesTest {

    @ArchTest
    static final ArchRule ARCH_04_common_khong_dung_module_nghiep_vu = noClasses()
            .that()
            .resideInAPackage("com.fashionshop.common..")
            .should()
            .dependOnClassesThat(
                    resideInAPackage("com.fashionshop..").and(not(resideInAPackage("com.fashionshop.common.."))));

    @ArchTest
    static final ArchRule ARCH_19_common_domain_la_java_thuan = classes()
            .that()
            .resideInAPackage("com.fashionshop.common.domain..")
            .and(not(PACKAGE_INFO))
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "org.jspecify..", "com.fashionshop.common.domain..");

    @ArchTest
    static final ArchRule ARCH_19_khoi_con_cua_common_khong_vong =
            slices().matching("com.fashionshop.common.(*)..").should().beFreeOfCycles();
}
