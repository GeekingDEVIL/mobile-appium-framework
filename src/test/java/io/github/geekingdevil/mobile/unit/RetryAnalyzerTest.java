package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.listeners.RetryAnalyzer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;
import org.testng.ITestResult;
import org.testng.annotations.Test;

public class RetryAnalyzerTest {

    private static RetryAnalyzer analyzer(int max) {
        try {
            Constructor<RetryAnalyzer> ctor = RetryAnalyzer.class.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(max);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    /** A minimal ITestResult: TestNG's own implementation is internal and changes between versions. */
    private static ITestResult failure(String name, Throwable cause) {
        return (ITestResult) Proxy.newProxyInstance(ITestResult.class.getClassLoader(), new Class<?>[] {ITestResult.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getName" -> name;
                    case "getThrowable" -> cause;
                    case "getStatus" -> ITestResult.FAILURE;
                    case "toString" -> "ITestResult[" + name + "]";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                });
    }

    @Test
    public void retriesExactlyTheConfiguredNumberOfTimes() {
        RetryAnalyzer analyzer = analyzer(2);
        ITestResult failure = failure("flaky", new AssertionError("boom"));
        assertThat(analyzer.retry(failure)).isTrue();
        assertThat(analyzer.retry(failure)).isTrue();
        assertThat(analyzer.retry(failure)).isFalse();
        assertThat(analyzer.attempts()).isEqualTo(2);
    }

    @Test
    public void zeroOrNegativeMeansNoRetry() {
        assertThat(analyzer(0).retry(failure("a", null))).isFalse();
        assertThat(analyzer(-5).retry(failure("b", null))).isFalse();
    }
}
