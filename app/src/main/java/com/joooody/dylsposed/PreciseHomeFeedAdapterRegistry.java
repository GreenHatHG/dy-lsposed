package com.joooody.dylsposed;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

final class PreciseHomeFeedAdapterRegistry {
    private static final Set<Object> TARGET_ADAPTERS =
            Collections.newSetFromMap(new WeakHashMap<>());

    private PreciseHomeFeedAdapterRegistry() {
    }

    static void registerIfTarget(Object adapter, Object[] constructorArgs) {
        if (adapter == null || constructorArgs == null) {
            return;
        }
        if (constructorArgs.length <= ModuleConstants.ABSTRACT_FEED_ADAPTER_FEED_CONTEXT_INDEX) {
            return;
        }

        Object feedContext = constructorArgs[ModuleConstants.ABSTRACT_FEED_ADAPTER_FEED_CONTEXT_INDEX];
        if (!isHomepageHot(feedContext)) {
            return;
        }

        TARGET_ADAPTERS.add(adapter);
    }

    static boolean shouldForceEmpty(Object adapter) {
        return adapter != null && TARGET_ADAPTERS.contains(adapter);
    }

    private static boolean isHomepageHot(Object feedContext) {
        Object feedParam = invokeFeedParamProvider(feedContext);
        String eventType = readEventType(feedParam);
        return ModuleConstants.HOMEPAGE_HOT_EVENT_TYPE.equals(eventType);
    }

    private static Object invokeFeedParamProvider(Object feedContext) {
        if (feedContext == null) {
            return null;
        }
        try {
            Method method = feedContext.getClass().getMethod(ModuleConstants.FEED_PARAM_PROVIDER_METHOD);
            return method.invoke(feedContext);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static String readEventType(Object feedParam) {
        if (feedParam == null) {
            return null;
        }

        try {
            Method method = feedParam.getClass().getMethod(ModuleConstants.FEED_PARAM_EVENT_TYPE_METHOD);
            Object value = method.invoke(feedParam);
            if (value instanceof String) {
                return (String) value;
            }
        } catch (ReflectiveOperationException ignored) {
            // Fall through to the public field lookup used by newer APKs.
        }

        try {
            Field field = feedParam.getClass().getField(ModuleConstants.FEED_PARAM_EVENT_TYPE_FIELD);
            Object value = field.get(feedParam);
            return value instanceof String ? (String) value : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
