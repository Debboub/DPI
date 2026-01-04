package com.patterns.injectors;

import com.patterns.annotations.Singleton;
import org.reflections.Reflections;
import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SingletonInjector {
    private static final Map<Class<?>, Object> instances = new HashMap<>();
    private static String basePackage = "com.patterns.examples"; // Package par défaut

    // Nouvelle méthode init()
    public static void init(String packageName) {
        if (packageName != null && !packageName.isEmpty()) {
            basePackage = packageName;
        }
        initializeSingletons(); // Re-scanner avec le nouveau package
    }

    static {
        initializeSingletons();
    }

    private static void initializeSingletons() {
        Reflections reflections = new Reflections(basePackage); // Utilise basePackage
        Set<Class<?>> singletonClasses = reflections.getTypesAnnotatedWith(Singleton.class);

        for (Class<?> clazz : singletonClasses) {
            instances.put(clazz, null);
        }

        for (Class<?> clazz : singletonClasses) {
            if (instances.get(clazz) == null) {
                instances.put(clazz, createInstanceWithParams(clazz));
            }
        }
    }

    // Le reste du code reste inchangé
    public static <T> T getInstance(Class<T> clazz, Object... args) {
        if (clazz.isAnnotationPresent(Singleton.class)) {
            return (T) instances.computeIfAbsent(clazz, c -> createInstanceWithParams(c, args));
        }
        return createInstanceWithParams(clazz, args);
    }

    private static <T> T createInstanceWithParams(Class<T> clazz, Object... args) {
        try {
            for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
                constructor.setAccessible(true);
                Parameter[] parameters = constructor.getParameters();

                if (parameters.length == args.length) {
                    return (T) constructor.newInstance(args);
                }

                Object[] dependencies = new Object[parameters.length];
                for (int i = 0; i < parameters.length; i++) {
                    dependencies[i] = getInstance(parameters[i].getType());
                }
                return (T) constructor.newInstance(dependencies);
            }
            throw new RuntimeException("No compatible constructor found for " + clazz.getName());
        } catch (Exception e) {
            throw new RuntimeException("Instantiation error for " + clazz.getName(), e);
        }
    }

    public static void resetInstance(Class<?> clazz) {
        instances.remove(clazz);
    }

    public static void clearAllInstances() {
        instances.clear();
    }
}