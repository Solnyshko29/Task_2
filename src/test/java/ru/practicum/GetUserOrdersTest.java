package ru.practicum;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static ru.practicum.BurgerApi.*;

@DisplayName("Получение заказов пользователя")
class GetUserOrdersTest {
    private final BurgerApi api = new BurgerApi();

    @Test
    @DisplayName("Авторизованный пользователь видит свой заказ")
    void getOwnOrders() {
        api.registerUser();
        int orderNumber = assertOrderCreated(api.createOrder(api.getIngredients()));

        Response response = api.getUserOrders();

        assertUserOrders(response, orderNumber);
    }

    @Test
    @DisplayName("Без авторизации история заказов недоступна")
    void rejectGuestOrderHistory() {
        Response response = api.getUserOrders();

        assertError(response, HTTP_UNAUTHORIZED, AUTHORIZATION_REQUIRED);
    }

    @AfterEach
    void cleanUp() {
        api.deleteUserIfCreated();
    }
}
