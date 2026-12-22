import Supports.Config;
import Supports.OrderAPI;
import Supports.OrderModel;
import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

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
            OrderAPI.cancelOrderByTrack(track);
        }
    }

    @Test
    @Description("Можно создать заказ с указанными цветами, ответ 201 и track")
    public void orderCanBeCreatedWithGivenColors() {
        OrderModel order = new OrderModel(
                Config.ORDER_FIRST_NAME,
                Config.ORDER_LAST_NAME,
                Config.ORDER_ADDRESS,
                String.valueOf(Config.ORDER_METRO_STATION),
                Config.ORDER_PHONE,
                Config.ORDER_RENT_TIME,
                Config.ORDER_DELIVERY_DATE,
                Config.ORDER_COMMENT,
                colors
        );

        Response response = OrderAPI.createOrder(order);

        response.then()
                .statusCode(HttpStatus.SC_CREATED)
                .body("track", notNullValue());

        track = response.jsonPath().getInt("track");
    }
}