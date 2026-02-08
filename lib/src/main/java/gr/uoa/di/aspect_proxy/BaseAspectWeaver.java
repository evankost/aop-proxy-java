package gr.uoa.di.aspect_proxy;

import java.lang.reflect.*;
import java.util.Map;

/**
 * The {@code BaseAspectWeaver} class is responsible for applying aspect-oriented programming (AOP) functionality.
 * It enables the registration of aspects for specific classes and dynamically weaves them into target objects 
 * using Java's dynamic proxy mechanism.
 */
public class BaseAspectWeaver implements AspectWeaver {

    /** A registry that maps target classes to their associated aspects. */
    private final Map<Class<?>, Aspect> aspectRegistry;

    /**
     * Constructs a new {@code BaseAspectWeaver} with a provided registry of aspects.
     *
     * @param aspectRegistry The shared registry mapping target classes to their respective aspects.
     */
    public BaseAspectWeaver(Map<Class<?>, Aspect> aspectRegistry) {
        this.aspectRegistry = aspectRegistry;
    }

    /**
     * Weaves an aspect into the target object if applicable.
     * 
     * If the target class implements at least one interface, a dynamic proxy is created to apply the aspect.
     * Otherwise, the original target object is returned without modification.
     *
     * @param target The target object to weave aspects into.
     * @return The proxied object with aspects applied, or the original object if proxying is not possible.
     */
    @Override
    public Object weave(Object target) {
        Aspect aspect = getAspectFor(target.getClass());
        if (aspect == null) {
            return target; // No aspect registered or target does not implement an interface, returning the original object.
        }
    
        // Get interfaces implemented by the target class
        Class<?>[] interfaces = target.getClass().getInterfaces();

        // Create a dynamic proxy and apply aspect advices
        return Proxy.newProxyInstance(
            target.getClass().getClassLoader(),
            interfaces,
            createInvocationHandler(target, aspect)
        );
    }

    /**
     * Creates an invocation handler that applies before, around, and after advices on method invocations.
     *
     * @param target The original target object.
     * @param aspect The aspect containing method-specific advices.
     * @return An invocation handler that applies the aspect's advices to method calls.
     */
    private InvocationHandler createInvocationHandler(Object target, Aspect aspect) {
        return (proxy, method, args) -> {
            // Retrieve the registered advices for the method.
            Runnable beforeAdvice = aspect.beforeAdviceFor(method);
            Runnable afterAdvice = aspect.afterAdviceFor(method);
            Runnable aroundAdvice = aspect.aroundAdviceFor(method);

            // Execute Before Advice if available.
            if (beforeAdvice != null) beforeAdvice.run();

            // Execute Around Advice if available, otherwise invoke the original method.
            Object result;
            if (aroundAdvice != null) {
                result = executeWithAroundAdvice(aroundAdvice);
            } else {
                result = method.invoke(target, args);
            }

            // Execute After Advice if available.
            if (afterAdvice != null) afterAdvice.run();

            return result;
        };
    }

    /**
     * Executes a method call with around advice applied.
     * 
     * This implementation assumes that around advice does not return a result.
     *
     * @param aroundAdvice The around advice to be executed.
     * @return {@code null}, as around advice does not modify return values in this implementation.
     * @throws Exception If an error occurs during advice execution.
     */
    private Object executeWithAroundAdvice(Runnable aroundAdvice) throws Exception {
        aroundAdvice.run();  // Execute the Around Advice.
        return null;  // No return value.
    }

    /**
     * Retrieves the aspect for a given target class.
     * 
     * This method first checks if an aspect is registered for any of the interfaces implemented by the target class.
     * If no interface-level aspect is found, it checks if an aspect is registered for the concrete class itself.
     *
     * @param targetClass The class whose aspect needs to be retrieved.
     * @return The aspect associated with the class, or {@code null} if no aspect is found.
     */
    private Aspect getAspectFor(Class<?> targetClass) {

        // Check if the target implements an interface that has an associated aspect.
        for (Class<?> iface : targetClass.getInterfaces()) {
            if (aspectRegistry.containsKey(iface)) {
                return aspectRegistry.get(iface);
            }
        }

        // If an aspect is registered for this class but it does not implement any interfaces, 
        // proxying is not possible, and the aspect will not be applied.
        if (aspectRegistry.containsKey(targetClass)) {
            System.out.println("Warning: Cannot proxy class " + targetClass.getName() + " as it does not implement an interface.");
        }
        
        // No aspect found.
        return null;
    }
}
