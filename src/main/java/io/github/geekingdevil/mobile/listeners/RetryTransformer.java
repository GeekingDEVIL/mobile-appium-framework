package io.github.geekingdevil.mobile.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/** Attaches {@link RetryAnalyzer} to every test so no one has to remember the annotation attribute. */
public class RetryTransformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor constructor, Method method) {
        if (annotation.getRetryAnalyzerClass() == null
                || annotation.getRetryAnalyzerClass().getName().contains("DisabledRetryAnalyzer")) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
