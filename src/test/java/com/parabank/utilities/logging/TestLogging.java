package com.parabank.utilities.logging;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

public class TestLogging implements BeforeEachCallback, AfterEachCallback , TestWatcher {

    private static final Logger logger =  LogManager.getLogger(TestLogging.class);

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        logger.info("END: {}",context.getDisplayName());
        ThreadContext.clearMap();
    }

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        String name = context.getRequiredTestClass().getSimpleName() +"." + context.getRequiredTestMethod().getName();
        ThreadContext.put("testName", name);
        logger.info("START: {}",name);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        logger.info("SUCCESS: {}",context.getDisplayName());
    }

    @Override
    public void testAborted(ExtensionContext context, @Nullable Throwable cause) {
        logger.warn("ABORTED: {}",context.getDisplayName());
    }

    @Override
    public void testFailed(ExtensionContext context, @Nullable Throwable cause) {
        logger.error("FAILED: {}",context.getDisplayName());
    }
}
