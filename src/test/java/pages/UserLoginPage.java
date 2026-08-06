package pages;

import com.codeborne.selenide.*;
import config.DemoWebShopConfiguration;
import dto.RandomUserProvider;
import dto.RegisteredUserProvider;
import dto.users.RegisteredUser;
import dto.users.User;
import pages.components.AuthorizedUserComponents;
import pages.components.UserProfileSelectors;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.exactTextsCaseSensitive;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static io.qameta.allure.Allure.step;

public class UserLoginPage extends AuthorizedUserComponents {

    AuthorizedUserComponents authorizationUIChecks = new AuthorizedUserComponents();

    final String ENDPOINT = DemoWebShopConfiguration.LOGIN_ENDPOINT;
    final String EMAIL_FIELD_SELECTOR = UserProfileSelectors.EMAIL_SELECTOR;
    final String EMAIL_PASSWORD_SELECTOR = UserProfileSelectors.PASSWORD_SELECTOR;

    final String LOGIN_PAGE_SELECTOR = ".page.login-page";
    final String HEADER_EXPECTED_TEXT = "Welcome, Please Sign In!";
    final String REGISTER_BLOCK_SELECTOR = ".new-wrapper.register-block";
    final String LOGIN_BLOCK_SELECTOR = ".returning-wrapper";
    final String CHECKBOX_AREA_SELECTOR = ".inputs.reversed";
    final String AUTHORIZATION_ERROR_MESSAGE_SELECTOR = ".validation-summary-errors";

    final String CHECKBOX_LABEL_EXPECTED_TEXT = "Remember me?";


    final String WELCOME_TOPIC_ELEMENTS_SELECTOR = ".topic-html-content-title h2, .topic-html-content-body p";

    final SelenideElement header = $(LOGIN_PAGE_SELECTOR).$("h1");
    final SelenideElement registerButton = $("input[value = 'Register']");
    final SelenideElement loginButton = $("input[value = 'Log in']");
    final SelenideElement emailInputField = $(EMAIL_FIELD_SELECTOR);
    final SelenideElement passwordInputField = $(EMAIL_PASSWORD_SELECTOR);
    final SelenideElement checkboxInput = $(CHECKBOX_AREA_SELECTOR).$("input#RememberMe");
    final SelenideElement checkboxLabel = $(CHECKBOX_AREA_SELECTOR).$("label[for='RememberMe']");
    final SelenideElement forgotPassword = $(Selectors.byLinkText("Forgot password?"));

    final List<String> WELCOME_TOPIC_EXPECTED_TEXTS = List.of(
            "Welcome to our store",
            "Welcome to the new Tricentis store!",
            "Feel free to shop around and explore everything."
    );


    public UserLoginPage open() {
        Selenide.open(ENDPOINT);
        return this;
    }

    public UserLoginPage shouldBeValid() {
        step("Проверяем что форма открылась и отображается", () -> {
            $(LOGIN_PAGE_SELECTOR).shouldBe(visible);
        });
        step("Заголовок страницы должен быть: " + HEADER_EXPECTED_TEXT, () -> {
            header.shouldHave(text(HEADER_EXPECTED_TEXT));
        });
        step("Кнопки регистрации и авторизации отображаются и доступны ", () -> {
            registerButton.shouldBe(enabled, clickable);
            loginButton.shouldBe(enabled, clickable);
        });
        step("Есть поля ввода логина и пароля в блоке 'Returning Customer'", () -> {
            emailInputField.shouldBe(visible, enabled, clickable);
            passwordInputField.shouldBe(visible, enabled, clickable);
        });
        step("Чек-бокс " + CHECKBOX_LABEL_EXPECTED_TEXT + "отображается и доступен", () -> {
            checkboxInput.shouldBe(enabled, clickable);
            checkboxLabel.shouldBe(visible).shouldHave(text(CHECKBOX_LABEL_EXPECTED_TEXT));
        });
        return this;
    }

    public UserLoginPage clickRegisterButton() {
        registerButton.click();
        return this;
    }

    public UserLoginPage clickLoginButton() {
        loginButton.click();
        return this;
    }

    public UserLoginPage clickForgotPassword() {
        forgotPassword.click();
        return this;
    }

    public UserLoginPage clickAccountLink() {
        authorizationUIChecks.clickOnUserAccountLink();
        return this;
    }

    public UserLoginPage setRememberMeCheckbox() {
        checkboxInput.click();
        return this;
    }

    public UserLoginPage setEmail(String email) {
        emailInputField.setValue(email);
        return this;
    }

    public UserLoginPage setPassword(String password) {
        passwordInputField.setValue(password);
        return this;
    }

    public UserLoginPage setUserEmailAndPassword(User user) {
        setEmail(user.getEmail());
        setPassword(user.getPassword());
        return this;
    }

    public UserLoginPage loginWithUserData(User user) {
        setUserEmailAndPassword(user);
        clickLoginButton();
        return this;
    }

    public UserLoginPage shouldContainsProfileLinkWithEmail(String email) {
        authorizationUIChecks.verifyProfileLinkContainsEmail(email);
        return this;
    }

    // Оптимизированная проверка текущей позиции на сайте по URL и welcome-тексту
    public UserLoginPage urlShouldBeMainPageURL() {
        // Некрасиво и больно дописываем слэш под HTTP стандарт...
        Selenide.webdriver().shouldHave(WebDriverConditions.url(DemoWebShopConfiguration.BASE_URL + "/"));
        return this;
    }

    public UserLoginPage shouldContainsWelcomeText() {
        $$(WELCOME_TOPIC_ELEMENTS_SELECTOR).shouldHave(
                exactTextsCaseSensitive(WELCOME_TOPIC_EXPECTED_TEXTS)
        );
        return this;
    }

    public UserLoginPage verifyUserProfileContainsUserData(User user) {
        authorizationUIChecks.verifyProfileFieldsContainsUserData(user);
        return this;
    }

    public UserLoginPage shouldContainErrorText(String errorText){
        $(AUTHORIZATION_ERROR_MESSAGE_SELECTOR).shouldHave(text(errorText));
        return this;
    }
}