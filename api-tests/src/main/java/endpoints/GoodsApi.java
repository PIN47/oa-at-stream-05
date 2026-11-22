package endpoints;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class GoodsApi {

    public record DTOGood(String name, Double price) {}

    public static Response getList() {
        return RestApiBuilder.getBaseRS()
                .get(Urls.LIST);

    }

    public static Response addGood(String name, double price) {
        return RestApiBuilder.getBaseRS()
                .contentType(ContentType.JSON)
                .body(new DTOGood(name, price))
                .post(Urls.ADD)
                .then()
                .log().all().extract().response();
    }


//    public static Response addGood(String name, double price) {
//        return RestApiBuilder.getBaseRS()
//                .contentType(ContentType.JSON)
//                .body(String.format(Locale.ENGLISH, "{\"name\": \"%s\", \"price\": %.2f}", name, price)) // 02f -  2 знака после запятой
//                .post(Urls.ADD)
//                .then()
//                .log().all().extract().response();
//    }

    public  static Response deleteGood(int id) {
        return RestApiBuilder.getBaseRS()
                .pathParam("id", id)
                .delete("/{id}")
                .then()
                .log().all().extract().response();
    }

    public static Response getGood(int id) {
        return  RestApiBuilder.getBaseRS()
                .pathParam("id", id)
                .get("/{id}")
                .then()
                .log().all().extract().response();
    }


    public static Response patchGood(int id, String name, Double price) {
        return RestApiBuilder.getBaseRS()
                .contentType(ContentType.JSON)
                .body(new DTOGood(name, price))
                .pathParam("id", id)
                .patch("/{id}")
                .then()
                .log().all().extract().response();
    }

    public static Response listGoods(Integer page, Integer size) {
        return RestApiBuilder.getBaseRS()
                .queryParam("page", page)
                .queryParam("size", size)
                .get(Urls.LIST)
                .then()
                .log().all().extract().response();

    }

}
