import java.util.UUID;

public class Config {

    //Сделал класс с настройками, чтобы избавиться от хардкода

    public static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";
    public static final String COURIER_PATH = "/api/v1/courier";
    public static final String COURIER_LOGIN_PATH = "/api/v1/courier/login";
    public static final String COURIER_DELETE_PATH = "/api/v1/courier/{id}";

    public static final String DEFAULT_PASSWORD = "1234";
    public static final String DEFAULT_FIRST_NAME = "TestName";
    public static final String LOGIN_PREFIX = "courier_";

    public static String randomLogin() {
        return LOGIN_PREFIX + UUID.randomUUID().toString().substring(0, 8);
    }
}
