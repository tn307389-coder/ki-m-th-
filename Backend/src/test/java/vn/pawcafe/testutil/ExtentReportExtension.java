package vn.pawcafe.testutil;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

/**
 * JUnit 5 extension that records every test into one Extent HTML report at
 * target/extent-report/ExtentReport.html. Registered automatically through
 * META-INF/services so it applies to both API tests and Selenium tests.
 */
public class ExtentReportExtension implements TestWatcher {

    private static ExtentReports extent;

    private static synchronized ExtentReports extent() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report/ExtentReport.html");
            spark.config().setReportName("PawCafé Automation Test");
            spark.config().setDocumentTitle("PawCafé - JUnit 5 + Selenium");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "PawCafé");
            extent.setSystemInfo("Framework", "JUnit 5 + MockMvc + Selenium");
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    extent.flush();
                } catch (Exception ignored) {
                }
            }));
        }
        return extent;
    }

    private static String name(ExtensionContext ctx) {
        return ctx.getTestClass().map(c -> c.getSimpleName()).orElse("Test")
                + " :: " + ctx.getDisplayName();
    }

    @Override
    public void testSuccessful(ExtensionContext ctx) {
        ExtentTest t = extent().createTest(name(ctx));
        t.pass("Passed");
    }

    @Override
    public void testFailed(ExtensionContext ctx, Throwable cause) {
        ExtentTest t = extent().createTest(name(ctx));
        t.fail(cause);
    }

    @Override
    public void testAborted(ExtensionContext ctx, Throwable cause) {
        ExtentTest t = extent().createTest(name(ctx));
        t.skip("Aborted: " + (cause == null ? "" : cause.getMessage()));
    }

    @Override
    public void testDisabled(ExtensionContext ctx, Optional<String> reason) {
        ExtentTest t = extent().createTest(name(ctx));
        t.skip(reason.orElse("Disabled"));
    }
}
