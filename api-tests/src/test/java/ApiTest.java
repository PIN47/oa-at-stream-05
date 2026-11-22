import assertion.BasicApiAssert;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.Random;

public class ApiTest {

    @Test
    void simpleTest() {
        Response response = GoodsApi.addGood("Macbook 'кабачок' " + new Random().nextInt(100, 999), 1.0f);
        response.prettyPrint();
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200);

        GoodsApi.getList().prettyPrint();
    }
}
