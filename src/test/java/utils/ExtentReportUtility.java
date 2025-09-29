package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentReportUtility {
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    private static boolean isEnabled = true; // Default: Reporting is enabled

    /**
     * Initialize Extent Reports.
     */
    public static void initializeReport(boolean enableReporting) {
        isEnabled = enableReporting;

        if (isEnabled && extent == null) {
            createDirectory("target/extent-reports");

            String timeStamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date());
            String reportPath = "target/extent-reports/extent-report-" + timeStamp + ".html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            // Configure Extent Reports
            sparkReporter.config().setDocumentTitle("E-commerce Shopping Test Report");
            sparkReporter.config().setReportName("Automation Test Results");
        }
    }

    /**
     * Create a new test in Extent Reports.
     *
     * @param testName The name of the test.
     */
    public static void createTest(String testName) {
        if (isEnabled) {
            ExtentTest test = extent.createTest(testName);
            extentTest.set(test);
        }
    }

    /**
     * Log a step in Extent Reports.
     *
     * @param status The status of the step (PASS, FAIL, SKIP, INFO).
     * @param message The message to log.
     */
    public static void logStep(Status status, String message) {
        if (isEnabled) {
            extentTest.get().log(status, message);
        }
    }

    /**
     * Capture a screenshot and attach it to Extent Reports.
     *
     * @param driver The WebDriver instance.
     * @param screenshotName The name of the screenshot.
     */
    public static void captureAndAttachScreenshot(WebDriver driver, String screenshotName) {
        if (isEnabled) {
            try {
                createDirectory("target/screenshots");

                File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                String screenshotPath = "target/screenshots/" + screenshotName + ".png";
                FileUtils.copyFile(screenshotFile, new File(screenshotPath));
                extentTest.get().addScreenCaptureFromPath(screenshotPath);
            } catch (IOException e) {
                System.err.println("Failed to capture or attach screenshot: " + e.getMessage());
            }
        }
    }

    /**
     * Flush Extent Reports to save the report.
     */
    public static void flushReport() {
        if (isEnabled && extent != null) {
            extent.flush();
        }
    }

    /**
     * Helper method to create a directory if it doesn't exist.
     *
     * @param directoryPath The path of the directory to create.
     */
    private static void createDirectory(String directoryPath) {
        Path path = Paths.get(directoryPath);
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
                System.out.println("Created directory: " + directoryPath);
            } catch (IOException e) {
                System.err.println("Failed to create directory: " + directoryPath);
                e.printStackTrace();
            }
        }
    }
}