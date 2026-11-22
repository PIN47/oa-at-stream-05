package smoke;

import assertion.BasicApiAssert;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;


@DisplayName("DELETE /goods/{id}")
public class DeleteGoodTest {

    String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);

    Double price = new Random().nextDouble(0, 20);
    Integer id;

@BeforeEach
void createGood() {
    Response response = GoodsApi.addGood(goodName, price);
    id = response.jsonPath().getInt("data.id");
}


    @Test
    @DisplayName("200")
    void deleteGood() {
        Response response = GoodsApi.deleteGood(id);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .bodyTextExsists("successfully");
    }

    @Test
    @DisplayName("404")
    void repeatDeleteGood() {
        GoodsApi.deleteGood(id); // Удаляем первый раз
        Response response = GoodsApi.deleteGood(id); // удаляем второй раз и получаем 404
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(404)
                .bodyTextExsists("is not found");
    }

    @AfterEach
    void deleteTestData() {
        if (id != null) {
            GoodsApi.deleteGood(id);
        }
    }
}
