package ru.practicum;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static ru.practicum.BurgerApi.HTTP_FORBIDDEN;
import static ru.practicum.BurgerApi.assertError;
import static ru.practicum.BurgerApi.assertUserCreated;

@DisplayName("Регистрация пользователя")
class CreateUserTest {
    private static final String USER_ALREADY_EXISTS = "User already exists";
    private static final String MISSING_REQUIRED_FIELD = "Email, password and name are required fields";

    private final BurgerApi api = new BurgerApi();

    @Test
    @DisplayName("Создание уникального пользователя")
    void createUniqueUser() {
        Response response = api.createUser(User.unique());

        assertUserCreated(response);
    }

    @Test
    @DisplayName("Повторная регистрация с тем же email отклоняется")
    void createExistingUser() {
        User user = api.registerUser();

        Response duplicateResponse = api.createUser(user);

        assertError(duplicateResponse, HTTP_FORBIDDEN, USER_ALREADY_EXISTS);
    }

    @DisplayName("Регистрация без обязательного поля")
    @ParameterizedTest(name = "Поле {0}")
    @EnumSource(User.UserField.class)
    void rejectMissingRequiredField(User.UserField missingField) {
        User requestBody = User.unique().withoutCredential(missingField);

        Response response = api.createUser(requestBody);

        assertError(response, HTTP_FORBIDDEN, MISSING_REQUIRED_FIELD);
    }

    @AfterEach
    void cleanUp() {
        api.deleteUserIfCreated();
    }
}
