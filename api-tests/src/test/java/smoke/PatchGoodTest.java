package smoke;

import assertion.BasicApiAssert;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

@DisplayName("PATCH /goods/{id}")
public class PatchGoodTest {

    String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);
    String updateGoodName = goodName + new Random().nextInt(1000, 9999);


    double raw = new Random().nextDouble(0, 20);
    Double price = Math.round(raw * 100.0) / 100.0;
    Double updateRaw = price + 33.1;

    Double updatePrice = Math.round(updateRaw * 100.0) / 100.0;


    Integer id;

    @BeforeEach
    void createGood() {
        Response response = GoodsApi.addGood(goodName, price);
        id = response.jsonPath().getInt("data.id");
    }



    @Test
    @DisplayName("200")
    void patchGoodData() {
        Response response = GoodsApi.patchGood(id, updateGoodName, updatePrice);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .bodyFieldEquals("id", String.valueOf(id))
                .bodyFieldEquals("name", updateGoodName)
                .bodyFieldEquals("price", String.valueOf(updatePrice));
    }

    @Test
    @DisplayName("400 NoName")
    void patchGoodNoName() {
        Response response = GoodsApi.patchGood(id, "", updatePrice);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(400)
                .bodyFieldEquals("name", "Name cannot be empty");
    }

    @Test
    @DisplayName("400 NoPrice")
    void patchGoodNoPrice() {
        Response response = GoodsApi.patchGood(id, updateGoodName, null);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(400)
                .bodyFieldEquals("price", "Price cannot be empty");
    }

    @Test
    @DisplayName("404")
    void patchDeleteGood() {
        GoodsApi.deleteGood(id);
        Response response = GoodsApi.patchGood(id, updateGoodName, updatePrice);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(404)
                .bodyTextExsists("Good with id '%s' is not found".formatted(id));
    }




    @AfterEach
    void deleteTestData() {
        if (id != null) {
            GoodsApi.deleteGood(id);
        }
    }

}
