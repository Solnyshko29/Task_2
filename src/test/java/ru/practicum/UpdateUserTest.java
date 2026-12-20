package ru.practicum;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static ru.practicum.BurgerApi.*;
import static ru.practicum.User.NEW_NAME;

@DisplayName("Изменение данных пользователя")
class UpdateUserTest {
    private final BurgerApi api = new BurgerApi();

    @Test
    @DisplayName("Авторизованный пользователь может изменить почту")
    void updateEmail() {
        User user = api.registerUser();
        String newEmail = User.uniqueEmail();

        Response response = api.updateUser(new User(newEmail, null, null));

        assertUserUpdated(response, new User(newEmail, user.password, user.name));
    }

    @Test
    @DisplayName("Авторизованный пользователь может изменить имя")
    void updateName() {
        User user = api.registerUser();

        Response response = api.updateUser(new User(null, null, NEW_NAME));

        assertUserUpdated(response, new User(user.email, user.password, NEW_NAME));
    }

    @Test
    @DisplayName("После смены пароля можно войти с новым паролем")
    void updatePassword() {
        User user = api.registerUser();
        String newPassword = User.uniquePassword();

        Response response = api.updateUser(new User(null, newPassword, null));

        assertUserUpdated(response, user);
        assertLoggedIn(api.login(new User(user.email, newPassword, null)));
    }

    @DisplayName("Без авторизации изменение профиля отклоняется")
    @ParameterizedTest(name = "Поле {0}")
    @EnumSource(User.UserField.class)
    void rejectUpdateWithoutAuthorization(User.UserField field) {
        User changes = User.onlyField(field);

        Response response = api.updateUser(changes);

        assertError(response, HTTP_UNAUTHORIZED, AUTHORIZATION_REQUIRED);
    }

    @AfterEach
    void cleanUp() {
        api.deleteUserIfCreated();
    }
}
