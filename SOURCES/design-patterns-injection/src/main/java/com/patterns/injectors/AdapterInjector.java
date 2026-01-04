package com.patterns.injectors;

import org.reflections.Reflections;
import java.util.*;
import com.patterns.annotations.Adapter;
import com.patterns.annotations.Adapters;
import com.patterns.Exception.AdapterException;



public class AdapterInjector {
    private static final Map<Class<?>, Object> adapters = new HashMap<>();

    public static void init(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        Set<Class<?>> adapterConfigClasses = new HashSet<>();
        adapterConfigClasses.addAll(reflections.getTypesAnnotatedWith(Adapter.class));
        adapterConfigClasses.addAll(reflections.getTypesAnnotatedWith(Adapters.class));

        for (Class<?> configClass : adapterConfigClasses) {
            Adapter[] annotations = configClass.getAnnotationsByType(Adapter.class);
            for (Adapter annotation : annotations) {
                try {
                    Class<?> target = annotation.target();
                    Class<?>[] sources = annotation.sources();
                    String[] mappings = annotation.mappings();

                    if (!target.isInterface()) {
                        throw new AdapterException(target.getName() + " is not an interface!");
                    }

                    GenericAdapter adapter = new GenericAdapter(sources, target, mappings);
                    Object proxy = adapter.createProxy(target);
                    adapters.put(target, proxy);

                } catch (Exception e) {
                    throw new AdapterException("Failed to initialize adapter for " + configClass.getName(), e);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T getAdapter(Class<T> clazz) {
        if (!adapters.containsKey(clazz)) {
            throw new AdapterException("No adapter found for " + clazz.getName());
        }
        return (T) adapters.get(clazz);
    }}
