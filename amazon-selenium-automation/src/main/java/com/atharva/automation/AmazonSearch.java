package com.atharva.automation;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AmazonSearch {

    public static void main(String[] args) {

        WebDriver driver = new ChromeDriver();

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            driver.manage().window().maximize();

            // Step 1: Open Amazon
            driver.get("https://www.amazon.in");

            // Step 2: Search product
            WebElement searchBox = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("twotabsearchtextbox")
                    )
            );

            searchBox.clear();
            searchBox.sendKeys("durex condom");

            WebElement searchButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.id("nav-search-submit-button")
                    )
            );

            searchButton.click();

            // Step 3: Wait for search result cards
            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("[data-component-type='s-search-result']")
                    )
            );

            System.out.println("Search results loaded.");

            // Step 4: Save old tabs before clicking product
            Set<String> oldTabs = driver.getWindowHandles();

            // Step 5: Click first visible product
            clickFirstVisibleProduct(driver, wait, js);

            // Step 6: Wait for new tab to open
            wait.until(driver1 ->
                    driver1.getWindowHandles().size() > oldTabs.size()
            );

            // Step 7: Switch to new product tab
            switchToNewTab(driver, oldTabs);

            System.out.println("Switched to product tab.");
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // Step 8: Wait for product page title
            WebElement productTitle = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("productTitle")
                    )
            );

            System.out.println("Opened product: " + productTitle.getText());

            // Step 9: Try to select quantity as 1
            selectQuantityAsOne(driver, wait);

            // Step 10: Click Add to Cart
            clickAddToCart(driver, wait, js);

            // Step 11: Go to cart
            goToCart(driver, wait, js);

            // Step 12: Click Proceed to Buy
            clickProceedToBuy(driver, wait, js);

            // Step 13: Sign in using config.properties
            signInToAmazon(driver, wait);

            System.out.println("Email and password submitted.");
            System.out.println("Stop here if Amazon asks for OTP, CAPTCHA, payment, CVV, UPI, or final order placement.");

        } catch (Exception exception) {

            System.out.println("Automation failed: " + exception.getMessage());

        } finally {

            // Keep browser open so you can check the result.
            // After testing, uncomment this line:
            // driver.quit();
        }
    }

    private static void clickFirstVisibleProduct(
            WebDriver driver,
            WebDriverWait wait,
            JavascriptExecutor js
    ) throws InterruptedException {

        List<WebElement> productCards = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector("[data-component-type='s-search-result']")
                )
        );

        System.out.println("Total product cards found: " + productCards.size());

        boolean clickedFirstProduct = false;

        for (WebElement card : productCards) {

            if (!card.isDisplayed()) {
                continue;
            }

            List<WebElement> productLinks = card.findElements(
                    By.cssSelector("a[href*='/dp/']")
            );

            if (productLinks.isEmpty()) {
                continue;
            }

            WebElement firstProductLink = productLinks.get(0);

            js.executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});",
                    firstProductLink
            );

            Thread.sleep(5000);

            System.out.println("Clicking first visible product.");

            js.executeScript(
                    "arguments[0].click();",
                    firstProductLink
            );

            clickedFirstProduct = true;
            break;
        }

        if (!clickedFirstProduct) {
            throw new RuntimeException("No visible product link found.");
        }
    }

    private static void switchToNewTab(
            WebDriver driver,
            Set<String> oldTabs
    ) {

        for (String tab : driver.getWindowHandles()) {
            if (!oldTabs.contains(tab)) {
                driver.switchTo().window(tab);
                return;
            }
        }

        throw new RuntimeException("New product tab was not found.");
    }

    private static void selectQuantityAsOne(
            WebDriver driver,
            WebDriverWait wait
    ) {

        try {
            WebElement quantityDropdown = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.id("quantity")
                    )
            );

            Select quantitySelect = new Select(quantityDropdown);

            quantitySelect.selectByValue("2");

            System.out.println("Quantity selected as 2.");

        } catch (Exception quantityException) {

            System.out.println(
                    "Quantity 2 could not be selected. Amazon may have minimum quantity rules."
            );
        }
    }

    private static void clickAddToCart(
            WebDriver driver,
            WebDriverWait wait,
            JavascriptExecutor js
    ) throws InterruptedException {

        WebElement addToCartButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("add-to-cart-button")
                )
        );

        js.executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                addToCartButton
        );

        Thread.sleep(5000);

        js.executeScript(
                "arguments[0].click();",
                addToCartButton
        );

        System.out.println("Clicked Add to Cart.");

        Thread.sleep(5000);
    }

    private static void goToCart(
            WebDriver driver,
            WebDriverWait wait,
            JavascriptExecutor js
    ) {

        WebElement cartButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("nav-cart")
                )
        );

        js.executeScript(
                "arguments[0].click();",
                cartButton
        );

        System.out.println("Opened cart.");
    }

    private static void clickProceedToBuy(
            WebDriver driver,
            WebDriverWait wait,
            JavascriptExecutor js
    ) throws InterruptedException {

        WebElement proceedToBuyButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.name("proceedToRetailCheckout")
                )
        );

        js.executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                proceedToBuyButton
        );

        Thread.sleep(5000);

        js.executeScript(
                "arguments[0].click();",
                proceedToBuyButton
        );

        System.out.println("Clicked Proceed to Buy.");
    }

    private static void signInToAmazon(
            WebDriver driver,
            WebDriverWait wait
    ) throws IOException {

        Properties properties = loadConfig();

        String email = properties.getProperty("amazon.email");
        String password = properties.getProperty("amazon.password");

        if (email == null || email.isBlank()) {
            throw new RuntimeException("Amazon email is missing in config.properties");
        }

        if (password == null || password.isBlank()) {
            throw new RuntimeException("Amazon password is missing in config.properties");
        }

        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='email'], input#ap_email, input#ap_email_login")
                )
        );

        emailInput.clear();
        emailInput.sendKeys(email);

        WebElement continueButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("input[type='submit']")
                )
        );

        continueButton.click();

        WebElement passwordInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("ap_password")
                )
        );

        passwordInput.clear();
        passwordInput.sendKeys(password);

        WebElement signInButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("signInSubmit")
                )
        );

        signInButton.click();

         
    }

    private static Properties loadConfig() throws IOException {

        Properties properties = new Properties();

        FileInputStream fileInputStream =
                new FileInputStream("src/main/resources/config.properties");

        properties.load(fileInputStream);

        fileInputStream.close();

        return properties;

        

        
    }
    
}

