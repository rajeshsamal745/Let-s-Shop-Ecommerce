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

public class HomePage {
    private WebDriver driver;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "(//button[contains(text(), 'Add To Cart')])[1]")
    private WebElement addToCartButton;

    @FindBy(xpath = "//button[@routerlink='/dashboard/cart']")
    private WebElement cartLink;

    @FindBy(xpath = "//button[normalize-space()='HOME']")
    private WebElement homeLink;

    @FindBy(xpath = "//button[@routerlink='/dashboard/myorders']")
    private WebElement myOrdersLink;

    @FindBy(xpath = "//div[@class='card-body']//b")
    private List<WebElement> productNames;

    @FindBy(xpath = "//button[contains(text(), 'Add To Cart')]")
    private List<WebElement> addToCartButtons;

    public void addProductToCart() {
        // Wait for the cart link to be clickable
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton));
        addToCartButton.click();
    }

    public void addProductNamesToCart(String productName) throws InterruptedException {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfAllElements(productNames));
        boolean productFound = false;

        // Iterate through all product names
        for (int i = 0; i < productNames.size(); i++) {
            String currentProductName = productNames.get(i).getText().trim();

            // If the product matches the desired name, click its "Add To Cart" button
            if (currentProductName.equalsIgnoreCase(productName)) {
                Thread.sleep(3000);
                addToCartButtons.get(i).click();
                System.out.println("Added product: " + productName + " to cart.");
                productFound = true;
                break;
            }
        }

        // If the product is not found, throw an exception
        if (!productFound) {
            throw new RuntimeException("Product not found: " + productName);
        }

    }

    public void navigateToCart() {

        // Wait for any overlays or popups to disappear
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(cartLink));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cartLink);
        try {
            cartLink.click();
        } catch (Exception e) {
            // If the standard click fails, use JavaScript to perform the click
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cartLink);
        }

    }

    public void navigateToOrdersPage() {

        // Wait for any overlays or popups to disappear
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(myOrdersLink));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", myOrdersLink);
        try {
            myOrdersLink.click();
        } catch (Exception e) {
            // If the standard click fails, use JavaScript to perform the click
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", myOrdersLink);
        }

    }
}
