import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverConditions;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import utils.ApiUtils;

import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class SelenideTest {
    static String goodName = "TestGood_" + new Random().nextInt(2000, 3000);

    int id;

    @BeforeEach
    void openBrowser(){

        id = ApiUtils.createGood(goodName, 25f);

        Selenide.open("http://localhost:8080");


    }

    @Test
    @DisplayName("Создание товара")
    void createGood() {
        String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);

        double raw = new Random().nextDouble(0, 20);
        Double price = Math.round(raw * 100.0) / 100.0;


        Selenide.open("http://localhost:8080/login");
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/login"));

        $x("//*[@id='username']").sendKeys("admin");
        $x("//*[@id='password']").sendKeys("secret123");
        $x("//button[contains(text(), 'Sign in')]").click();

        $x("//*[@id='n-name']").sendKeys(goodName);
        $x("//*[@id='n-price']").sendKeys(String.valueOf(price));

        $x("//button[contains(text(), 'Создать')]").click();
        $x("//a[@href='/']").click();

        String xpath = String.format("//*[@data-name=\"%s\"]/h4", goodName);
        Assertions.assertThat($x(xpath).getText())
                .as("Товар должен быть назван, %s", goodName)
                .isEqualTo(goodName);
    }

    //Добавить товар в корзину и проверить что он отображается
    @Test
    @DisplayName("Добавление в корзину")
    void addGoodInCart(){
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/"));


        $x("//button[@data-id='%s' and @data-action='add-to-cart']".formatted(id)).click();
        $x("//*[@id='open-cart-btn']").click();

        $x("//*[@id='cartModal']").should(visible);
        $$x("//*[contains(@id, 'cart-item-')]").filter(text(goodName)).should(sizeGreaterThanOrEqual(1));

    }

    @Test
    @DisplayName("Вход в админку с неверным лонином/паролем")
    void adminLoginBad() {
        Selenide.open("http://localhost:8080/login");
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/login"));

        $x("//*[@id='username']").sendKeys("admin");
        $x("//*[@id='password']").sendKeys("secret12345");
        $x("//button[contains(text(), 'Sign in')]").click();

        $x("//div[contains(@class, 'alert')]").should(visible);
    }

    //Проверить сохранение товаров в корзине после обновления страницы
    @Test
    @DisplayName("Сохранение товаров в корзине")
    void goodCardSave(){
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/"));

        $x("//*[@data-action='add-to-cart']").should(visible);
        $x("//*[@data-action='add-to-cart'][@data-name='%s']".formatted(goodName)).click(); //кнопка добавить товар в корзину
        $x("//*[@id='toast-container']").should(visible); //Уведомление
        $x("//*[@id='cart-count']").should(text("1"));

        $x("//*[@id='open-cart-btn']").click();
        $x("//*[@id='cartModal']").should(visible);

        $$x("//*[contains(@id, 'cart-item-')]").filter(text(goodName)).should(sizeGreaterThanOrEqual(1));
        $x("//*[@id='cart-item-%d']//*[contains(text(), '₽')]".formatted(id)).should(text("25"));

        $x("//*[@id='total-price']").should(text("25"));

        Selenide.refresh();
        $x("//*[@id='open-cart-btn']").click();
        $x("//*[@id='cartModal']").should(visible);

        $$x("//*[contains(@id, 'cart-item-')]").filter(text(goodName)).should(sizeGreaterThanOrEqual(1));
        $x("//*[@id='cart-item-%d']//*[contains(text(), '₽')]".formatted(id)).should(text("25"));

        $x("//*[@id='total-price']").should(text("25"));
    }



    private double getCartTotal() {
        $x("//*[@id='open-cart-btn']").click();
        $x("//*[@id='cartModal']").should(visible);

        String priceText = $x("//*[@id='total-price']").getText().replaceAll("[^0-9.]", "");
        $x("//*[@id='close-modal']").click();

        return priceText.isEmpty() ? 0.0 : Double.parseDouble(priceText);
    }

    //Добавить в корзину товаров более чем на 300 рублей и нажать на кнопку «Оформить заказ». Проверить, что отображается JS Alert.
    @Test
    @DisplayName("Оформление заказа с ценой >300")
    void addToCartOver300(){
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/"));

        int countAlert = 0;
        while (getCartTotal() <= 300 && countAlert < 20){
            $x("//*[@data-action='add-to-cart']").should(visible);
            $x("//button[@data-id='%s' and @data-action='add-to-cart']".formatted(id)).click();

            $x("//*[@id='toast-container']").should(visible); //Уведомление
            Selenide.sleep(100);
            countAlert++;
        }
        Selenide.sleep(100);
        $x("//*[@id='open-cart-btn']").click();
        $x("//*[@id='cartModal']").should(visible);
        $x("//*[@id='makeOrder']").click();


        Alert activeAlert = Selenide.switchTo().alert();
        activeAlert.accept();
    }

    //3.1. Добавить три единицы товара в корзину и оплатить их (общая стоимость не должна превышать 300 рублей). Проверить уведомление об обработке заказа.
    @Test
    @DisplayName("Оформление заказа с ценой <300")
    void addToCart300(){
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/"));

        for (int i = 0; i < 3; i++) {
            $x("//*[@data-action='add-to-cart']").should(visible);
            $x("//button[@data-id='%s' and @data-action='add-to-cart']".formatted(id)).click();
            $x("//*[@id='toast-container']").should(visible); //Уведомление
        }

        $x("//*[@id='open-cart-btn']").click();
        $x("//*[@id='cartModal']").should(visible);
        $x("//*[@id='makeOrder']").click();

        $x("//*[@id='toast-container']//*[contains(text(), 'Заказ принят в обработку!')]").should(visible); //Уведомление

    }

   //3.2. Добавить в корзину несколько разных товаров и проверить, что общая цена в корзине считается корректно.
    @Test
    @DisplayName("Подсчет корзины")
    void calcCart(){
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/"));

        int idGood1 = ApiUtils.createGood("TestGood_" + new Random().nextInt(1000, 3000), 25f);
        int idGood2 = ApiUtils.createGood("TestGood_" + new Random().nextInt(10, 3000), 35f);
        int idGood3 = ApiUtils.createGood("TestGood_" + new Random().nextInt(10, 3000), 45f);

        Selenide.refresh();


        $x("//*[@data-action='add-to-cart']").should(visible);
        $x("//button[@data-id='%s' and @data-action='add-to-cart']".formatted(idGood1)).click();
        $x("//button[@data-id='%s' and @data-action='add-to-cart']".formatted(idGood2)).click();
        $x("//button[@data-id='%s' and @data-action='add-to-cart']".formatted(idGood3)).click();

        $x("//*[@id='open-cart-btn']").click();
        $x("//*[@id='cartModal']").should(visible);
        $x("//*[@id='total-price']").should(text("105"));


        ApiUtils.deleteGood(idGood1);
        ApiUtils.deleteGood(idGood2);
        ApiUtils.deleteGood(idGood3);
    }

    //3.3. Войти в админку и добавить товар. Проверить уведомление после добавления товара.
    @Test
    @DisplayName("Создание товара в админке(+уведомление)")
    void addGoodAdminNotification() {
        Selenide.open("http://localhost:8080/login");
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/login"));

        $x("//*[@id='username']").sendKeys("admin");
        $x("//*[@id='password']").sendKeys("secret123");
        $x("//button[contains(text(), 'Sign in')]").click();

        $x("//*[@id='n-name']").sendKeys("TestGood_" + new Random().nextInt(100, 300));
        $x("//*[@id='n-price']").sendKeys("12");
        $x("//*[@id='add-btn']").click();


        $x("//*[@id='toast-container']").should(visible);
        $x("//*[@id='toast-container']").should(text("Товар успешно добавлен!"));
    }

    //3.4. Войти в админку и отредактировать товар. Выйти на список товаров и проверить, что изменения применились.
    @Test
    @DisplayName("Редактирование товара в админке")
    void editGoodAdminNotification() {
        Selenide.open("http://localhost:8080/login");
        Selenide.sleep(1000);
        Selenide.webdriver().shouldHave(WebDriverConditions.currentFrameUrl("http://localhost:8080/login"));

        String newNameGood = "NewsGood_" + new Random().nextInt(100, 300);
        String newPriceGood = "77.7";



        $x("//*[@id='username']").sendKeys("admin");
        $x("//*[@id='password']").sendKeys("secret123");
        $x("//button[contains(text(), 'Sign in')]").click();

        $x("//*[@id='nm-%s']".formatted(id)).clear();
        $x("//*[@id='nm-%s']".formatted(id)).sendKeys(newNameGood);
        $x("//*[@id='pr-%s']".formatted(id)).clear();
        $x("//*[@id='pr-%s']".formatted(id)).sendKeys(newPriceGood);

        $x("//*[@data-id='%s'][contains(text(), 'Сохранить')]".formatted(id)).click();

        Selenide.open("http://localhost:8080/");

        $x("//div[@data-id='%d']".formatted(id))
                .should(attribute("data-name", newNameGood));
        $x("//div[@data-id='%d']".formatted(id))
                .should(attribute("data-price", newPriceGood));

    }

    @AfterEach
    void deleteGood(){
        ApiUtils.deleteGood(id);
    }



}
