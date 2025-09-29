package tests;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import base.BaseTest;
import pages.*;
import utils.ShoppingExcel;

import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EndToEndShopping extends BaseTest {

    @DataProvider(name = "shoppingData")
    public Object[][] provideShoppingData() throws IOException {
        List<Object[]> data = ShoppingExcel.readShoppingData("src/test/resources/ShoppingData.xlsx");
        return data.toArray(new Object[data.size()][]);
    }

    @Test(dataProvider = "shoppingData", groups = {"smoke", "regression"})
    public void testEndToEndFlow(String email, String password, String productName,
                                 String nameOnCard, String cvv, String country) throws InterruptedException {

        // Enable reporting for this test
        setEnableReporting(true);

        // Step 1: Navigate to Login Page and log in
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(email, password);

        // Wait for the dashboard page to load by checking the title
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.titleContains("Let's Shop"));

        // Step 2: Add product(s) to cart
        HomePage homePage = new HomePage(driver);
        String[] productNames = productName.split(","); // Split by comma for multiple products

        for (String product : productNames) {
            homePage.addProductNamesToCart(product.trim()); // Trim to remove extra spaces
        }

        // Step 3: Navigate to Cart and proceed to checkout
        homePage.navigateToCart();
        MyCartPage cartPage = new MyCartPage(driver);
        cartPage.proceedToCheckout();

        // Step 4: Fill payment details and place the order
        PaymentPage paymentPage = new PaymentPage(driver);
        paymentPage.fillPaymentDetailsAndPlaceOrder(nameOnCard, cvv, country);

        // Step 5: Verify Order Confirmation Page
        OrderConfirmationPage orderConfirmationPage = new OrderConfirmationPage(driver);
        List<String> confirmationOrderIds = orderConfirmationPage.getAllOrderIds();
        System.out.println("Order IDs from Order Confirmation Page: " + confirmationOrderIds);

        // Step 6: Navigate to Orders Page and verify the order IDs match
        homePage.navigateToOrdersPage();
        YourOrdersPage ordersPage = new YourOrdersPage(driver);
        List<String> ordersPageOrderIds = ordersPage.getAllOrderIds();
        System.out.println("Order IDs from Your Orders Page: " + ordersPageOrderIds);

        // Filter the Your Orders Page IDs to match the number of products added
        List<String> filteredOrderIds = ordersPageOrderIds.subList(0, confirmationOrderIds.size());

        // Convert lists to sets for comparison
        Set<String> confirmationOrderSet = new HashSet<>(confirmationOrderIds);
        HashSet<String> filteredOrderSet = new HashSet<>(filteredOrderIds);

        // Assert that both sets contain the same order IDs
        Assert.assertEquals(filteredOrderSet, confirmationOrderSet, "Order IDs do not match.");
    }
}