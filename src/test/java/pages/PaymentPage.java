package pages;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PaymentPage {
    private WebDriver driver;

    public PaymentPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@class='payment__cc']//div[2]//input[1]")
    private WebElement cvvCode;

    @FindBy(xpath = "//div[@class='payment__info']//div[3]//div[1]//input[1]")
    private WebElement NameOnCard;

    @FindBy(xpath = "//input[@placeholder='Select Country']")
    private WebElement countryInput;

    @FindBy(xpath = "//section[@class='ta-results list-group ng-star-inserted']//button")
    private List<WebElement> countryOptions;

    @FindBy(xpath = "//a[normalize-space()='Place Order']")
    private WebElement placeOrderButton;

    public void fillPaymentDetailsAndPlaceOrder(String cvv, String nameOnCard, String country) {
        cvvCode.sendKeys(cvv);
        NameOnCard.sendKeys(nameOnCard);
        countryInput.sendKeys("india");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfAllElements(countryOptions));

        for (WebElement option : countryOptions) {
            if (option.getText().contains("India")) {
                option.click();
                break; // Exit the loop once "India" is clicked
            }
        }

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", placeOrderButton);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", placeOrderButton);
    }
}
