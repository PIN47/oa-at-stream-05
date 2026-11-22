package smoke;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.fail;

public class RestAssuredTest {
    public record Good (String name, Double price) {}

    private RequestSpecification basicRQ = new RequestSpecBuilder()
            .setBaseUri("http://localhost:8080")
            .log(LogDetail.ALL)
            .build();

    String goodName = "Macbook 'кабачок' " + new Random().nextInt(1000, 9999);

    Double price = new Random().nextDouble(0, 20);
    Integer id;

    //1. Метод с использованием инструкций given(), when(), then() — проверить:
    @DisplayName("Test List #1 given when then")
    @Test
    void listIsEmpty(){
        given()
                .baseUri("http://localhost:8080")
                .log().all()
            .when()
                .get("/goods/list")
            .then()
                .log().all()
                .statusCode(200)
                .body("goods", empty())
                .log().all();
    }


    // Метод с использованием RequestSpecification — проверить:
    @DisplayName("Test List #2 ReqSpec")
    @Test
    void listIsEmptyRQ(){
        given()
                .spec(basicRQ)
                .when()
                .get("/goods/list")
                .then()
                .log().all()
                .statusCode(200)
                .body("goods", empty())
                .log().all();
    }

    // 3. Метод, который будет создавать один товар через эндпоинт POST /goods/add и проверять, что GET /goods/list вернул его в списке через встроенные проверки REST Assured.

    void addGood() {
        ValidatableResponse validatable = given()
                                .baseUri("http://localhost:8080")
                                .contentType(ContentType.JSON)
                                .auth().basic("admin", "secret123")
                                .body(new Good(goodName, price))
                                .log().all()
                            .when()
                                .post("/goods/add")
                            .then()
                                .log().all()
                                .statusCode(200);

        id = validatable.extract().path("data.id");
    }
    @DisplayName("Test List #3 Add Good")
    @Test
    void listIsExistGoodRQ(){
        addGood();
        if (id != null) {
            given()
                    .spec(basicRQ)
                    .when()
                    .get("/goods/list")
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body("goods.id", hasItems(id))
                    .log().all();
        }else {fail("Не смогли создать товар");}
    }



    // 4. Метод, который будет создавать один товар через эндпоинт POST /goods/add и проверять, что GET /goods/list вернул его в списке через AssertJ.
    // отдельный класс
}
