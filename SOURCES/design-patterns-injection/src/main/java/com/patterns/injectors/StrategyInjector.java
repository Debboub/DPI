package com.patterns.injectors;

import com.patterns.annotations.Strategy;
import org.reflections.Reflections;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class StrategyInjector {
    private static String basePackage;
    private static Reflections reflections;
    private static final Map<String, Class<?>> cachedStrategies = new HashMap<>();

    static {
        init(detectBasePackage());
    }

    /**
     * Initialize the injector with a specific package to scan
     * @param packageName The base package to scan for strategies
     */
    public static void init(String packageName) {
        basePackage = packageName;
        reflections = new Reflections(basePackage);
        cachedStrategies.clear();
        cacheStrategies();
    }

    private static String detectBasePackage() {
        String className = StrategyInjector.class.getName();
        int lastDotIndex = className.lastIndexOf(".");
        return (lastDotIndex != -1) ? className.substring(0, lastDotIndex) : "com";
    }

    /**
     * Cache all strategy implementations found in the configured package
     */
    private static void cacheStrategies() {
        Set<Class<?>> classes = reflections.getTypesAnnotatedWith(Strategy.class);
        for (Class<?> clazz : classes) {
            Strategy annotation = clazz.getAnnotation(Strategy.class);
            if (!annotation.target().isAssignableFrom(clazz)) {
                throw new RuntimeException("Class " + clazz.getName()
                        + " does not implement interface " + annotation.target().getName());
            }
            cachedStrategies.put(annotation.value() + annotation.target().getName(), clazz);
        }
    }

    /**
     * Retrieve a strategy implementation by type and interface
     * @param type The strategy identifier from the annotation
     * @param interfaceType The strategy interface type
     * @param args Constructor arguments for strategy implementation
     * @return An instance of the requested strategy
     */
    public static <T> T getStrategy(String type, Class<T> interfaceType, Object... args) {
        String key = type + interfaceType.getName();
        Class<?> clazz = cachedStrategies.get(key);
        if (clazz == null) {
            throw new RuntimeException("No strategy found for type: " + type);
        }
        return instantiateStrategy(clazz, interfaceType, args);
    }

    /**
     * Instantiate a strategy class using the most compatible constructor
     */
    private static <T> T instantiateStrategy(Class<?> clazz, Class<T> interfaceType, Object... args) {
        try {
            Constructor<?> bestMatch = findBestConstructor(clazz, args);
            if (!Modifier.isPublic(bestMatch.getModifiers())) {
                bestMatch.setAccessible(true);
            }
            return interfaceType.cast(bestMatch.newInstance(args));
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed to instantiate strategy: " + clazz.getName(), e);
        }
    }

    /**
     * Find the best matching constructor for the given arguments
     */
    private static Constructor<?> findBestConstructor(Class<?> clazz, Object... args) {
        Constructor<?> bestMatch = null;
        int bestMatchParams = Integer.MAX_VALUE;

        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (isCompatibleConstructor(constructor, args)) {
                int paramCount = constructor.getParameterCount();
                if (paramCount < bestMatchParams) {
                    bestMatch = constructor;
                    bestMatchParams = paramCount;
                }
            }
        }

        if (bestMatch == null) {
            throw new RuntimeException("No compatible constructor found in class: " + clazz.getName());
        }
        return bestMatch;
    }

    /**
     * Check if constructor parameters match provided arguments
     */
    private static boolean isCompatibleConstructor(Constructor<?> constructor, Object... args) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        if (parameterTypes.length != args.length) return false;

        for (int i = 0; i < parameterTypes.length; i++) {
            if (args[i] == null && parameterTypes[i].isPrimitive()) {
                return false;
            }
            if (args[i] != null && !isAssignable(parameterTypes[i], args[i].getClass())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check type compatibility between parameter and argument
     */
    private static boolean isAssignable(Class<?> paramType, Class<?> argType) {
        if (paramType.isPrimitive()) {
            return (paramType == int.class && argType == Integer.class) ||
                    (paramType == double.class && argType == Double.class) ||
                    (paramType == long.class && argType == Long.class) ||
                    (paramType == boolean.class && argType == Boolean.class);
        }
        return paramType.isAssignableFrom(argType);
    }
}