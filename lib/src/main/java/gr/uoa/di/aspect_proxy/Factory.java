package gr.uoa.di.aspect_proxy;

import java.util.HashMap;
import java.util.Map;

/**
 * A factory class responsible for managing aspects and their application through builders and weavers.
 * 
 * This class provides mechanisms for:
 * - Creating instances of {@link AspectBuilder} for defining aspects.
 * - Creating instances of {@link AspectWeaver} for applying aspects dynamically.
 * - Maintaining a registry of built aspects, ensuring they are available for weaving.
 */
public class Factory {

    /** A registry that maps target classes to their associated aspects. */
    private final Map<Class<?>, Aspect> aspectRegistry = new HashMap<>();

    /**
     * Creates a new instance of {@link AspectBuilder}.
     * 
     * The returned builder allows defining aspects with before, after, and around advices.
     * Once an aspect is built, it is automatically registered in this factory.
     *
     * @return A new instance of {@link AspectBuilder} that supports automatic registration.
     */
    public AspectBuilder newAspectBuilder() {
        return new AutoRegisteringAspectBuilder(this);
    }

    /**
     * Creates a new instance of {@link AspectWeaver}.
     * 
     * The returned weaver is responsible for applying aspects to target objects dynamically.
     * It automatically receives all registered aspects from this factory, ensuring proper weaving.
     *
     * @return A new {@link AspectWeaver} instance containing all registered aspects.
     */
    public AspectWeaver newAspectWeaver() {
        return new BaseAspectWeaver(new HashMap<>(aspectRegistry)); // Pass all aspects to the weaver
    }

    /**
     * Registers a newly built aspect in the factory.
     * 
     * This method associates the given aspect with each of its target classes,
     * ensuring that the aspect is available for weaving when needed.
     *
     * @param aspect The newly built aspect to be registered.
     */
    private void registerBuiltAspect(Aspect aspect) {
        for (Class<?> targetClass : aspect.getTargets()) {
            aspectRegistry.put(targetClass, aspect);
        }
    }

    /**
     * A specialized {@link AspectBuilder} that automatically registers built aspects in the {@link Factory}.
     * 
     * This class extends {@link BaseAspectBuilder} and ensures that any built aspect
     * is automatically added to the aspect registry, making it available for weaving.
     */
    private class AutoRegisteringAspectBuilder extends BaseAspectBuilder {
        private final Factory factory;

        /**
         * Constructs an {@code AutoRegisteringAspectBuilder} linked to the given factory.
         *
         * @param factory The factory that will manage the registration of built aspects.
         */
        AutoRegisteringAspectBuilder(Factory factory) {
            this.factory = factory;
        }

        /**
         * Builds an aspect and registers it in the factory.
         * 
         * This method delegates aspect construction to {@link BaseAspectBuilder#build()},
         * then ensures the aspect is stored in the factory's registry.
         *
         * @return The newly built and registered aspect.
         */
        @Override
        public Aspect build() {
            Aspect aspect = super.build();
            factory.registerBuiltAspect(aspect);
            return aspect;
        }
    }
}
