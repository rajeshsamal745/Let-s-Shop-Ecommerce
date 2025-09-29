package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class YourOrdersPage {
    private WebDriver driver;

    public YourOrdersPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//table/tbody/tr[1]/th[1]")
    private WebElement latestOrderId;

    @FindBy(xpath = "//button[contains(text(), 'Delete')]")
    private List<WebElement> deleteButtons;

    @FindBy(xpath = "//div[contains(text(), 'You have No Orders to show at this time.')]")
    private WebElement noOrdersMessage;


    public String getLatestOrderId() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10)); // Adjust timeout as needed
        wait.until(ExpectedConditions.visibilityOf(latestOrderId));
        return latestOrderId.getText();
    }
    public List<String> getAllOrderIds() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> orderRows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//table[@class='table table-bordered table-hover ng-star-inserted']//tr[@class='ng-star-inserted']")));

        List<String> orderIds = new ArrayList<>();
        for (WebElement row : orderRows) {
            WebElement orderIdCell = row.findElement(By.xpath(".//th[@scope='row']"));
            String orderId = orderIdCell.getText().trim();
            // Remove unwanted characters like '|' and spaces
            orderId = orderId.replaceAll("[^a-zA-Z0-9]", "").trim();
            if (!orderId.isEmpty()) {
                orderIds.add(orderId);
            }
        }

        return orderIds;
    }
    public void deleteAllOrders() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        while (true) {
            // Check if any delete buttons are present
            List<WebElement> deleteButtons = driver.findElements(By.xpath("//button[contains(text(), 'Delete')]"));

            // If no delete buttons are found, exit the loop
            if (deleteButtons.isEmpty()) {
                System.out.println("No orders found. Nothing to delete.");
                break;
            }

            System.out.println("Found " + deleteButtons.size() + " order(s). Deleting all...");

            // Iterate through each Delete button and click it
            for (WebElement deleteButton : deleteButtons) {
                try {
                    deleteButton.click();
                    // Wait for the DOM to update after deletion
                    wait.until(ExpectedConditions.stalenessOf(deleteButton));
                } catch (Exception e) {
                    System.out.println("Failed to delete an order. Skipping...");
                    // Continue with the next order
                }
            }
        }

        System.out.println("All orders deleted successfully.");
    }

    public boolean isNoOrdersMessageDisplayed() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(noOrdersMessage));
            return noOrdersMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

}
