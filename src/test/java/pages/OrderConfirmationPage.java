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

public class OrderConfirmationPage {

    private WebDriver driver;

    public OrderConfirmationPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//label[@class='ng-star-inserted']")
    private WebElement orderId;

    public List<String> getAllOrderIds() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> orderLabels = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//td[@class='em-spacer-1']//label[contains(@class, 'ng-star-inserted')]")));

        List<String> orderIds = new ArrayList<>();
        for (WebElement label : orderLabels) {
            String orderId = label.getText().trim();
            // Remove unwanted characters like '|' and spaces
            orderId = orderId.replaceAll("[^a-zA-Z0-9]", "").trim();
            if (!orderId.isEmpty()) {
                orderIds.add(orderId);
            }
        }

        return orderIds;
    }
}
