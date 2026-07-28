package tests;

import dto.RandomUserProvider;
import dto.RegisteredUserProvider;
import dto.users.RegisteredUser;
import dto.users.User;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import pages.UserLoginPage;
import utils.Attachments;

import java.util.stream.Stream;

import static io.qameta.allure.Allure.step;

@DisplayName("Форма авторизации")
@Feature("Проверки авторизации пользователей")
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
        step("Нажимаем кнопку авторизации", page::clickLoginButton);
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

    @Feature("Негативные проверки авторизации пользователей")
    @ParameterizedTest(name = "Пользователь {0} не может быть авторизован.")
    @MethodSource("tests.data.sources.UserAuthorizationTestsDataProvider#invalidUserAuthorizationDataAndExpectedErrorMessages")
    @DisplayName("Авторизация")
    void invalidUserCanNotLogIn(String caseName, String email, String password, String expectedErrorText) {
        step("Сохраняем параметры теста");
        Attachments.attachLoginNegativeTestsParameters(caseName, email, password, expectedErrorText);

        step("Открываем страницу авторизации", page::open);
        step("Вводим данные пользователя: login: " + email + ", pass: " + password, () -> {
            page.setEmail(email).setPassword(password);
        });
        step("Нажимаем кнопку авторизации", page::clickLoginButton);
        step("Проверяем сообщение об ошибке:", ()-> {
            page.shouldContainErrorText(expectedErrorText);
        });
    }
}
