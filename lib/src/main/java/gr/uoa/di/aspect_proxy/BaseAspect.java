package gr.uoa.di.aspect_proxy;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * A concrete implementation of the {@link Aspect} interface that stores method-specific advices.
 * This class supports before, after, and around advices for specific methods in target classes.
 */
public class BaseAspect implements Aspect {

    /** The target classes to which this aspect applies. */
    private final Set<Class<?>> targetClasses = new HashSet<>();

    /** Map storing before advices, associated with their respective methods. */
    private final Map<Method, Runnable> beforeAdvices = new HashMap<>();

    /** Map storing after advices, associated with their respective methods. */
    private final Map<Method, Runnable> afterAdvices = new HashMap<>();

    /** Map storing around advices, associated with their respective methods. */
    private final Map<Method, Runnable> aroundAdvices = new HashMap<>();

    /**
    * Adds target classes dynamically to this aspect.
    * 
    * If a target class is already present, it will not be added again.
    *
    * @param targetClasses The classes to add.
    */

    public void addTargetClasses(Class<?>... targetClasses) {
        this.targetClasses.addAll(Arrays.asList(targetClasses));
    }

    /**
    * Retrieves the target classes associated with this aspect.
    *
    * @return A new array containing the target classes. Modifications to the returned array do not affect the internal state.
    */
    @Override
    public Class<?>[] getTargets() {
        return targetClasses.toArray(size -> new Class<?>[size]);
    }

    /**
     * Retrieves the before advice for the given method.
     *
     * @param method The method for which the before advice is requested.
     * @return The before advice {@code Runnable}, or {@code null} if none is defined.
     */
    @Override
    public Runnable beforeAdviceFor(Method method) {
        return beforeAdvices.getOrDefault(method, null);
    }

    /**
     * Retrieves the after advice for the given method.
     *
     * @param method The method for which the after advice is requested.
     * @return The after advice {@code Runnable}, or {@code null} if none is defined.
     */
    @Override
    public Runnable afterAdviceFor(Method method) {
        return afterAdvices.getOrDefault(method, null);
    }

    /**
     * Retrieves the around advice for the given method.
     *
     * @param method The method for which the around advice is requested.
     * @return The around advice {@code Runnable}, or {@code null} if none is defined.
     */
    @Override
    public Runnable aroundAdviceFor(Method method) {
        return aroundAdvices.getOrDefault(method, null);
    }

    // ================== Methods for Dynamically Adding Advices ==================

    /**
     * Adds a before advice to a specific method.
     *
     * @param method The method to associate with the before advice.
     * @param advice The before advice {@code Runnable}.
     */
    public void addBeforeAdvice(Method method, Runnable advice) {
        beforeAdvices.put(method, advice);
    }

    /**
     * Adds an after advice to a specific method.
     *
     * @param method The method to associate with the after advice.
     * @param advice The after advice {@code Runnable}.
     */
    public void addAfterAdvice(Method method, Runnable advice) {
        afterAdvices.put(method, advice);
    }

    /**
     * Adds an around advice to a specific method.
     *
     * @param method The method to associate with the around advice.
     * @param advice The around advice {@code Runnable}.
     */
    public void addAroundAdvice(Method method, Runnable advice) {
        aroundAdvices.put(method, advice);
    }
}
