package ru.practicum;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.*;

class BurgerApi {
    private static final String BASE_URI = "https://stellarburgers.education-services.ru/api";
    private static final String USER_PATH = "/auth/user";
    private static final String ORDERS_PATH = "/orders";

    private static final int HTTP_OK = 200;
    private static final int HTTP_ACCEPTED = 202;
    static final int HTTP_BAD_REQUEST = 400;
    static final int HTTP_UNAUTHORIZED = 401;
    static final int HTTP_FORBIDDEN = 403;

    static final String AUTHORIZATION_REQUIRED = "You should be authorised";

    private String accessToken;

    @Step("Зарегистрировать пользователя для теста")
    User registerUser() {
        User user = User.unique();
        assertUserCreated(createUser(user));
        return user;
    }

    @Step("Отправить запрос на регистрацию пользователя")
    Response createUser(User user) {
        Response response = request()
                .body(user)
                .post("/auth/register");
        if (response.statusCode() == HTTP_OK) {
            accessToken = response.path("accessToken");
        }
        return response;
    }

    @Step("Войти по электронной почте и паролю")
    Response login(User user) {
        return request()
                .body(Map.of("email", user.email, "password", user.password))
                .post("/auth/login");
    }

    @Step("Отправить изменения профиля")
    Response updateUser(User changes) {
        return userRequest()
                .body(changes)
                .patch(USER_PATH);
    }

    void deleteUserIfCreated() {
        if (hasUser()) {
            deleteUser();
        }
    }

    @Step("Получить из меню идентификаторы булки и начинки")
    List<String> getIngredients() {
        Response response = request().get("/ingredients");
        response.then()
                .statusCode(HTTP_OK)
                .body("success", is(true));
        String bun = response.path("data.find { it.type == 'bun' }._id");
        String main = response.path("data.find { it.type == 'main' }._id");
        return List.of(bun, main, bun);
    }

    @Step("Отправить заказ")
    Response createOrder(List<String> ingredients) {
        return userRequest()
                .body(Map.of("ingredients", ingredients))
                .post(ORDERS_PATH);
    }

    @Step("Запросить заказы пользователя")
    Response getUserOrders() {
        return userRequest().get(ORDERS_PATH);
    }

    @Step("Проверить, что пользователь создан")
    static void assertUserCreated(Response response) {
        response.then()
                .statusCode(HTTP_OK)
                .body("success", is(true));
    }

    @Step("Проверить успешный вход и получение токена")
    static void assertLoggedIn(Response response) {
        response.then()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("accessToken", startsWith("Bearer "));
    }

    @Step("Проверить обновлённые данные профиля")
    static void assertUserUpdated(Response response, User expected) {
        response.then()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("user.email", equalTo(expected.email))
                .body("user.name", equalTo(expected.name));
    }

    @Step("Проверить успешное создание заказа и получить его номер")
    static int assertOrderCreated(Response response) {
        return response.then()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("order.number", greaterThan(0))
                .extract().path("order.number");
    }

    @Step("Проверить, что заказ оформлен на зарегистрированного пользователя")
    static void assertOrderOwner(Response response, User user) {
        response.then().body("order.owner.email", equalTo(user.email));
    }

    @Step("Проверить, что в истории пользователя только созданный заказ №{orderNumber}")
    static void assertUserOrders(Response response, int orderNumber) {
        response.then()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("orders.number", contains(orderNumber));
    }

    @Step("Проверить HTTP-статус {statusCode} и сообщение об ошибке")
    static void assertError(Response response, int statusCode, String message) {
        response.then()
                .statusCode(statusCode)
                .body("success", is(false))
                .body("message", equalTo(message));
    }

    @Step("Удалить созданного пользователя")
    private void deleteUser() {
        userRequest()
                .delete(USER_PATH)
                .then()
                .statusCode(HTTP_ACCEPTED)
                .body("success", is(true));
    }

    private boolean hasUser() {
        return accessToken != null;
    }

    private RequestSpecification userRequest() {
        RequestSpecification request = request();
        if (hasUser()) {
            request.header("Authorization", accessToken);
        }
        return request;
    }

    private RequestSpecification request() {
        return given()
                .baseUri(BASE_URI)
                .contentType(JSON);
    }
}
