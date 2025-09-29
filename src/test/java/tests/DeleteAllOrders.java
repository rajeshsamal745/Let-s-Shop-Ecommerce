package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.YourOrdersPage;


public class DeleteAllOrders extends BaseTest {

    @Test(groups = {"smoke", "regression"},
            dependsOnMethods = {
                    "tests.EndToEndShopping.testEndToEndFlow",
                    "tests.ShoppingTest.testEndToEndShoppingFlow"
            })
    public void testDeleteAllOrders() throws InterruptedException {
        // Step 1: Navigate to Login Page
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("ratnakarsamal49@gmail.com", "Ratnakar@62");

        // Step 2: Navigate to YourOrdersPage
        HomePage homePage = new HomePage(driver);
        homePage.navigateToOrdersPage();
        Thread.sleep(2000);

        // Step 3: Delete all orders
        YourOrdersPage ordersPage = new YourOrdersPage(driver);
        ordersPage.deleteAllOrders();

        // Step 4: Verify that no orders remain
        Assert.assertTrue(ordersPage.isNoOrdersMessageDisplayed(), "No Orders message is not displayed.");
    }

}
