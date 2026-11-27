package com.fashionshop.architecture;

import static com.fashionshop.architecture.ContextLayout.IN_CONTEXT;
import static com.fashionshop.architecture.ContextLayout.PACKAGE_INFO;
import static com.fashionshop.architecture.ContextLayout.condition;
import static com.fashionshop.architecture.ContextLayout.isCommonDomain;
import static com.fashionshop.architecture.ContextLayout.isJdkOrJspecify;
import static com.fashionshop.architecture.ContextLayout.locate;
import static com.fashionshop.architecture.ContextLayout.onlyDependOn;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.fashionshop.architecture.ContextLayout.Location;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.dependencies.Slice;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Luật tầng của context (SRS 12 mục 3.1, 13; 11-kiem-thu mục 2). Không áp cho {@code common}. Luật chưa có class để
 * kiểm vẫn xanh nhờ {@code allowEmptyShould(true)} (walking skeleton chưa có context nào).
 */
@AnalyzeClasses(packages = "com.fashionshop", importOptions = ImportOption.DoNotIncludeTests.class)
class LayerRulesTest {

    private static final String DOMAIN = "com.fashionshop.(*).(*).domain..";
    private static final String APPLICATION = "com.fashionshop.(*).(*).application..";

    /** Hậu tố bắt buộc theo gói (bảng ARCH-15, SRS-CODE-07). */
    private static final Map<String, String> SUFFIXES = Map.ofEntries(
            Map.entry("domain.exception", "Exception"),
            Map.entry("application.port.driving", "UseCase"),
            Map.entry("application.port.driven", "Port"),
            Map.entry("infrastructure.restapi", "Controller"),
            Map.entry("infrastructure.restapi.uidto", "Request"),
            Map.entry("infrastructure.restapi.uidto.response", "Response"),
            Map.entry("infrastructure.persistence.entity", "JdbcEntity"),
            Map.entry("infrastructure.persistence.repository", "JdbcRepository"),
            Map.entry("infrastructure.mapper", "Mapper"),
            Map.entry("infrastructure.adapter", "Adapter"),
            Map.entry("infrastructure.event", "EventListener"),
            Map.entry("infrastructure.scheduler", "Job"),
            Map.entry("infrastructure.config", "Properties"));

    private static final String PRE_AUTHORIZE = "org.springframework.security.access.prepost.PreAuthorize";
    private static final String TRANSACTIONAL = "org.springframework.transaction.annotation.Transactional";

    // ---------------------------------------------------------------- phụ thuộc theo tầng

    @ArchTest
    static final ArchRule ARCH_02_domain_chi_dung_jdk_va_common_domain = classes()
            .that()
            .resideInAPackage(DOMAIN)
            .and(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .should(onlyDependOn(
                    "chỉ dùng JDK, org.jspecify, common.domain và domain của chính context",
                    (source, target) -> isJdkOrJspecify(target)
                            || isCommonDomain(target)
                            || sameContextLayer(source, target, "domain")))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_03_application_khong_dung_infrastructure = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .and(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .should(onlyDependOn(
                    "chỉ dùng JDK, org.jspecify, org.slf4j, common.domain, domain và application của chính context,"
                            + " Spring stereotype, transaction, security.access.prepost",
                    (source, target) -> isJdkOrJspecify(target)
                            || isCommonDomain(target)
                            || sameContextLayer(source, target, "domain")
                            || sameContextLayer(source, target, "application")
                            || isInAnyPackageTree(
                                    target.getPackageName(),
                                    "org.slf4j",
                                    "org.springframework.stereotype",
                                    "org.springframework.transaction",
                                    "org.springframework.security.access.prepost")))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_12_chu_ky_use_case_khong_lo_kieu_domain = classes()
            .that()
            .resideInAnyPackage(
                    "com.fashionshop.(*).(*).application.dto", "com.fashionshop.(*).(*).application.port.driving")
            .and(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .should(onlyDependOn(
                    "chỉ dùng JDK, org.jspecify, common.domain và application.dto của chính context",
                    (source, target) -> isJdkOrJspecify(target)
                            || isCommonDomain(target)
                            || target.getPackageName().equals(source.getPackageName())
                            || sameContextLayer(source, target, "application.dto")))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_13_restapi_khong_goi_port_driven = noClasses()
            .that()
            .resideInAPackage("com.fashionshop.(*).(*).infrastructure.restapi..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.fashionshop.(*).(*).application.port.driven..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_17_domain_khong_dung_context_khac = classes()
            .that()
            .resideInAPackage(DOMAIN)
            .and(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .should(onlyDependOn(
                    "không dùng gói nào của context khác",
                    (source, target) -> otherContext(source, target).isEmpty()))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_18_context_khac_chi_qua_driving_dto_event = classes()
            .that(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .should(onlyDependOn(
                    "chỉ từ infrastructure dùng application.port.driving, application.dto, domain.event của context"
                            + " khác",
                    (source, target) -> otherContext(source, target)
                            .map(targetLocation -> locate(source).orElseThrow().inLayer("infrastructure")
                                    && ContextLayout.PUBLIC_LAYERS.contains(targetLocation.layer()))
                            .orElse(true)))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_20_context_khong_phu_thuoc_vong = slices().matching("com.fashionshop.(*).(*)..")
            .that(DescribedPredicate.describe(
                    "không thuộc common", (Slice slice) -> !"common".equals(slice.getNamePart(1))))
            .should()
            .beFreeOfCycles()
            .allowEmptyShould(true);

    // ---------------------------------------------------------------- phân quyền, giao dịch, restore

    @ArchTest
    static final ArchRule ARCH_05_service_quan_tri_co_pre_authorize = classes()
            .that()
            .resideInAPackage("com.fashionshop.(*).(*).application.service")
            .and(IN_CONTEXT)
            .should(condition(
                    "có @PreAuthorize trên mọi phương thức public nếu hiện thực use case mà Admin…Controller dùng",
                    LayerRulesTest::checkAdminServiceSecured))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_08_transactional_tren_class_chi_o_service = noClasses()
            .that(IN_CONTEXT)
            .and()
            .resideOutsideOfPackage("com.fashionshop.(*).(*).application.service")
            .should()
            .beAnnotatedWith(TRANSACTIONAL)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_08_transactional_tren_phuong_thuc_chi_o_service = noMethods()
            .that()
            .areDeclaredInClassesThat(IN_CONTEXT)
            .and()
            .areDeclaredInClassesThat()
            .resideOutsideOfPackage("com.fashionshop.(*).(*).application.service")
            .should()
            .beAnnotatedWith(TRANSACTIONAL)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_10_chi_mapper_goi_restore = noClasses()
            .that()
            .resideOutsideOfPackage("com.fashionshop.(*).(*).infrastructure.mapper")
            .should()
            .callMethodWhere(DescribedPredicate.describe(
                    "restore(…) của domain.model, gọi từ ngoài gói domain.model đó",
                    (JavaMethodCall call) -> call.getName().equals("restore")
                            && locate(call.getTargetOwner())
                                    .map(location -> location.layer().equals("domain.model"))
                                    .orElse(false)
                            && !call.getOriginOwner()
                                    .getPackageName()
                                    .equals(call.getTargetOwner().getPackageName())))
            .allowEmptyShould(true);

    // ---------------------------------------------------------------- cấu trúc gói, tên, phạm vi truy cập

    @ArchTest
    static final ArchRule ARCH_11_service_controller_adapter_listener_job_package_private = classes()
            .that()
            .resideInAnyPackage(
                    "com.fashionshop.(*).(*).application.service",
                    "com.fashionshop.(*).(*).infrastructure.restapi",
                    "com.fashionshop.(*).(*).infrastructure.adapter",
                    "com.fashionshop.(*).(*).infrastructure.event",
                    "com.fashionshop.(*).(*).infrastructure.scheduler")
            .and(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .should()
            .notBePublic()
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_14_goi_goc_module_chi_co_package_info = classes()
            .that()
            .resideInAPackage("com.fashionshop.(*)")
            .and()
            .resideOutsideOfPackage("com.fashionshop.common")
            .should()
            .haveSimpleName("package-info")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_14_context_va_goi_tang_dung_danh_sach = classes()
            .that(IN_CONTEXT)
            .should(condition("nằm trong context có ở SRS-CODE-36 và gói tầng có ở SRS 12 mục 2.3", (item, events) -> {
                Location location = locate(item).orElseThrow();
                boolean knownContext = ContextLayout.CONTEXTS
                        .getOrDefault(location.module(), java.util.Set.of())
                        .contains(location.context());
                if (!knownContext || !ContextLayout.LAYER_PACKAGES.contains(location.layer())) {
                    events.add(SimpleConditionEvent.violated(
                            item, item.getName() + " nằm ở gói không có trong khuôn: " + item.getPackageName()));
                }
            }))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_15_ten_class_dung_hau_to = classes()
            .that(IN_CONTEXT)
            .and(not(PACKAGE_INFO))
            .and()
            .areTopLevelClasses()
            .should(condition("có hậu tố đúng theo gói (SRS-CODE-07)", (item, events) -> {
                String layer = locate(item).orElseThrow().layer();
                String name = item.getSimpleName();
                boolean valid = layer.equals("application.service")
                        ? name.endsWith("Service") || name.endsWith("Views")
                        : !SUFFIXES.containsKey(layer) || name.endsWith(SUFFIXES.get(layer));
                if (!valid) {
                    events.add(SimpleConditionEvent.violated(
                            item, item.getName() + " ở " + layer + " phải có hậu tố " + SUFFIXES.get(layer)));
                }
            }))
            .allowEmptyShould(true);

    // ---------------------------------------------------------------- annotation đúng tầng (SRS-DEC-13)

    @ArchTest
    static final ArchRule ARCH_16_controller_chi_o_restapi = classes()
            .that()
            .areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
            .or()
            .areAnnotatedWith("org.springframework.stereotype.Controller")
            .should()
            .resideInAnyPackage("com.fashionshop.(*).(*).infrastructure.restapi", "com.fashionshop.common.(*).restapi");

    @ArchTest
    static final ArchRule ARCH_16_listener_chi_o_infrastructure_event = methods()
            .that()
            .areAnnotatedWith("org.springframework.modulith.events.ApplicationModuleListener")
            .or()
            .areAnnotatedWith("org.springframework.context.event.EventListener")
            .or()
            .areAnnotatedWith("org.springframework.transaction.event.TransactionalEventListener")
            .should()
            .beDeclaredInClassesThat()
            .resideInAnyPackage("com.fashionshop.(*).(*).infrastructure.event", "com.fashionshop.common..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_16_scheduled_chi_o_infrastructure_scheduler = methods()
            .that()
            .areAnnotatedWith("org.springframework.scheduling.annotation.Scheduled")
            .should()
            .beDeclaredInClassesThat()
            .resideInAnyPackage("com.fashionshop.(*).(*).infrastructure.scheduler", "com.fashionshop.common..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule ARCH_16_configuration_properties_chi_o_infrastructure_config = classes()
            .that()
            .areAnnotatedWith("org.springframework.boot.context.properties.ConfigurationProperties")
            .should()
            .resideInAnyPackage("com.fashionshop.(*).(*).infrastructure.config", "com.fashionshop.common..")
            .allowEmptyShould(true);

    // ---------------------------------------------------------------- tên bean Spring Data

    @ArchTest
    static final ArchRule ARCH_23_ten_jdbc_repository_duy_nhat = classes()
            .that()
            .resideInAPackage("com.fashionshop.(*).(*).infrastructure.persistence.repository")
            .and()
            .areInterfaces()
            .and(not(PACKAGE_INFO))
            .should(new ArchCondition<JavaClass>("có tên đơn không trùng repository nào khác") {
                private final Map<String, Integer> countBySimpleName = new HashMap<>();

                @Override
                public void init(Collection<JavaClass> allObjectsToTest) {
                    allObjectsToTest.forEach(c -> countBySimpleName.merge(c.getSimpleName(), 1, Integer::sum));
                }

                @Override
                public void check(JavaClass item, ConditionEvents events) {
                    if (countBySimpleName.get(item.getSimpleName()) > 1) {
                        events.add(SimpleConditionEvent.violated(
                                item, item.getName() + " trùng tên đơn, Spring Data sẽ báo trùng tên bean"));
                    }
                }
            })
            .allowEmptyShould(true);

    // ---------------------------------------------------------------- hàm hỗ trợ

    private static boolean sameContextLayer(JavaClass source, JavaClass target, String layerPrefix) {
        Optional<Location> sourceLocation = locate(source);
        Optional<Location> targetLocation = locate(target);
        return sourceLocation.isPresent()
                && targetLocation.isPresent()
                && sourceLocation.get().sameContextAs(targetLocation.get())
                && targetLocation.get().inLayer(layerPrefix);
    }

    /** Vị trí của đích nếu đích thuộc một context khác context của nguồn. */
    private static Optional<Location> otherContext(JavaClass source, JavaClass target) {
        Location sourceLocation = locate(source).orElseThrow();
        return locate(target).filter(targetLocation -> !targetLocation.sameContextAs(sourceLocation));
    }

    /**
     * Gói nằm trong một trong các cây gói: chính gói gốc hoặc gói con. So cả trường hợp bằng nhau vì
     * {@code @Service} nằm ngay ở {@code org.springframework.stereotype}, không ở gói con; thêm "." khi so tiền tố để
     * {@code org.slf4jx} không khớp nhầm {@code org.slf4j}.
     */
    private static boolean isInAnyPackageTree(String packageName, String... roots) {
        for (String root : roots) {
            if (packageName.equals(root) || packageName.startsWith(root + ".")) {
                return true;
            }
        }
        return false;
    }

    /** Đi từ Admin…Controller tới interface use case nó dùng, rồi tới service hiện thực (ARCH-05). */
    private static void checkAdminServiceSecured(JavaClass service, ConditionEvents events) {
        boolean usedByAdminController = service.getRawInterfaces().stream()
                .flatMap(useCase -> useCase.getDirectDependenciesToSelf().stream())
                .map(Dependency::getOriginClass)
                .map(JavaClass::getBaseComponentType)
                .anyMatch(origin -> origin.getSimpleName().startsWith("Admin")
                        && origin.getSimpleName().endsWith("Controller")
                        && locate(origin)
                                .map(location -> location.layer().equals("infrastructure.restapi"))
                                .orElse(false));
        if (!usedByAdminController) {
            return;
        }
        for (JavaMethod method : service.getMethods()) {
            if (method.getModifiers().contains(JavaModifier.PUBLIC)
                    && !method.getModifiers().contains(JavaModifier.SYNTHETIC)
                    && !method.isAnnotatedWith(PRE_AUTHORIZE)) {
                events.add(SimpleConditionEvent.violated(
                        method, method.getFullName() + " là service quản trị nhưng thiếu @PreAuthorize"));
            }
        }
    }
}
