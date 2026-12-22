package Supports;

import com.google.gson.Gson;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;

import static io.restassured.RestAssured.given;

public class CourierAPI {

    @Step("Создать курьера с логином {0}")
    public static Response createCourier(CourierModel courier) {
        return given()
                .header("Content-type", "application/json")
                .body(new Gson().toJson(courier))
                .when()
                .post(Config.COURIER_PATH);
    }

    @Step("Залогиниться курьером")
    public static Response loginCourier(CourierModel courier) {
        return given()
                .header("Content-type", "application/json")
                .body(new Gson().toJson(courier))
                .when()
                .post(Config.COURIER_LOGIN_PATH);
    }

    @Step("Залогиниться и получить id")
    public static Integer loginAndGetID(String login, String password) {
        Response response = loginCourier(new CourierModel(login, password, null));
        if (response.statusCode() == HttpStatus.SC_OK) {
            return response.jsonPath().getInt("id");
        }
        return null;
    }

    @Step("Удалить курьера с id {0}")
    public static void deleteCourier(Integer id) {
        given()
                .header("Content-type", "application/json")
                .when()
                .delete(Config.COURIER_DELETE_PATH, id);
    }
}