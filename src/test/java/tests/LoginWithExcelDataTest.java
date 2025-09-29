package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import base.BaseTest;
import pages.LoginPage;
import utils.ExcelReader;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class LoginWithExcelDataTest extends BaseTest {

    @DataProvider(name = "loginData")
    public Object[][] provideLoginData() throws IOException {
        List<Object[]> data = ExcelReader.readLoginData("src/test/resources/LoginData.xlsx");
        return data.toArray(new Object[data.size()][]);
    }

    @Test(dataProvider = "loginData", groups = {"sanity"})
    public void testLoginWithDifferentCredentials(String email, String password) {
        // Navigate to the login page
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(email, password);

        // Wait for the dashboard page to load by checking the title
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.titleContains("Let's Shop"));

        // Verify successful login by checking the page title
        String expectedTitle = "Let's Shop"; // Replace with the actual title of the dashboard page
        String actualTitle = driver.getTitle();
        Assert.assertTrue(actualTitle.contains(expectedTitle), "Login failed for user: " + email);
        System.out.println("Successfully logged in with email: " + email);
    }
}