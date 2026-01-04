package com.patterns.injectors;



import java.lang.reflect.*;
import java.util.*;
import java.lang.invoke.MethodHandles;
import com.patterns.Exception.AdapterException;

public class GenericAdapter {
    private final Map<Class<?>, Object> sourceInstances = new HashMap<>();
    private final Map<Method, MethodInvocation> methodMapping;

    public GenericAdapter(Class<?>[] sources, Class<?> target, String[] mappings) {
        if (!target.isInterface()) {
            throw new AdapterException(target.getName() + " must be an interface!");
        }

        // Instantiating source classes, including those with private constructors
        try {
            for (Class<?> source : sources) {
                if (source.isAnonymousClass() || source.isMemberClass()) {
                    throw new AdapterException("Unsupported class: " + source.getName());
                }

                // Retrieve the declared constructor, even if it's private
                Constructor<?> constructor = source.getDeclaredConstructor();
                constructor.setAccessible(true); // Allow access to private constructors
                sourceInstances.put(source, constructor.newInstance());
            }
        } catch (Exception e) {
            throw new AdapterException("Failed to instantiate sources", e);
        }

        Map<Method, MethodInvocation> tempMapping = new HashMap<>();

        // Automatic mapping by convention (now skips incompatible methods)
        for (Method targetMethod : target.getMethods()) {
            List<MethodInvocation> candidates = new ArrayList<>();

            for (Map.Entry<Class<?>, Object> entry : sourceInstances.entrySet()) {
                try {
                    Method sourceMethod = entry.getKey().getMethod(
                            targetMethod.getName(),
                            targetMethod.getParameterTypes()
                    );
                    validateParameters(targetMethod, sourceMethod);
                    validateReturnType(targetMethod, sourceMethod);
                    candidates.add(new MethodInvocation(entry.getValue(), sourceMethod));
                } catch (NoSuchMethodException | AdapterException ignored) {
                    // Skip if method not found or validation failed
                }
            }

            if (!candidates.isEmpty()) {
                tempMapping.put(targetMethod, candidates.get(0));
            }
        }

        // Applying explicit mappings
        for (String mapping : mappings) {
            String[] parts = mapping.split(":");
            if (parts.length != 2) continue;

            try {
                Method targetMethod = parseMethod(target, parts[0].trim());
                MethodInvocation sourceInvocation = parseSourceMethod(parts[1].trim());
                validateParameters(targetMethod, sourceInvocation.method);
                validateReturnType(targetMethod, sourceInvocation.method);
                tempMapping.put(targetMethod, sourceInvocation);
            } catch (Exception e) {
                throw new AdapterException("Invalid mapping: " + mapping, e);
            }
        }

        // Final validation
        for (Method targetMethod : target.getMethods()) {
            if (!tempMapping.containsKey(targetMethod)) {
                throw new AdapterException("Unmapped method: " + targetMethod.getName());
            }
        }

        this.methodMapping = Collections.unmodifiableMap(new HashMap<>(tempMapping));
    }

    private MethodInvocation parseSourceMethod(String descriptor) {
        String[] parts = descriptor.split("\\.", 2);
        if (parts.length != 2) {
            throw new AdapterException("Invalid format: " + descriptor);
        }

        String className = parts[0];
        String methodDesc = parts[1];

        Class<?> sourceClass = sourceInstances.keySet().stream()
                .filter(c -> c.getSimpleName().equals(className))
                .findFirst()
                .orElseThrow(() -> new AdapterException(
                        "Class " + className + " not found. Available sources: " + sourceInstances.keySet()
                ));

        Method method = parseMethod(sourceClass, methodDesc);
        return new MethodInvocation(sourceInstances.get(sourceClass), method);
    }

    private Method parseMethod(Class<?> clazz, String methodDesc) {
        String[] parts = methodDesc.split("\\(", 2);
        String methodName = parts[0].trim();
        String params = parts.length > 1 ? parts[1].replace(")", "").trim() : "";

        List<Class<?>> paramTypes = new ArrayList<>();
        if (!params.isEmpty()) {
            for (String param : params.split(",")) {
                param = param.trim();
                try {
                    paramTypes.add(parseType(param));
                } catch (ClassNotFoundException e) {
                    throw new AdapterException("Unknown type: " + param);
                }
            }
        }

        try {
            return clazz.getMethod(methodName, paramTypes.toArray(new Class[0]));
        } catch (NoSuchMethodException e) {
            throw new AdapterException("Method not found: " + methodDesc + " in " + clazz.getName());
        }
    }

    private Class<?> parseType(String typeName) throws ClassNotFoundException {
        switch (typeName) {
            case "int":     return int.class;
            case "long":    return long.class;
            case "double":  return double.class;
            case "float":   return float.class;
            case "boolean": return boolean.class;
            case "String":  return String.class;
            case "Integer": return Integer.class;
            case "Double": return Double.class;
            default:        return Class.forName(typeName);
        }
    }

    private void validateParameters(Method targetMethod, Method sourceMethod) {
        if (targetMethod.getParameterCount() != sourceMethod.getParameterCount()) {
            throw new AdapterException(
                    "Incompatible parameter count between " +
                            targetMethod.getName() + " and " + sourceMethod.getName()
            );
        }

        Class<?>[] targetParams = targetMethod.getParameterTypes();
        Class<?>[] sourceParams = sourceMethod.getParameterTypes();

        for (int i = 0; i < targetParams.length; i++) {
            if (!isCompatible(targetParams[i], sourceParams[i])) {
                throw new AdapterException(
                        "Incompatible type for parameter #" + (i+1) + ": " +
                                sourceParams[i].getSimpleName() + " vs " + targetParams[i].getSimpleName()
                );
            }
        }
    }

    // New method to validate return types
    private void validateReturnType(Method targetMethod, Method sourceMethod) {
        if (!isCompatible(targetMethod.getReturnType(), sourceMethod.getReturnType())) {
            throw new AdapterException(
                    "Incompatible return type for " + targetMethod.getName() +
                            " (Expected: " + targetMethod.getReturnType().getSimpleName() +
                            ", Found: " + sourceMethod.getReturnType().getSimpleName() + ")"
            );
        }
    }

    private boolean isCompatible(Class<?> targetType, Class<?> sourceType) {
        if (targetType.isPrimitive()) {
            return (targetType == int.class && sourceType == Integer.class) ||
                    (targetType == double.class && sourceType == Double.class) ||
                    (targetType == boolean.class && sourceType == Boolean.class) ||
                    targetType.isAssignableFrom(sourceType);
        }
        return targetType.isAssignableFrom(sourceType);
    }

    public Object createProxy(Class<?> targetInterface) {
        return Proxy.newProxyInstance(
                targetInterface.getClassLoader(),
                new Class<?>[]{targetInterface},
                (proxy, method, args) -> {
                    if (method.isDefault()) {
                        return MethodHandles.lookup()
                                .in(targetInterface)
                                .unreflectSpecial(method, targetInterface)
                                .bindTo(proxy)
                                .invokeWithArguments(args);
                    }

                    MethodInvocation invocation = methodMapping.get(method);
                    if (invocation != null) {
                        return invocation.method.invoke(invocation.instance, args);
                    }
                    throw new AdapterException("No implementation for: " + method.getName());
                }
        );
    }

    static class MethodInvocation {
        final Object instance;
        final Method method;

        MethodInvocation(Object instance, Method method) {
            this.instance = instance;
            this.method = method;
        }
    }
}