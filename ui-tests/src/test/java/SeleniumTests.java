import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;
import java.util.List;
import java.util.Random;

public class SeleniumTests {

    WebDriver driver;

    @BeforeEach
    void setup() {
        driver = new ChromeDriver();
        driver.get("http://localhost:8080/");
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
    }


    // Добавить товар через админку
    // Выйти на витрину и проверить что товар отображается
    @Test
    @DisplayName("Создание товара")
    void createGood() {
        String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);

        double raw = new Random().nextDouble(0, 20);
        Double price = Math.round(raw * 100.0) / 100.0;

        try {
            driver.get("http://localhost:8080/login");
            driver.findElement(By.xpath("//*[@id='username']")).sendKeys("admin");
            driver.findElement(By.xpath("//*[@id='password']")).sendKeys("secret123");
            driver.findElement(By.xpath("//button[contains(text(), 'Sign in')]")).click();

        } finally {
            //Выбираем имя
            driver.findElement(By.id("n-name")).sendKeys(goodName);
            driver.findElement(By.xpath("//*[@id='n-price']")).sendKeys(String.valueOf(price));
            driver.findElement(By.xpath("//button[contains(text(), 'Создать')]")).click();

            driver.findElement(By.xpath("//a[@href='/']")).click();

            String xpath = String.format("//*[@data-name=\"%s\"]/h4", goodName);
            Assertions.assertThat(driver.findElement(By.xpath(xpath)).getText())
                    .as("Товар должен быть назван, %s", goodName)
                    .isEqualTo(goodName);

        }



    }

    //Добавить товар в корзину и проверить что он отображается
    @Test
    @DisplayName("Добавление в корзину")
    void addGoodInCart(){
        String goodId = driver.findElement(By.xpath("//*[@class='product-card']")).getAttribute("data-id");

        String xpathBtn = String.format("//button[@data-id='%s' and @data-action='add-to-cart']", goodId);
        driver.findElement(By.xpath(xpathBtn)).click();
        driver.findElement(By.id("open-cart-btn")).click();

        String xpathCartGood = String.format("//*[@id='cart-items']/*[contains(@id, 'cart-item-%s')]", goodId);
        List<WebElement> cartItems = driver.findElements(By.xpath(xpathCartGood));

        Assertions.assertThat(cartItems)
                .as("Товар с ID %s должен быть списке, ", goodId)
                .isNotEmpty();
    }


    //Попытаться войти в админку с неверным логином и паролем
    @Test
    @DisplayName("Вход в админку с неверным лонином/паролем")
    void adminLoginBad() {
        driver.get("http://localhost:8080/login");
        driver.findElement(By.xpath("//*[@id='username']")).sendKeys("admin");
        driver.findElement(By.xpath("//*[@id='password']")).sendKeys("secret1235");
        driver.findElement(By.xpath("//button[contains(text(), 'Sign in')]")).click();

        WebElement alert = driver.findElement(By.xpath("//div[contains(@class, 'alert')]"));

        Assertions.assertThat(alert.isDisplayed())
                .as("Должна быть ошибка")
                .isTrue();
    }

    //Проверить сохранение товаров в корзине после обновления страницы
    @Test
    @DisplayName("Сохранение товаров в корзине")
    void goodCardSave(){
        String goodId = driver.findElement(By.xpath("//*[@class='product-card']")).getAttribute("data-id");

        String xpathBtn = String.format("//button[@data-id='%s' and @data-action='add-to-cart']", goodId);
        driver.findElement(By.xpath(xpathBtn)).click();
        driver.findElement(By.id("open-cart-btn")).click();

        String count = driver.findElement(By.xpath("//*[@id='cart-count']")).getText();
        Assertions.assertThat(count).isEqualTo("1");

        driver.navigate().refresh();

        String xpathCartGood = String.format("//*[@id='cart-items']/*[contains(@id, 'cart-item-%s')]", goodId);
        List<WebElement> cartItems = driver.findElements(By.xpath(xpathCartGood));

        Assertions.assertThat(cartItems)
                .as("Товар с ID %s должен быть списке, а его нет", goodId)
                .isNotEmpty();
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }
}
