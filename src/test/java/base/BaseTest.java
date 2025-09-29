package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;
import utils.ExtentReportUtility;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class BaseTest {
    protected WebDriver driver;
    protected Properties properties;
    private boolean enableReporting = true; // Default: Reporting is enabled

    /**
     * Enable or disable reporting for this test class.
     *
     * @param enableReporting True to enable reporting, false to disable.
     */

    public void setEnableReporting(boolean enableReporting) {
        this.enableReporting = enableReporting;
    }

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp() throws IOException {

        // Load the properties file
        properties = new Properties();
        FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
        properties.load(fis);

        // Read browser and app URL from the properties file
        String browser = properties.getProperty("browser", "chrome");
        String appUrl = properties.getProperty("app.url");
        // Initialize Extent Reports only if reporting is enabled
        ExtentReportUtility.initializeReport(enableReporting);

        // Start a new test in Extent Reports
        ExtentReportUtility.createTest("Test: " + browser);

        // Initialize WebDriver based on the browser parameter
        // Set up WebDriver based on the browser property
        if (browser.equalsIgnoreCase("chrome")) {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        } else if (browser.equalsIgnoreCase("edge")) {
            WebDriverManager.edgedriver().setup();
            driver = new EdgeDriver();
        } else {
            throw new RuntimeException("Unsupported browser: " + browser);
        }

        driver.manage().window().maximize();
        driver.get(appUrl);

        // Zoom out the page after the URL is loaded
        zoomOutPage(0.65);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        // Log test status in Extent Reports only if reporting is enabled
        if (enableReporting) {
            if (result.getStatus() == ITestResult.FAILURE) {
                ExtentReportUtility.logStep(com.aventstack.extentreports.Status.FAIL, "Test Failed: " + result.getName());
                ExtentReportUtility.captureAndAttachScreenshot(driver, result.getName());
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                ExtentReportUtility.logStep(com.aventstack.extentreports.Status.PASS, "Test Passed: " + result.getName());
            } else if (result.getStatus() == ITestResult.SKIP) {
                ExtentReportUtility.logStep(com.aventstack.extentreports.Status.SKIP, "Test Skipped: " + result.getName());
            }

            // Flush Extent Reports
            ExtentReportUtility.flushReport();
        }

        // Close the browser after the test
        if (driver != null) {
            driver.quit();
        }

    }

    private void zoomOutPage(double zoomLevel) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.body.style.zoom='" + zoomLevel + "'");
    }
}