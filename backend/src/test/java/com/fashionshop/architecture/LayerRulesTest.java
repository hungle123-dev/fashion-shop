package com.fashionshop.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Quy tắc tầng trong module (SRS 11 mục 2, SRS 12 mục 13). Quy tắc chưa có class để kiểm vẫn chạy (allowEmptyShould). */
@AnalyzeClasses(packages = "com.fashionshop", importOptions = ImportOption.DoNotIncludeTests.class)
class LayerRulesTest {

    private static final String MODULES = "com.fashionshop.(catalog|inventory|cart|ordering|payment|customer|staff"
            + "|content|settings|notification|audit|location)..";

    private static final String[] MODULE_ROOTS = {
        "com.fashionshop.catalog", "com.fashionshop.inventory", "com.fashionshop.cart",
        "com.fashionshop.ordering", "com.fashionshop.payment", "com.fashionshop.customer",
        "com.fashionshop.staff", "com.fashionshop.content", "com.fashionshop.settings",
        "com.fashionshop.notification", "com.fashionshop.audit", "com.fashionshop.location"
    };

    private static final DescribedPredicate<JavaClass> CRUD_CORE_SERVICE = DescribedPredicate.describe(
            "là ...Service trong ..core..",
            c -> c.getPackageName().endsWith(".core") && c.getSimpleName().endsWith("Service"));

    @ArchTest
    static final ArchRule ARCH_02_domain_khong_dung_framework = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "tools.jackson..", "java.sql..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_03_application_khong_dung_adapter = noClasses()
            .that()
            .resideInAPackage("..application..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..adapter..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_04_platform_khong_dung_module_nghiep_vu = noClasses()
            .that()
            .resideInAPackage("com.fashionshop.platform..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage(MODULES);

    @ArchTest
    static final ArchRule ARCH_08_transactional_dung_cho = methods()
            .that()
            .areAnnotatedWith("org.springframework.transaction.annotation.Transactional")
            .should()
            .beDeclaredInClassesThat()
            .resideInAPackage("..application.service..")
            .orShould()
            .beDeclaredInClassesThat(CRUD_CORE_SERVICE)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_09_khong_inject_vao_truong = fields().should()
            .notBeAnnotatedWith("org.springframework.beans.factory.annotation.Autowired")
            .andShould()
            .notBeAnnotatedWith("org.springframework.beans.factory.annotation.Value")
            .andShould()
            .notBeAnnotatedWith("jakarta.inject.Inject");

    @ArchTest
    static final ArchRule ARCH_11_adapter_va_service_khong_public = classes()
            .that()
            .resideInAnyPackage("..adapter..", "..application.service..")
            .should()
            .notBePublic()
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_12_api_khong_lo_kieu_noi_bo = noClasses()
            .that()
            .resideInAPackage("..api..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..domain..", "..application..", "..adapter..", "..core..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_13_web_khong_goi_port_out = noClasses()
            .that()
            .resideInAPackage("..adapter.in.web..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..application.port.out..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_14_goi_goc_module_chi_co_package_info = noClasses()
            .that()
            .resideInAnyPackage(MODULE_ROOTS)
            .should()
            .haveSimpleNameNotEndingWith("package-info")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_16_controller_dung_tang = classes()
            .that()
            .resideInAPackage(MODULES)
            .and()
            .areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
            .should()
            .resideInAPackage("..adapter.in.web..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_16_scheduler_dung_tang = methods()
            .that()
            .areDeclaredInClassesThat()
            .resideInAPackage(MODULES)
            .and()
            .areAnnotatedWith("org.springframework.scheduling.annotation.Scheduled")
            .should()
            .beDeclaredInClassesThat()
            .resideInAPackage("..adapter.in.scheduler..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_16_listener_dung_tang = methods()
            .that()
            .areDeclaredInClassesThat()
            .resideInAPackage(MODULES)
            .and()
            .areAnnotatedWith("org.springframework.modulith.events.ApplicationModuleListener")
            .should()
            .beDeclaredInClassesThat()
            .resideInAPackage("..adapter.in.event..")
            .allowEmptyShould(true);
}
