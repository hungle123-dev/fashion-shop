package com.fashionshop.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

/**
 * Khuôn gói của context dùng chung cho các test kiến trúc (SRS 12 mục 2, 13): danh sách context, các gói tầng hợp lệ
 * và cách đọc một class nằm ở context, tầng nào.
 */
final class ContextLayout {

    static final String ROOT = "com.fashionshop";

    /** Bảng SRS-CODE-36. Context mới phải thêm vào đây cùng lúc với SRS, không thì ARCH-14 đỏ. */
    static final Map<String, Set<String>> CONTEXTS = Map.ofEntries(
            Map.entry("catalog", Set.of("category", "product", "listing")),
            Map.entry("inventory", Set.of("stock")),
            Map.entry("cart", Set.of("cart")),
            Map.entry("ordering", Set.of("order")),
            Map.entry("payment", Set.of("payment")),
            Map.entry("location", Set.of("division")),
            Map.entry("customer", Set.of("account")),
            Map.entry("staff", Set.of("account")),
            Map.entry("content", Set.of("banner", "page")),
            Map.entry("settings", Set.of("setting")),
            Map.entry("notification", Set.of("email")),
            Map.entry("audit", Set.of("log")));

    /** Gói tầng hợp lệ trong một context (SRS 12 mục 2.3), tính từ gói context. */
    static final Set<String> LAYER_PACKAGES = Set.of(
            "domain.model",
            "domain.valueobject",
            "domain.event",
            "domain.exception",
            "application.port.driving",
            "application.port.driven",
            "application.service",
            "application.dto",
            "infrastructure.restapi",
            "infrastructure.restapi.uidto",
            "infrastructure.restapi.uidto.response",
            "infrastructure.persistence.entity",
            "infrastructure.persistence.repository",
            "infrastructure.adapter",
            "infrastructure.mapper",
            "infrastructure.event",
            "infrastructure.scheduler",
            "infrastructure.config");

    /** Gói của context khác mà {@code infrastructure} được dùng (luật 4, 5). */
    static final Set<String> PUBLIC_LAYERS = Set.of("application.port.driving", "application.dto", "domain.event");

    static final DescribedPredicate<JavaClass> PACKAGE_INFO = DescribedPredicate.describe(
            "là package-info", c -> c.getSimpleName().equals("package-info"));

    static final DescribedPredicate<JavaClass> IN_CONTEXT =
            DescribedPredicate.describe("nằm trong một context", c -> locate(c).isPresent());

    private ContextLayout() {}

    /** Vị trí của một gói: module, context và phần còn lại (gói tầng, ví dụ "domain.model"; rỗng nếu là gói context). */
    record Location(String module, String context, String layer) {

        boolean sameContextAs(Location other) {
            return module.equals(other.module) && context.equals(other.context);
        }

        boolean inLayer(String layerPrefix) {
            return layer.equals(layerPrefix) || layer.startsWith(layerPrefix + ".");
        }
    }

    static Optional<Location> locate(JavaClass javaClass) {
        return locate(javaClass.getPackageName());
    }

    /** Rỗng nếu gói không thuộc context nào: ngoài com.fashionshop, gói gốc module, hoặc trong common. */
    static Optional<Location> locate(String packageName) {
        if (!packageName.startsWith(ROOT + ".")) {
            return Optional.empty();
        }
        String[] parts = packageName.substring(ROOT.length() + 1).split("\\.", 3);
        if (parts.length < 2 || parts[0].equals("common")) {
            return Optional.empty();
        }
        return Optional.of(new Location(parts[0], parts[1], parts.length == 3 ? parts[2] : ""));
    }

    static boolean isJdkOrJspecify(JavaClass target) {
        String packageName = target.getPackageName();
        return target.isPrimitive() || packageName.startsWith("java.") || packageName.startsWith("org.jspecify.");
    }

    static boolean isCommonDomain(JavaClass target) {
        return target.getPackageName().startsWith(ROOT + ".common.domain.");
    }

    /** Mỗi phụ thuộc trực tiếp phải được {@code allowed(nguồn, đích)} chấp nhận. Mảng tính theo kiểu phần tử. */
    static ArchCondition<JavaClass> onlyDependOn(String description, BiPredicate<JavaClass, JavaClass> allowed) {
        return condition(description, (source, events) -> {
            for (Dependency dependency : source.getDirectDependenciesFromSelf()) {
                JavaClass target = dependency.getTargetClass().getBaseComponentType();
                if (!allowed.test(source, target)) {
                    events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                }
            }
        });
    }

    static ArchCondition<JavaClass> condition(String description, ClassCheck check) {
        return new ArchCondition<>(description) {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                check.check(item, events);
            }
        };
    }

    @FunctionalInterface
    interface ClassCheck {
        void check(JavaClass item, ConditionEvents events);
    }
}
