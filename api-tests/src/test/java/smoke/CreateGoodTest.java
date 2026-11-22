package smoke;

import assertion.BasicApiAssert;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

@DisplayName("/goods/add")
public class CreateGoodTest {
    String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);

    Double price = new Random().nextDouble(0, 20);
    Integer id;

    @Test
    @DisplayName("200")
    void createGood() {
        Response response = GoodsApi.addGood(goodName, price);
        id = response.jsonPath().getInt("data.id");
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .bodyFieldExsists("message")
                .bodyFieldEquals("message", "success");
    }

    @Test
    @DisplayName("400")
    void createGoodWithEmptyName(){
        Response response = GoodsApi.addGood("", price);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(400);
    }




    @AfterEach
    void deleteTestData() {
        if (id != null) {
            GoodsApi.deleteGood(id);
        }
    }

}
