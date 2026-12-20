import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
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
            deleteCourier(courierID);
        }
    }

    @Test
    @Description("Курьера можно создать, ответ 201 и ok:true")
    public void courierCanBeCreated() {
        Response response = createCourier(login, password, firstName);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        courierID = loginAndGetID(login, password);
    }

    //"нельзя создать двух одинаковых курьеров"
    //и
    // "если создать пользователя с логином, который уже есть, возвращается ошибка."
    //буквально одно и то же

    @Test
    @Description("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        createCourier(login, password, firstName).then().statusCode(201);
        courierID = loginAndGetID(login, password);

        createCourier(login, password, firstName)
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }

    //тут группа тестов "чтобы создать курьера, нужно передать в ручку все обязательные поля"

    @Test
    @Description("Без пароля создать курьера нельзя")
    public void cannotCreateCourierWithoutPassword() {
        createCourierWithoutPassword(login, firstName)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Без логина создать курьера нельзя")
    public void cannotCreateCourierWithoutLogin() {
        createCourierWithoutLogin(password, firstName)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
    //Пошли шаги ко всему этому чуду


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

    @Step("Создать курьера без пароля {password}")
    private Response createCourierWithoutPassword(String login, String firstName) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);
        body.put("firstName", firstName);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_PATH);
    }

    @Step("Создать курьера без логина {login}")
    private Response createCourierWithoutLogin(String password, String firstName) {
        Map<String, String> body = new HashMap<>();
        body.put("password", password);
        body.put("firstName", firstName);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_PATH);
    }

    @Step("Залогиниться и получить id")
    private Integer loginAndGetID(String login, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("login", login);
        body.put("password", password);

        Response response = given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(Config.COURIER_LOGIN_PATH);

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
