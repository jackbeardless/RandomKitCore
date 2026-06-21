package com.jack.randomKitsCore.core;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight service registry. Services are registered once during bootstrap
 * and retrieved by interface type throughout the plugin.
 */
public final class ServiceLocator {

    private static final ConcurrentHashMap<Class<?>, Object> registry = new ConcurrentHashMap<>();

    private ServiceLocator() {}

    public static <T> void register(Class<T> type, T implementation) {
        registry.put(type, implementation);
    }

    public static <T> T get(Class<T> type) {
        Object service = registry.get(type);
        if (service == null) {
            throw new IllegalStateException(
                "Service not registered: " + type.getSimpleName() +
                ". Was bootstrap() called before accessing services?"
            );
        }
        return type.cast(service);
    }

    public static <T> boolean has(Class<T> type) {
        return registry.containsKey(type);
    }

    public static int size() {
        return registry.size();
    }

    /** Called on plugin disable to allow clean GC of service references. */
    public static void clear() {
        registry.clear();
    }
}
