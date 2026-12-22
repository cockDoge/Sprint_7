package Supports;

import com.google.gson.Gson;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderAPI {

    @Step("Создать заказ")
    public static Response createOrder(OrderModel order) {
        return given()
                .header("Content-type", "application/json")
                .body(new Gson().toJson(order))
                .when()
                .post(Config.ORDERS_PATH);
    }

    @Step("Отменить заказ по track {0}")
    public static void cancelOrderByTrack(Integer track) {
        OrderModel order = new OrderModel();
        order.setTrack(track);

        given()
                .header("Content-type", "application/json")
                .body(new Gson().toJson(order))
                .when()
                .put(Config.ORDER_CANCEL_PATH);
    }
}