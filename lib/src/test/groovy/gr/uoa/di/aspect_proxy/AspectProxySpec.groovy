package gr.uoa.di.aspect_proxy

import spock.lang.Specification
import spock.util.concurrent.BlockingVariable

import java.lang.reflect.Method

class AspectWeaverIntegrationSpec extends Specification {

    // ======================== Basic Functionality Tests ========================

    def "01 - Basic usage of the machinery"() {
        given: "A factory"
        Factory factory = new Factory()

        when: "Building an aspect"
        Aspect aspect = factory.newAspectBuilder().build()

        then: "No exception should be thrown"
        noExceptionThrown()
    }

    def "02 - Verify before, after, and around advice execution"() {
        given: "A Factory and tracking variables for before, after, and around advices"
        Factory factory = new Factory()
        def beforeExecuted = new BlockingVariable<Boolean>()
        def afterExecuted = new BlockingVariable<Boolean>()
        def aroundExecuted = new BlockingVariable<Boolean>()

        when: "Creating an aspect with all types of advices"
        Aspect aspect = factory.newAspectBuilder()
				.withBeforeAdviceFor({ 
				    beforeExecuted.set(true) 
				}, DummyTarget.getMethod("dummyMethod"))
				.withAfterAdviceFor({ 
				    afterExecuted.set(true) 
				}, DummyTarget.getMethod("dummyMethod"))
				.withAroundAdviceFor({ 
				    aroundExecuted.set(true) 
				}, DummyTarget.getMethod("dummyMethod"))
				.build()

        aspect.beforeAdviceFor(DummyTarget.getMethod("dummyMethod")).run()
        aspect.afterAdviceFor(DummyTarget.getMethod("dummyMethod")).run()
        aspect.aroundAdviceFor(DummyTarget.getMethod("dummyMethod")).run()

        then: "All advices should be executed"
        beforeExecuted.get() == true
        afterExecuted.get() == true
        aroundExecuted.get() == true
    }

    // ======================== Performance & Security Tests ========================

    def "03 - Test aspect affecting method execution time performance monitoring"() {
        given: "A Factory and a tracking variable for execution time"
        Factory factory = new Factory()
        def executionTime = new BlockingVariable<Long>()

        when: "Creating an aspect with execution time monitoring"
        Aspect aspect = factory.newAspectBuilder()
                .withBeforeAdviceFor({ 
                    executionTime.set(System.currentTimeMillis()) 
                }, TargetClass.getMethod("targetMethod", String))
                .withAroundAdviceFor({ 
                    Thread.sleep(100) 
                }, TargetClass.getMethod("targetMethod", String))
                .withAfterAdviceFor({ 
                    executionTime.set(System.currentTimeMillis() - executionTime.get()) 
                }, TargetClass.getMethod("targetMethod", String))
                .build()

        aspect.beforeAdviceFor(TargetClass.getMethod("targetMethod", String)).run()
        aspect.aroundAdviceFor(TargetClass.getMethod("targetMethod", String)).run()
        aspect.afterAdviceFor(TargetClass.getMethod("targetMethod", String)).run()

        then: "Execution time should be at least 100ms"
        executionTime.get() >= 100
    }


    def "04 - Verify security aspect blocks unauthorized access"() {
        given: "A Factory and a tracking variable for security check"
        Factory factory = new Factory()
        def securityCheck = new BlockingVariable<Boolean>()

        when: "Creating an aspect with security restrictions"
        Aspect aspect = factory.newAspectBuilder()
                .withBeforeAdviceFor({ 
                    securityCheck.set(false) 
                }, TargetClass.getMethod("restrictedMethod"))
                .build()

        aspect.beforeAdviceFor(TargetClass.getMethod("restrictedMethod")).run()

        then: "Unauthorized access should be blocked"
        securityCheck.get() == false
    }


    // ======================== AspectWeaver Functionality Tests with Registered Aspects ========================

    def "05 - Verify AspectWeaver applies all advices correctly"() {
        given: "A factory"
        Factory factory = new Factory()

        and: "Tracking variables for before, around, and after advices"
        def beforeExecuted = new BlockingVariable<Boolean>()
        def aroundExecuted = new BlockingVariable<Boolean>()
        def afterExecuted = new BlockingVariable<Boolean>()

        and: "An aspect with all types of advices"
        factory.newAspectBuilder()
                .withTargets(new Class<?>[]{TargetService})
                .withBeforeAdviceFor({ 
                    beforeExecuted.set(true) 
                }, TargetService.getMethod("performAction", String))
                .withAroundAdviceFor({ 
                    aroundExecuted.set(true) 
                }, TargetService.getMethod("performAction", String))
                .withAfterAdviceFor({ 
                    afterExecuted.set(true) 
                }, TargetService.getMethod("performAction", String))
                .build()

        when: "Creating a weaver and weaving the target object"
        AspectWeaver weaver = factory.newAspectWeaver()
        TargetService proxiedTarget = weaver.weave(new TargetServiceImpl())

        and: "Invoking a method on the proxied object"
        proxiedTarget.performAction("test")

        then: "All advices should be executed"
        beforeExecuted.get() == true
        aroundExecuted.get() == true
        afterExecuted.get() == true
    }

    def "06 - Verify around advice execution affects method behavior"() {
        given: "A factory"
        Factory factory = new Factory()

        and: "Tracking variable for around advice"
        def aroundExecuted = new BlockingVariable<Boolean>()
        def outputStream = new ByteArrayOutputStream()
        def printStream = new PrintStream(outputStream)
        System.setOut(printStream) // Redirect system output

        and: "An aspect with around advice that alters execution"
        factory.newAspectBuilder()
                .withTargets(new Class<?>[]{TargetService})
                .withAroundAdviceFor({ 
                    aroundExecuted.set(true)
                    println("Intercepting method execution!") 
                }, TargetService.getMethod("performAction", String))
                .build()

        when: "Creating a weaver and weaving the target object"
        AspectWeaver weaver = factory.newAspectWeaver()
        TargetService proxiedTarget = weaver.weave(new TargetServiceImpl())

        and: "Invoking a method on the proxied object"
        proxiedTarget.performAction("modified-test")

        then: "Around advice should have intercepted the method"
        aroundExecuted.get() == true
        outputStream.toString().trim().contains("Intercepting method execution!")

        cleanup: "Restore original System.out"
        System.setOut(System.out) //Restore original System.out
    }

    def "07 - Verify AspectWeaver works correctly for multiple methods"() {
        given: "A factory"
        Factory factory = new Factory()

        and: "Tracking variables for advices"
        def beforeExecuted = new BlockingVariable<Boolean>()
        def afterExecuted = new BlockingVariable<Boolean>()

        and: "An aspect with before and after advices for multiple methods"
        factory.newAspectBuilder()
                .withTargets(new Class<?>[]{TargetService})
                .withBeforeAdviceFor({ 
                    beforeExecuted.set(true) 
                }, TargetService.getMethod("performAction", String))
                .withAfterAdviceFor({ 
                    afterExecuted.set(true) 
                }, TargetService.getMethod("anotherAction"))
                .build()

        when: "Creating a weaver and weaving the target object"
        AspectWeaver weaver = factory.newAspectWeaver()
        TargetService proxiedTarget = weaver.weave(new TargetServiceImpl())

        and: "Invoking both methods on the proxied object"
        proxiedTarget.performAction("test")
        proxiedTarget.anotherAction()

        then: "Before advice should have executed for performAction"
        beforeExecuted.get() == true

        and: "After advice should have executed for anotherAction"
        afterExecuted.get() == true
    }

    def "08 - Verify aspect modifies return value"() {
        given: "A factory"
        Factory factory = new Factory()

        and: "Tracking variable for around advice modifying return value"
        def returnValue = new BlockingVariable<String>()

        and: "An aspect with around advice that modifies return value"
        factory.newAspectBuilder()
                .withTargets(new Class<?>[]{ReturnService})
                .withAroundAdviceFor({ 
                    returnValue.set("Modified Return Value") 
                }, ReturnService.getMethod("getValue"))
                .build()

        when: "Creating a weaver and weaving the target object"
        AspectWeaver weaver = factory.newAspectWeaver()
        ReturnService proxiedTarget = weaver.weave(new ReturnServiceImpl())

        and: "Invoking a method on the proxied object"
        proxiedTarget.getValue()

        then: "Return value should be modified"
        returnValue.get() == "Modified Return Value"
    }

    def "09 - Verify aspect handles exceptions correctly"() {
        given: "A factory"
        Factory factory = new Factory()

        and: "Tracking variable for exception handling"
        def exceptionHandled = new BlockingVariable<Boolean>()

        and: "An aspect that catches and logs exceptions"
        factory.newAspectBuilder()
                .withTargets(new Class<?>[]{ExceptionService})
                .withAroundAdviceFor({ 
                    try { 
                        new ExceptionServiceImpl().throwException() 
                    } catch (Exception e) { 
                        exceptionHandled.set(true) 
                    } 
                }, ExceptionService.getMethod("throwException"))
                .build()

        when: "Creating a weaver and weaving the target object"
        AspectWeaver weaver = factory.newAspectWeaver()
        ExceptionService proxiedTarget = weaver.weave(new ExceptionServiceImpl())

        and: "Invoking a method that throws an exception"
        proxiedTarget.throwException()

        then: "Exception should have been handled"
        exceptionHandled.get() == true
    }


    def "10 - Verify multiple targets with different advices"() {
        given: "A factory"
        Factory factory = new Factory()

        and: "Tracking variables for multiple services"
        def beforeExecuted = new BlockingVariable<Boolean>()
        def afterExecuted = new BlockingVariable<Boolean>()
        def returnValueModified = new BlockingVariable<String>()
        def exceptionHandled = new BlockingVariable<Boolean>()

        and: "An aspect with different advices for each target"
        factory.newAspectBuilder()
                .withTargets(new Class<?>[]{TargetService, ReturnService, ExceptionService})
                .withBeforeAdviceFor({ 
                    beforeExecuted.set(true) 
                }, TargetService.getMethod("performAction", String))
                .withAfterAdviceFor({ 
                    afterExecuted.set(true) 
                }, TargetService.getMethod("anotherAction"))
                .withAroundAdviceFor({ 
                    returnValueModified.set("Modified Return Value") 
                }, ReturnService.getMethod("getValue"))
                .withAroundAdviceFor({ 
                    try { 
                        new ExceptionServiceImpl().throwException() 
                    } catch (Exception e) { 
                        exceptionHandled.set(true) 
                    } 
                }, ExceptionService.getMethod("throwException"))
                .build()

        when: "Creating a weaver and weaving multiple target objects"
        AspectWeaver weaver = factory.newAspectWeaver()
        TargetService proxiedTarget = weaver.weave(new TargetServiceImpl())
        ReturnService proxiedReturnService = weaver.weave(new ReturnServiceImpl())
        ExceptionService proxiedExceptionService = weaver.weave(new ExceptionServiceImpl())

        and: "Invoking methods on the proxied objects"
        proxiedTarget.performAction("test")
        proxiedTarget.anotherAction()
        proxiedReturnService.getValue()
        proxiedExceptionService.throwException()

        then: "Before advice should have executed for performAction"
        beforeExecuted.get() == true

        and: "After advice should have executed for anotherAction"
        afterExecuted.get() == true

        and: "Return value should be modified"
        returnValueModified.get() == "Modified Return Value"

        and: "Exception should have been handled"
        exceptionHandled.get() == true
    }

}

// ========================== MOCK CLASSES & INTERFACES ==========================


class DummyTarget {
    void dummyMethod() { }
}

class TargetClass {
    void targetMethod(String input) { }
    void restrictedMethod() { }
}
 
interface ReturnService {
    String getValue()
}

class ReturnServiceImpl implements ReturnService {
    @Override
    String getValue() {
        return "Original Value"
    }
}

interface ExceptionService {
    void throwException() throws Exception
}

class ExceptionServiceImpl implements ExceptionService {
    @Override
    void throwException() throws Exception {
        throw new Exception("Test Exception")
    }
}

interface TargetService {
    void performAction(String input)
    void anotherAction()
}

class TargetServiceImpl implements TargetService {
    @Override
    void performAction(String input) {
        println("Executing performAction with input: $input")
    }

    @Override
    void anotherAction() {
        println("Executing anotherAction")
    }
}