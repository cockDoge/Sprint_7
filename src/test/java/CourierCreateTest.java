import Supports.Config;
import Supports.CourierAPI;
import Supports.CourierModel;
import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest {

    private String login;
    private String password;
    private String firstName;
    private Integer courierID;

    @Before
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
        login = Config.randomLogin();
        password = Config.DEFAULT_PASSWORD;
        firstName = Config.DEFAULT_FIRST_NAME;
        courierID = null;
    }

    @After
    public void killCourier() {
        if (courierID != null) {
            CourierAPI.deleteCourier(courierID);
        }
    }

    @Test
    @Description("Курьера можно создать, ответ 201 и ok:true")
    public void courierCanBeCreated() {
        Response response = CourierAPI.createCourier(new CourierModel(login, password, firstName));

        response.then()
                .statusCode(HttpStatus.SC_CREATED)
                .body("ok", equalTo(true));

        courierID = CourierAPI.loginAndGetID(login, password);
    }

    @Test
    @Description("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        CourierAPI.createCourier(new CourierModel(login, password, firstName))
                .then()
                .statusCode(HttpStatus.SC_CREATED);

        courierID = CourierAPI.loginAndGetID(login, password);

        CourierAPI.createCourier(new CourierModel(login, password, firstName))
                .then()
                .statusCode(HttpStatus.SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется"));
    }

    @Test
    @Description("Без пароля создать курьера нельзя")
    public void cannotCreateCourierWithoutPassword() {
        CourierAPI.createCourier(new CourierModel(login, null, firstName))
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Без логина создать курьера нельзя")
    public void cannotCreateCourierWithoutLogin() {
        CourierAPI.createCourier(new CourierModel(null, password, firstName))
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}