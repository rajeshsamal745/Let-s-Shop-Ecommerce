package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ShoppingTest extends BaseTest {


    @Test(invocationCount = 1, groups = {"smoke", "regression"})
    public void testEndToEndShoppingFlow() {

        // Step 1: Navigate to Login Page
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("ratnakarsamal49@gmail.com", "Ratnakar@62");

        // Step 2: Add product to cart
        HomePage homePage = new HomePage(driver);
        homePage.addProductToCart();

        // Step 3: Navigate to Cart and proceed to checkout
        homePage.navigateToCart();
        MyCartPage cartPage = new MyCartPage(driver);
        cartPage.proceedToCheckout();

        // Step 4: Fill payment details and place the order
        PaymentPage paymentPage = new PaymentPage(driver);
        paymentPage.fillPaymentDetailsAndPlaceOrder("625", "Ratnakar Samal", "India");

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
        Set<String> filteredOrderSet = new HashSet<>(filteredOrderIds);

        // Assert that both sets contain the same order IDs
        Assert.assertEquals(filteredOrderSet, confirmationOrderSet, "Order IDs do not match.");
    }
}
