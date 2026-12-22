package Supports;

import java.util.UUID;

public class Config {

    //Сделал класс с настройками, чтобы избавиться от хардкода

    public static final String BASE_URI = "https://qa-scooter.education-services.ru";
    public static final String COURIER_PATH = "/api/v1/courier";
    public static final String COURIER_LOGIN_PATH = "/api/v1/courier/login";
    public static final String COURIER_DELETE_PATH = "/api/v1/courier/{id}";

    public static final String DEFAULT_PASSWORD = "1234";
    public static final String DEFAULT_FIRST_NAME = "TestName";
    public static final String LOGIN_PREFIX = "courier_";

    public static String randomLogin() {
        return LOGIN_PREFIX + UUID.randomUUID().toString().substring(0, 8);
    }

    // Для OrderCreateTest

    public static final String ORDERS_PATH = "/api/v1/orders";
    public static final String ORDER_CANCEL_PATH = "/api/v1/orders/cancel";

    public static final String ORDER_FIRST_NAME = "Naruto";
    public static final String ORDER_LAST_NAME = "Uchiha";
    public static final String ORDER_ADDRESS = "Konoha, 142 apt.";
    public static final int ORDER_METRO_STATION = 4;
    public static final String ORDER_PHONE = "+7 800 355 35 35";
    public static final int ORDER_RENT_TIME = 5;
    public static final String ORDER_DELIVERY_DATE = "2020-06-06";
    public static final String ORDER_COMMENT = "Saske, come back to Konoha"; //LOL
}