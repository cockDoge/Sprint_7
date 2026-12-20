import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.qameta.allure.Description;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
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

        createCourier(login, password, firstName).then().statusCode(201);
        courierID = loginAndGetID(login, password);
    }

    @After
    public void killCourier() {
        if (courierID != null) {
            deleteCourier(courierID);
        }
    }

    @Test
    @Description("Курьер может авторизоваться, ответ 200 и содержит id")
    public void courierCanLogin() {
        loginCourier(login, password)
                .then()
                .statusCode(200)
                .body("id", notNullValue());

    }

    @Test
    @Description("Без пароля не дает авторизоваться")
    public void courierCannotLoginWithoutPassword() {
        loginCourierWithoutPassword(login)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Без логина не дает авторизоваться")
    public void courierCannotLoginWithoutLogin() {
        loginCourierWithoutLogin(password)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Правильный логин при неправильно пароле")
    public void courierCannotLoginWithWrongPassword() {
        loginCourierWithWrongPassword(login, "wrong_password")
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }


    @Test
    @Description("Неправильный логин при правильном пароле")

    public void courierCannotLoginWithWrongLogin() {
        loginCourierWithWrongLogin("wrong_login", password)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Несуществующий пользователь")

    public void cannotLoginWithNonExistentUser() {
        loginCourierWithNonExistentUser("nonexistent_" + login, password)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }


    // Шаги


    @Step("Создать курьера с логином {login}")
    private Response createCourier(String login, String password, String firstName) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);
        body.put("password", password);
        body.put("firstName", firstName);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_PATH);
    }

    @Step("Залогиниться курьером {login},{password}")
    private Response loginCourier(String login, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);
        body.put("password", password);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);
    }

    @Step("Попытаться залогиниться без пароля,только логин {login}")
    private Response loginCourierWithoutPassword(String login) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);

    }

    @Step("Попытаться залогиниться без логина,только пароль {password}")
    private Response loginCourierWithoutLogin(String password) {
        Map<String, String> body = new HashMap<>();
        body.put("password", password);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);

    }

    @Step("Попытаться залогиниться c неверным паролем {password}")
    private Response loginCourierWithWrongPassword(String login, String wrongPassword) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);
        body.put("password", wrongPassword);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);

    }

    @Step("Попытаться залогиниться c неверным логином {login}")
    private Response loginCourierWithWrongLogin(String wrongLogin, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("login", wrongLogin);
        body.put("password", password);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);
    }

    @Step("Попытаться залогиниться под несуществующим пользователем {login}")
    private Response loginCourierWithNonExistentUser(String login, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);
        body.put("password", password);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);
    }

    @Step("Залогиниться курьером {login} и получить id")
    private Integer loginAndGetID(String login, String password) {
        Response response = loginCourier(login, password);

        if (response.statusCode() == 200) {
            return response.jsonPath().getInt("id");
        }
        return null;
    }

    @Step("Удалить курьера с id {id}")
    private void deleteCourier(Integer id) {
        given()
                .header("Content-type", "application/json")
                .when()
                .delete(Config.COURIER_DELETE_PATH, id);
    }
}