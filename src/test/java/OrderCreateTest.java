import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.qameta.allure.Description;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)

public class OrderCreateTest {

    @Parameterized.Parameter
    public String caseName;

    @Parameterized.Parameter(1)
    public String[] colors;

    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {"Только BLACK", new String[]{"BLACK"}},
                {"Только GREY", new String[]{"GREY"}},
                {"BLACK и GREY", new String[]{"BLACK", "GREY"}},
                {"Цвет не указан", null}
        });
    }

    private Integer track;

    @Before
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
        track = null;
    }

    @After
    public void cancelOrder() {
        if (track != null) {
            cancelOrderByTrack(track);
        }
    }

    @Test
    @Description("Можно создать заказ с указанными цветами, ответ 201 и track")
    public void orderCanBeCreatedWithGivenColors() {
        Response response = createOrder(colors);

        response.then()
                .statusCode(201)
                .body("track", notNullValue());

        track = response.jsonPath().getInt("track");
    }

    @Step("Создание заказа с заданными параметрами")
    private Response createOrder(String[] colors) {
        Map<String, Object> body = new HashMap<>();
        body.put("firstName", Config.ORDER_FIRST_NAME);
        body.put("lastName", Config.ORDER_LAST_NAME);
        body.put("address", Config.ORDER_ADDRESS);
        body.put("metroStation", Config.ORDER_METRO_STATION);
        body.put("phone", Config.ORDER_PHONE);
        body.put("rentTime", Config.ORDER_RENT_TIME);
        body.put("deliveryDate", Config.ORDER_DELIVERY_DATE);
        body.put("comment", Config.ORDER_COMMENT);

        if (colors != null) {
            body.put("color", colors);
        }

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.ORDERS_PATH);
    }

    @Step("Отмена заказа по track")
    private void cancelOrderByTrack(Integer track) {
        Map<String, Object> body = new HashMap<>();
        body.put("track", track);

        given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .put(Config.ORDER_CANCEL_PATH);
    }

}
