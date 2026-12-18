package com.moshiur.tulydigital;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The business ID ({@code zid}) must come from the access token, never from the URL or query
 * string. Request bodies are covered by {@code TenantRequestBodyAdvice}.
 */
class TenantBoundaryTests {

    @Test
    void noEndpointTakesZidFromTheRequest() throws Exception {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

        List<String> violations = new ArrayList<>();
        for (var candidate : scanner.findCandidateComponents("com.moshiur.tulydigital")) {
            Class<?> controller = ClassUtils.forName(candidate.getBeanClassName(), getClass().getClassLoader());
            for (Method method : controller.getMethods()) {
                RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
                if (mapping == null) {
                    continue;
                }
                String where = controller.getSimpleName() + "." + method.getName();
                if (Arrays.stream(mapping.path()).anyMatch(path -> path.contains("{zid}"))) {
                    violations.add(where + " maps {zid} in its path");
                }
                for (Parameter parameter : method.getParameters()) {
                    if (takesZid(parameter)) {
                        violations.add(where + " reads zid from the request");
                    }
                }
            }
        }
        assertThat(violations).isEmpty();
    }

    private static boolean takesZid(Parameter parameter) {
        PathVariable path = parameter.getAnnotation(PathVariable.class);
        RequestParam param = parameter.getAnnotation(RequestParam.class);
        if (path == null && param == null) {
            return false;
        }
        String explicit = path != null ? (path.value().isEmpty() ? path.name() : path.value())
                : (param.value().isEmpty() ? param.name() : param.value());
        return "zid".equals(explicit) || (explicit.isEmpty() && "zid".equals(parameter.getName()));
    }
}
