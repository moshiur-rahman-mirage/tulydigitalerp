package com.moshiur.tulydigital.shared.security;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.OptionalInt;

/**
 * Binds every JSON request body to the caller's business: if the body object has a {@code setZid}
 * method, it is called with the {@code zid} from the access token, replacing whatever the client sent.
 *
 * <p>This is a safety net so no service can act on another business through a body field. Path and
 * query parameters never carry {@code zid}; controllers use {@link CurrentUser#zid()}.
 */
@RestControllerAdvice
public class TenantRequestBodyAdvice extends RequestBodyAdviceAdapter {

    private static final String APP_PACKAGE = "com.moshiur.tulydigital.";

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                Class<? extends HttpMessageConverter<?>> converterType) {
        bindToCallerBusiness(body);
        return body;
    }

    /** Sets the caller's {@code zid} on an application object that has a {@code setZid} method. */
    static void bindToCallerBusiness(Object body) {
        OptionalInt zid = CurrentUser.zidIfPresent();
        if (body == null || zid.isEmpty() || !body.getClass().getName().startsWith(APP_PACKAGE)) {
            return;
        }
        for (Class<?> type : new Class<?>[]{Integer.class, int.class, Long.class, long.class}) {
            Method setter = ReflectionUtils.findMethod(body.getClass(), "setZid", type);
            if (setter != null) {
                Object value = (type == Long.class || type == long.class) ? (Object) (long) zid.getAsInt() : zid.getAsInt();
                ReflectionUtils.invokeMethod(setter, body, value);
                return;
            }
        }
    }
}
