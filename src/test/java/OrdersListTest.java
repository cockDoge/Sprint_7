import Supports.Config;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.instanceOf;

public class OrdersListTest {

    @Before
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
    }

    @Test
    @Description("GET /api/v1/orders возвращает 200 и список заказов в теле")
    public void orderListIsReturned() {
        getOrders()
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("orders", instanceOf(List.class));
    }

    @Test
    @Description("GET /api/v1/orders с несуществующим courierId возвращает 404")
    public void ordersListWithNonExistentCourierID() {
        getOrdersWithCourierID(99999999)
                .then()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("message", equalTo("Курьер с идентификатором 99999999 не найден"));
    }

    @Step("Получить список заказов")
    private Response getOrders() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .get(Config.ORDERS_PATH);
    }

    @Step("Получить список заказов по ID {courierID} курьера")
    private Response getOrdersWithCourierID(int courierID) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("courierId", courierID)
                .when()
                .get(Config.ORDERS_PATH);
    }
}