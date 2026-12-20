package ru.practicum;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static ru.practicum.BurgerApi.HTTP_UNAUTHORIZED;
import static ru.practicum.BurgerApi.assertError;
import static ru.practicum.BurgerApi.assertLoggedIn;

@DisplayName("Вход в аккаунт")
class LoginUserTest {
    private static final String INVALID_CREDENTIALS = "email or password are incorrect";

    private final BurgerApi api = new BurgerApi();
    private User user;
    private String wrongEmail;
    private String wrongPassword;

    @BeforeEach
    void prepareCredentials() {
        user = api.registerUser();
        wrongEmail = "wrong-" + user.email;
        wrongPassword = "wrong-" + user.password;
    }

    @Test
    @DisplayName("Вход с данными зарегистрированного пользователя")
    void loginExistingUser() {
        Response response = api.login(user);

        assertLoggedIn(response);
    }

    @Test
    @DisplayName("Вход с неверной почтой отклоняется")
    void rejectWrongEmail() {
        User credentials = new User(wrongEmail, user.password, null);

        Response response = api.login(credentials);

        assertError(response, HTTP_UNAUTHORIZED, INVALID_CREDENTIALS);
    }

    @Test
    @DisplayName("Вход с неверным паролем отклоняется")
    void rejectWrongPassword() {
        User credentials = new User(user.email, wrongPassword, null);

        Response response = api.login(credentials);

        assertError(response, HTTP_UNAUTHORIZED, INVALID_CREDENTIALS);
    }

    @Test
    @DisplayName("Вход с неверной почтой и паролем отклоняется")
    void rejectWrongEmailAndPassword() {
        User credentials = new User(wrongEmail, wrongPassword, null);

        Response response = api.login(credentials);

        assertError(response, HTTP_UNAUTHORIZED, INVALID_CREDENTIALS);
    }

    @AfterEach
    void cleanUp() {
        api.deleteUserIfCreated();
    }
}
