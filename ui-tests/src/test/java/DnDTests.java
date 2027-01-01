import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.ApiUtils;

import java.util.Random;

import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class DnDTests {
    static String goodName = "TestGood_" + new Random().nextInt(2000, 3000);

    int idGood;

    SelenideElement firstCard;
    SelenideElement cartBtn;
    SelenideElement cartGood;



    @BeforeEach
    void setup() {
        idGood = ApiUtils.createGood(goodName, 25f);

        open("http://localhost:8080/");




        firstCard = $x("//*[@id='card-%s']".formatted(idGood));
        cartBtn = $x("//*[@id='open-cart-btn']");
        cartGood = $x("//*[@id='cart-item-%s']".formatted(idGood));

    }


    @Test
    @DisplayName("DnD товар в корзину")
    void oneDnD() {
        sleep(1000);
        firstCard.dragAndDrop(DragAndDropOptions.to(cartBtn));
        sleep(1000);
    }

    @Test
    @DisplayName("Проверка удаления товара из корзины")
    void cardFree(){
        firstCard.dragAndDrop(DragAndDropOptions.to(cartBtn));
        cartBtn.click();
        cartGood.should(visible);
        cartGood.$("button[data-action='remove']").click();
        cartGood.shouldNot(exist);
    }


    @AfterEach
    void clear(){
        ApiUtils.deleteGood(idGood);
    }


}
