package ru.netology;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static ru.netology.data.DataGenerator.*;
import static ru.netology.data.DataGenerator.Registration.getRegisteredUser;
import static ru.netology.data.DataGenerator.Registration.getUser;

class AuthTest {

    @BeforeEach
    void setUp() {
        open("http://localhost:9999");
    }

    private void login(String login, String password) {
        $("[data-test-id='login'] .input__box .input__control").setValue(login);
        $("[data-test-id='password'] .input__box .input__control").setValue(password);
        $("[data-test-id='action-login']").click();
    }

    private void assertError(String expected) {
        $("[data-test-id='error-notification'] .notification__content")
                .shouldBe(visible, Duration.ofSeconds(10))
                .shouldHave(text(expected));
    }

    @Test
    @DisplayName("Успешный вход зарегистрированного активного пользователя")
    void shouldLoginRegisteredActiveUser() {
        var user = getRegisteredUser("active");
        login(user.getLogin(), user.getPassword());
        $("h2").shouldBe(visible, Duration.ofSeconds(10))
                .shouldHave(text("Личный кабинет"));
    }

    @Test
    @DisplayName("Ошибка при входе незарегистрированного пользователя")
    void shouldGetErrorIfNotRegisteredUser() {
        var user = getUser("active");   // не регистрируем через API
        login(user.getLogin(), user.getPassword());
        assertError("Ошибка! Неверно указан логин или пароль");
    }

    @Test
    @DisplayName("Ошибка при входе заблокированного пользователя")
    void shouldGetErrorIfBlockedUser() {
        var user = getRegisteredUser("blocked");
        login(user.getLogin(), user.getPassword());
        assertError("Ошибка! Пользователь заблокирован");
    }

    @Test
    @DisplayName("Ошибка при неверном логине")
    void shouldGetErrorIfWrongLogin() {
        var user = getRegisteredUser("active");
        login(getRandomLogin(), user.getPassword());
        assertError("Ошибка! Неверно указан логин или пароль");
    }
 
    @Test
    @DisplayName("Ошибка при неверном пароле")
    void shouldGetErrorIfWrongPassword() {
        var user = getRegisteredUser("active");
        login(user.getLogin(), getRandomPassword());
        assertError("Ошибка! Неверно указан логин или пароль");
    }
}