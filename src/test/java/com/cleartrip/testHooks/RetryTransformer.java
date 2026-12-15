package com.cleartrip.testHooks;

import org.testng.*;
import org.testng.annotations.*;
import java.lang.reflect.*;

/**
 * Gives every @Test the RetryAnalyzer, so no test has to name it.
 * Annotation transformers are ignored in @Listeners: this one is registered in testng.xml.
 */
public class RetryTransformer implements IAnnotationTransformer {
    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
