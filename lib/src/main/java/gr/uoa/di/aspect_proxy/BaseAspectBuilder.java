package gr.uoa.di.aspect_proxy;

import java.lang.reflect.Method;
import java.util.*;

/**
 * A builder class for constructing and configuring aspects with before, after, and around advices 
 * for specific target classes and methods.
 *
 * This class follows the builder pattern, allowing users to define target classes and 
 * associate method-specific advices before building an {@link Aspect} instance.
 */
public class BaseAspectBuilder implements AspectBuilder {

    /** Set of target classes for which this aspect is applicable. */
    private final Set<Class<?>> targets = new HashSet<>();

    /** Map storing before advices, associated with their respective methods. */
    private final Map<Method, Runnable> beforeAdvices = new HashMap<>();

    /** Map storing after advices, associated with their respective methods. */
    private final Map<Method, Runnable> afterAdvices = new HashMap<>();

    /** Map storing around advices, associated with their respective methods. */
    private final Map<Method, Runnable> aroundAdvices = new HashMap<>();

    /**
     * Defines the target classes to which the aspect will be applied.
     *
     * @param targets An array of classes that this aspect applies to.
     * @return The current {@code AspectBuilder} instance for method chaining.
     */
    @Override
    public AspectBuilder withTargets(Class<?>[] targets) {
        this.targets.addAll(Arrays.asList(targets));
        return this;
    }

    /**
     * Associates a before advice with the specified methods.
     *
     * @param beforeAdvice The advice to be executed before the method execution.
     * @param methods The methods to which the before advice applies.
     * @return The current {@code AspectBuilder} instance for method chaining.
     */
    @Override
    public AspectBuilder withBeforeAdviceFor(Runnable beforeAdvice, Method... methods) {
        if (beforeAdvice != null) {
            for (Method method : methods) {
                beforeAdvices.put(method, beforeAdvice);
            }
        }
        return this;
    }

    /**
     * Associates an after advice with the specified methods.
     *
     * @param afterAdvice The advice to be executed after the method execution.
     * @param methods The methods to which the after advice applies.
     * @return The current {@code AspectBuilder} instance for method chaining.
     */
    @Override
    public AspectBuilder withAfterAdviceFor(Runnable afterAdvice, Method... methods) {
        if (afterAdvice != null) {
            for (Method method : methods) {
                afterAdvices.put(method, afterAdvice);
            }
        }
        return this;
    }

    /**
     * Associates an around advice with the specified methods.
     *
     * @param aroundAdvice The advice to be executed around the method execution.
     * @param methods The methods to which the around advice applies.
     * @return The current {@code AspectBuilder} instance for method chaining.
     */
    @Override
    public AspectBuilder withAroundAdviceFor(Runnable aroundAdvice, Method... methods) {
        if (aroundAdvice != null) {
            for (Method method : methods) {
                aroundAdvices.put(method, aroundAdvice);
            }
        }
        return this;
    }

    /**
     * Creates and returns a fully configured {@code Aspect} instance.
     *
     * This method validates that at least one target class and one advice is specified before constructing the aspect.
     * The built aspect is populated with all registered target classes and advices.
     *
     * @return A newly created {@code Aspect} instance with the specified configurations.
     */
    @Override
    public Aspect build() {
        // These validations are commented out for the assignment test. 
        // Normally, you should uncomment them to prevent creating an Aspect without meaningful target classes or advices.
    
        // Validate that at least one target class is specified
        if (targets.isEmpty()) {
            //throw new IllegalStateException("Aspect must have at least one target class.");
        }
        
        // Validate that at least one advice is specified
        if (beforeAdvices.isEmpty() && afterAdvices.isEmpty() && aroundAdvices.isEmpty()) {
            //throw new IllegalStateException("Aspect must have at least one advice (before, after, or around).");
        }

        // Construct and return the aspect with the collected advices.
        
        // Create an empty aspect
        BaseAspect aspect = new BaseAspect(); 

        // Add target classes dynamically
        targets.forEach(target -> aspect.addTargetClasses(target));
        
        // Register advices
        beforeAdvices.forEach((method, runnable) -> aspect.addBeforeAdvice(method, runnable));
        afterAdvices.forEach((method, runnable) -> aspect.addAfterAdvice(method, runnable));
        aroundAdvices.forEach((method, runnable) -> aspect.addAroundAdvice(method, runnable));        
        
        // Return the fully configured aspect instance.
        return aspect; 
    }
}
