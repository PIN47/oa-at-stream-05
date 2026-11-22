package smoke;

import assertion.BasicApiAssert;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

@DisplayName("GET /goods/list")
public class ListGoodsTest {

    String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);

    double raw = new Random().nextDouble(0, 20);
    Double price = Math.round(raw * 100.0) / 100.0;
    Integer id;

    @BeforeEach
    void createGood() {
        Response response = GoodsApi.addGood(goodName, price);
        id = response.jsonPath().getInt("data.id");
    }

    @Test
    @DisplayName("200")
    void getGood() {
        Response response = GoodsApi.listGoods(0, 10);
        //List<Integer> ids = response.jsonPath().getList("goods.id");
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .listContains("goods.id", id);

    }

    @AfterEach
    void deleteTestData() {
        if (id != null) {
            GoodsApi.deleteGood(id);
        }
    }

}
