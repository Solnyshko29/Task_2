package ru.practicum;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ru.practicum.BurgerApi.HTTP_BAD_REQUEST;
import static ru.practicum.BurgerApi.assertError;
import static ru.practicum.BurgerApi.assertOrderCreated;
import static ru.practicum.BurgerApi.assertOrderOwner;

@DisplayName("Создание заказа")
class CreateOrderTest {
    private static final String MISSING_INGREDIENT_IDS = "Ingredient ids must be provided";
    private static final String INVALID_INGREDIENT_IDS = "One or more ids provided are incorrect";

    private final BurgerApi api = new BurgerApi();

    @Test
    @DisplayName("Авторизованный пользователь может оформить заказ с ингредиентами")
    void createAuthorizedOrder() {
        User user = api.registerUser();

        Response response = api.createOrder(api.getIngredients());

        assertOrderCreated(response);
        assertOrderOwner(response, user);
    }

    @Test
    @DisplayName("Гость может оформить заказ с ингредиентами")
    void createGuestOrder() {
        Response response = api.createOrder(api.getIngredients());

        assertOrderCreated(response);
    }

    @Test
    @DisplayName("Заказ без ингредиентов отклоняется")
    void rejectEmptyOrder() {
        Response response = api.createOrder(List.of());

        assertError(response, HTTP_BAD_REQUEST, MISSING_INGREDIENT_IDS);
    }

    @Test
    @DisplayName("Заказ с неверным хешем ингредиента отклоняется")
    void rejectInvalidIngredientHash() {
        Response response = api.createOrder(List.of("invalid-hash"));

        assertError(response, HTTP_BAD_REQUEST, INVALID_INGREDIENT_IDS);
    }

    @AfterEach
    void cleanUp() {
        api.deleteUserIfCreated();
    }
}
