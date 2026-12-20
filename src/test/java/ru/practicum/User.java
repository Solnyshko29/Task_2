package ru.practicum;

import io.qameta.allure.Step;

import java.util.UUID;

class User {
    static final String NEW_NAME = "Updated User";

    final String email;
    final String password;
    final String name;

    User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Step("Подготовить данные уникального пользователя")
    static User unique() {
        return new User(uniqueEmail(), uniquePassword(), "Test User");
    }

    static String uniqueEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    static String uniquePassword() {
        return UUID.randomUUID().toString();
    }

    @Step("Убрать из запроса поле {field}")
    User withoutCredential(UserField field) {
        User user = null;
        switch (field) {
            case NAME:
                user = new User(email, password, null);
                break;
            case EMAIL:
                user = new User(null, password, name);
                break;
            case PASSWORD:
                user = new User(email, null, name);
                break;
        }
        return user;
    }

    @Step("Подготовить изменение поля {field}")
    static User onlyField(UserField field) {
        User user = null;
        switch (field) {
            case NAME:
                user = new User(null, null, NEW_NAME);
                break;
            case EMAIL:
                user = new User(uniqueEmail(), null, null);
                break;
            case PASSWORD:
                user = new User(null, uniquePassword(), null);
                break;
        }
        return user;
    }

    enum UserField {
        EMAIL,
        PASSWORD,
        NAME
    }
}
