package SauceDemoTestV_2;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class SauceDemoTest {
    ChromeDriver driver;
    WebDriverWait wait;
    ChromeOptions options;

    @BeforeClass
    public void beforeClass(){
        options=new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("-incognito");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popuo-bloking");

        driver=new ChromeDriver(options);
        wait=new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterClass
    public void afterClass(){
        driver.quit();
    }

    @BeforeMethod
    public void beforeMethod(Method method){
        System.out.println(method.getName() + " - started");
        driver.get("https://www.saucedemo.com/");
    }

    @AfterMethod
    public void afterMethod(ITestResult iTestResult){
        System.out.println(iTestResult.getMethod().getMethodName()+" -finished");
    }

    @Test
    public void loginTest() throws InterruptedException {
        WebElement username = driver.findElement(By.id("user-name"));
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.id("login-button"));

        username.clear();
        username.sendKeys("standard_user");
        password.clear();
        password.sendKeys("secret_sauce");
        loginBtn.click();

        By homePageTitle = (By.className("title"));
        String homePageTitleText =wait.until(ExpectedConditions.visibilityOfElementLocated(homePageTitle)).getText();

        Assert.assertEquals(homePageTitleText , "Products");

        List<WebElement> homePageItems = driver.findElements(By.className("inventory_item"));
        int homePageItemsCount = homePageItems.size();
        System.out.println("Home Page count is : "+homePageItemsCount);

        ArrayList<String> homePageItemsNameList = new ArrayList<>();
        ArrayList<String> homePageItemsPriceList = new ArrayList<>();

        for (int i = 0;i<homePageItems.size(); i++){
            System.out.println(homePageItems.get(i).findElement(By.className("inventory_item_name")).getText()+" - "+
                    homePageItems.get(i).findElement(By.className("inventory_item_price")).getText());

            homePageItemsNameList.add(homePageItems.get(i).findElement(By.className("inventory_item_name")).getText());
            homePageItemsPriceList.add(homePageItems.get(i).findElement(By.className("inventory_item_price")).getText());

            homePageItems.get(i).findElement(By.xpath("//button[contains(text() , 'Add to cart')]")).click();

        }

        System.out.println("----------------------------------------");

        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        String cartBadgeCount = cartBadge.getText();
        System.out.println("Cart Badge Count is : " + cartBadgeCount);

        Assert.assertEquals(String.valueOf(homePageItemsCount),cartBadgeCount);

        cartBadge.click();



        List<WebElement> cartPageItems = driver.findElements(By.className("cart_item"));
        int cartPageItemsCount = cartPageItems.size();
        System.out.println("Cart page items count is : "+cartPageItemsCount);

        ArrayList<String> cartPageItemNameList = new ArrayList<>();
        ArrayList<String> cartPageItemPriceList = new ArrayList<>();

        for (int i =0;i<cartPageItemsCount;i++){
            System.out.println(cartPageItems.get(i).findElement(By.className("inventory_item_name")).getText()+" - "+
                    cartPageItems.get(i).findElement(By.className("inventory_item_price")).getText());

            cartPageItemNameList.add(cartPageItems.get(i).findElement(By.className("inventory_item_name")).getText());
            cartPageItemPriceList.add(cartPageItems.get(i).findElement(By.className("inventory_item_price")).getText());

        }
        Assert.assertEquals(homePageItemsNameList,cartPageItemNameList);
        Assert.assertEquals(homePageItemsPriceList , cartPageItemPriceList);


        driver.findElement(By.id("checkout")).click();


        driver.findElement(By.id("first-name")).sendKeys("Tural");
        driver.findElement(By.id("last-name")).sendKeys("Ism");
        driver.findElement(By.id("postal-code")).sendKeys("AZ1000");
        driver.findElement(By.id("continue")).click();

        System.out.println("---------------------------------------------------------------------");

        double sumPrice=0;
        List<WebElement> checkoutPageItems = driver.findElements(By.className("cart_item"));
        int checkoutPageItemsCount = cartPageItems.size();
        System.out.println("Checkout page items count is : "+checkoutPageItemsCount);

        ArrayList<String> checkoutPageItemsNameList= new ArrayList<>();
        ArrayList<String> checkoutPageItemsPriceList = new ArrayList<>();

        for (int i =0; i<checkoutPageItemsCount;i++){
            System.out.println(checkoutPageItems.get(i).findElement(By.className("inventory_item_name")).getText()+" - "+
                    checkoutPageItems.get(i).findElement(By.className("inventory_item_price")).getText());

            checkoutPageItemsNameList.add(checkoutPageItems.get(i).findElement(By.className("inventory_item_name")).getText());
            checkoutPageItemsPriceList.add(checkoutPageItems.get(i).findElement(By.className("inventory_item_price")).getText());

            double itemPrice = Double.parseDouble(checkoutPageItemsPriceList.get(i).split("\\$")[1]);
            sumPrice = sumPrice+itemPrice;

            Assert.assertEquals(homePageItemsNameList.get(i),checkoutPageItemsNameList.get(i));
            Assert.assertEquals(homePageItemsPriceList.get(i),checkoutPageItemsPriceList.get(i));
        }
        System.out.println(sumPrice);

        Assert.assertEquals(cartBadgeCount,String.valueOf(checkoutPageItemsCount));
        Assert.assertEquals(homePageItemsNameList,checkoutPageItemsNameList);
        Assert.assertEquals(homePageItemsPriceList,checkoutPageItemsPriceList);

        WebElement itemTotal = driver.findElement(By.className("summary_subtotal_label"));
        String itemTotalText = itemTotal.getText();
        System.out.println(itemTotalText);

        double totalPrice = Double.parseDouble(itemTotalText.replace("Item total: $","").trim());
        Assert.assertEquals(sumPrice,totalPrice,"Error");

        WebElement tax = driver.findElement(By.className("summary_tax_label"));
        String taxTex = tax.getText();
        System.out.println("Tax is : " + taxTex);
        double cleanTax = Double.parseDouble(taxTex.replace("Tax: $","").trim());

        WebElement lastTotalPrice = driver.findElement(By.className("summary_total_label"));
        System.out.println("Last total Price is ; "+ lastTotalPrice.getText());
        double cleanLastTotalPrice = Double.parseDouble(lastTotalPrice.getText().replace("Total: $","").trim());

        if (sumPrice+cleanTax == cleanLastTotalPrice){
            driver.findElement(By.id("finish")).click();
            driver.findElement(By.id("back-to-products")).click();
            System.out.println("Ugurlu");
        }else {
            driver.findElement(By.id("cancel")).click();
            System.out.println("Ugursuz");
        }

        Thread.sleep(3000);
    }
}
