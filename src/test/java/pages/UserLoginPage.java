package pages;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import config.DemoWebShopConfiguration;
import dto.users.User;
import pages.components.AuthorizedUserComponents;
import pages.components.UserProfileSelectors;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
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
    final String CHECKBOX_LABEL_EXPECTED_TEXT = "Remember me?";

    final SelenideElement header = $(LOGIN_PAGE_SELECTOR).$("h1");
    final SelenideElement registerButton = $("input[value = 'Register']");
    final SelenideElement loginButton = $("input[value = 'Log in']");
    final SelenideElement emailInputField = $(EMAIL_FIELD_SELECTOR);
    final SelenideElement passwordInputField = $(EMAIL_PASSWORD_SELECTOR);
    final SelenideElement checkboxInput = $(CHECKBOX_AREA_SELECTOR).$("input#RememberMe");
    final SelenideElement checkboxLabel = $(CHECKBOX_AREA_SELECTOR).$("label[for='RememberMe']");
    final SelenideElement forgotPassword = $(Selectors.byLinkText("Forgot password?"));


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

    public UserLoginPage clickForgotPassword(){
        forgotPassword.click();
        return this;
    }

    public UserLoginPage setRememberMeCheckbox(){
        checkboxInput.click();
        return this;
    }

    public UserLoginPage setEmail(String email){
        emailInputField.setValue(email);
        return this;
    }

    public UserLoginPage setPassword(String password){
        passwordInputField.setValue(password);
        return this;
    }

    public UserLoginPage setUserEmailAndPassword(User user){
        setEmail(user.getEmail());
        setPassword(user.getPassword());
        return this;
    }

    public UserLoginPage loginWithUser(User user){
        setUserEmailAndPassword(user);
        clickLoginButton();
        return this;
    }

    public UserLoginPage shouldContainsProfileLinkWithEmail(String email) {
        authorizationUIChecks.verifyProfileLinkContainsEmail(email);
        return this;
    }

    public UserLoginPage verifyUserProfileContainsUserData(User user) {
        authorizationUIChecks.verifyProfileFieldsContainsUserData(user);
        return this;
    }
}