import Supports.Config;
import Supports.CourierAPI;
import Supports.CourierModel;
import io.qameta.allure.Description;
import io.restassured.RestAssured;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class CourierLoginTest {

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

        CourierAPI.createCourier(new CourierModel(login, password, firstName))
                .then()
                .statusCode(HttpStatus.SC_CREATED);

        courierID = CourierAPI.loginAndGetID(login, password);
    }

    @After
    public void killCourier() {
        if (courierID != null) {
            CourierAPI.deleteCourier(courierID);
        }
    }

    @Test
    @Description("Курьер может авторизоваться, ответ 200 и содержит id")
    public void courierCanLogin() {
        CourierAPI.loginCourier(new CourierModel(login, password, null))
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("id", notNullValue());
    }

    @Test
    @Description("Без пароля не дает авторизоваться")
    public void courierCannotLoginWithoutPassword() {
        CourierAPI.loginCourier(new CourierModel(login, null, null))
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Без логина не дает авторизоваться")
    public void courierCannotLoginWithoutLogin() {
        CourierAPI.loginCourier(new CourierModel(null, password, null))
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Правильный логин при неправильно пароле - ошибка")
    public void courierCannotLoginWithWrongPassword() {
        CourierAPI.loginCourier(new CourierModel(login, "wrong_password", null))
                .then()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Неправильный логин при правильном пароле - ошибка")
    public void courierCannotLoginWithWrongLogin() {
        CourierAPI.loginCourier(new CourierModel("wrong_login", password, null))
                .then()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Несуществующий пользователь - ошибка")
    public void cannotLoginWithNonExistentUser() {
        CourierAPI.loginCourier(new CourierModel("nonexistent_" + login, password, null))
                .then()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}