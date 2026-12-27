package utils;


import endpoints.GoodsApi;

public class ApiUtils {
    public static int createGood(String name, float price) {
        return GoodsApi.addGood(name, price).jsonPath().getInt("data.id");
    }

    public static void deleteGood(int id) {
        GoodsApi.deleteGood(id);
    }
}
