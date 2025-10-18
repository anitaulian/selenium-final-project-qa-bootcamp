package core;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;

public class TestListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        new File("./reports").mkdirs();
        new File("./reports/screenshots").mkdirs();

        ExtentSparkReporter reporter = new ExtentSparkReporter("./reports/extent-report.html");
        reporter.config().setReportName("TestNG Report");
        reporter.config().setDocumentTitle("Extent Report");

        extent = new ExtentReports();
        extent.attachReporter(reporter);
    }

    @Override
    public void onTestStart(ITestResult result) {
        testThread.set(extent.createTest(result.getMethod().getMethodName()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        testThread.get().pass("Test passed");
        testThread.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        try {
            if (driver == null) {
                testThread.get().fail("Driver null").fail(result.getThrowable());
                return;
            }
            String fileName = result.getMethod().getMethodName() + "_" + System.currentTimeMillis() + ".png";
            String path = System.getProperty("user.dir") + "/reports/screenshots/" + fileName;

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, new File(path));

            testThread.get().fail(result.getThrowable()).addScreenCaptureFromPath(path);
            System.out.println("[Listener] Screenshot saved: " + path);
        } catch (IOException e) {
            testThread.get().fail("Save screenshot failed: " + e.getMessage());
        } finally {
            testThread.remove();
        }
    }

    @Override public void onTestFailedWithTimeout(ITestResult r) { onTestFailure(r); }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (result.getThrowable() != null) testThread.get().skip(result.getThrowable());
        else testThread.get().skip("Test skipped");
        testThread.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) extent.flush();
        testThread.remove();
    }
}

