package tests;

import dto.RegisteredUserProvider;
import dto.users.RegisteredUser;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.UserLoginPage;
import utils.Attachments;

import static io.qameta.allure.Allure.step;

public class UserLoginTests extends BaseTest {
    UserLoginPage page = new UserLoginPage();

    @Test
    @DisplayName("Пользователь может авторизоваться в интернет магазине")
    void registeredUserCanLoginToTheWebShop() {
        step("Получаем данные зарегистрированного пользователя");
        RegisteredUser registeredUser = new RegisteredUserProvider().getRegisterRandomUser();
        step("Сохраняем пользователя в параметры теста");
        Attachments.saveTestUserDataToParameters(registeredUser);

        step("Открываем страницу авторизации", page::open);
        step("Проверяем что открыта нужная страница", page::shouldBeValid);
        step("Вводим данные пользователя в форму авторизации", () -> {
            page.setUserEmailAndPassword(registeredUser);
        });
        step("Нажимаем клавишу авторизации", page::clickLoginButton);
        step("Проверяем что пользователь авторизовался успешно:", () -> {
            page.urlShouldBeMainPageURL()
                    .shouldContainsWelcomeText()
                    .shouldContainsProfileLinkWithEmail(registeredUser.getEmail());
        });
        step("Переходим в профиль пользователя по ссылке", page::clickAccountLink);
        step("Проверяем что в профиле пользователя отображаются валидные данные", () -> {
            page.verifyUserProfileContainsUserData(registeredUser);
        });
    }


    // Нельзя авторизоваться с невалидными данными email и Password


    // Проверка валидации данных вводимых в форму
    // Все в одном кейсе:
    // - Сначала авторизуемся без данных логина и пароля,
    // - Потом с логином
    // - Потом только с паролем

    // Нельзя авторизоваться с невалидным email
    // Нельзя авторизоваться

}
