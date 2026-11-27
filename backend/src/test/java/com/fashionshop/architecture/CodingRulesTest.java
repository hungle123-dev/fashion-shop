package com.fashionshop.architecture;

import static com.fashionshop.architecture.ContextLayout.condition;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.jspecify.annotations.NullMarked;

/** Quy ước Java chung (SRS 12 mục 11), áp cho cả {@code common}. */
@AnalyzeClasses(packages = "com.fashionshop", importOptions = ImportOption.DoNotIncludeTests.class)
class CodingRulesTest {

    private static final String AUTOWIRED = "org.springframework.beans.factory.annotation.Autowired";
    private static final String VALUE = "org.springframework.beans.factory.annotation.Value";
    private static final String INJECT = "jakarta.inject.Inject";

    @ArchTest
    static final ArchRule ARCH_09_khong_inject_vao_truong = noFields()
            .should()
            .beAnnotatedWith(AUTOWIRED)
            .orShould()
            .beAnnotatedWith(VALUE)
            .orShould()
            .beAnnotatedWith(INJECT);

    @ArchTest
    static final ArchRule ARCH_09_khong_inject_qua_setter = noMethods()
            .should()
            .beAnnotatedWith(AUTOWIRED)
            .orShould()
            .beAnnotatedWith(VALUE)
            .orShould()
            .beAnnotatedWith(INJECT);

    /** Service, controller, adapter, listener, job đăng ký bằng annotation, một cách duy nhất (SRS-DEC-16). */
    @ArchTest
    static final ArchRule ARCH_21_khong_dang_ky_service_adapter_bang_bean = noMethods()
            .that()
            .areAnnotatedWith("org.springframework.context.annotation.Bean")
            .should()
            .haveRawReturnType(resideInAnyPackage(
                    "com.fashionshop.(*).(*).application.service",
                    "com.fashionshop.(*).(*).infrastructure.restapi",
                    "com.fashionshop.(*).(*).infrastructure.adapter",
                    "com.fashionshop.(*).(*).infrastructure.event",
                    "com.fashionshop.(*).(*).infrastructure.scheduler"));

    /** {@code @NullMarked} không lan xuống gói con, nên gói nào có class cũng phải tự khai. */
    @ArchTest
    static final ArchRule ARCH_22_moi_goi_co_null_marked = classes()
            .that()
            .resideInAPackage("com.fashionshop..")
            .should(condition("nằm trong gói có @NullMarked trên package-info", (item, events) -> {
                if (!item.getPackage().isAnnotatedWith(NullMarked.class)) {
                    events.add(SimpleConditionEvent.violated(
                            item, "Gói " + item.getPackageName() + " thiếu package-info.java có @NullMarked"));
                }
            }));
}
