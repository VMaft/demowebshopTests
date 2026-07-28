package tests.data.sources;

import dto.DefaultUserProvider;
import dto.RandomUserProvider;
import dto.RegisteredUserProvider;
import dto.users.RegisteredUser;
import dto.users.User;
import org.junit.jupiter.params.provider.Arguments;
import tests.UserLoginTests;
import tests.UserRegistrationTests;
import tests.data.enums.ValidationErrors;

import java.util.stream.Stream;

/**
 * Базовый класс-хранилище данных для параметризованных тестов авторизации и регистрации пользователей.
 * <br/>Пример вызова method source для параметризованного теста:
 * <pre>{@code
 *       // Необходимо передавать явный путь к методу и классу провайдера относительно класса теста
 *       @MethodSource(
 *           "tests.data.sources.UserRegistrationTestDataProvider#invalidUserDataAndExpectedRequireMessages")
 *       @DisplayName("Валидация полей")
 *       @ParameterizedTest(name = "{index}. Пользователь {0} не может быть зарегистрирован.")
 *       void userCanNotBeRegisteredWithoutRequiredData(
 *           String caseName, // В параметры теста передаются параметры MethodSource
 *                            // в порядке указанном в источнике
 *           String requiredDataMessage,
 *           User user ) {
 *              //... test steps and logic... //
 *           }
 * }</pre>
 **/
public class UserAuthorizationTestsDataProvider {

    /**
     * Реализация MethodSource для теста {@link UserRegistrationTests userCanNotBeRegisteredWithoutRequiredData}
     * @caseName краткое описание кейса для динамической подстановки в название класса
     * @ValidationErrors.ERROR_TYPE.getMessage ожидаемая ошибка из {@link ValidationErrors}
     * @User DTO с данными дефолтного пользователя из провайдера {@link DefaultUserProvider}
     * @return
     */
    private static Stream<Arguments> invalidUserRegistrationDataAndExpectedRequireMessages() {
        return Stream.of(
                Arguments.of("без Имени", ValidationErrors.FIRST_NAME_REQUIRED.getMessage(),
                        DefaultUserProvider.getUserWithEmptyFirstName()),
                Arguments.of("без Фамилии", ValidationErrors.LAST_NAME_REQUIRED.getMessage(),
                        DefaultUserProvider.getUserWithEmptyLastName()),
                Arguments.of("без Email", ValidationErrors.EMAIL_REQUIRED.getMessage(),
                        DefaultUserProvider.getUserWithoutEmail()),
                Arguments.of("с невалидным Email", ValidationErrors.WRONG_EMAIL.getMessage(),
                        DefaultUserProvider.getUserWithInvalidEmail()),
                Arguments.of("без Пароля", ValidationErrors.PASSWORD_REQUIRED.getMessage(),
                        DefaultUserProvider.getUserWithEmptyPassword()),
                Arguments.of("с невалидным паролем", ValidationErrors.SHORT_PASSWORDS.getMessage()
                        , DefaultUserProvider.getUserWithShortPassword())
        );
    }

    /**
     * Реализация MethodSource негативных проверок для теста {@link UserLoginTests invalidUserCanNotLogIn}
     * Внутри создаются объекты RegisteredUser и User:
     * <br/> User - случайный не зарегистрированный пользователь.
     * <br/> RegisteredUser - предварительно зарегистрированный пользователь.
     * @caseName краткое описание кейса для динамической подстановки в название класса
     * @email логин (email) из объекта данных RegisteredUser или User для авторизации
     * @password пароль из объекта данных RegisteredUser или User для авторизации
     * @expectedErrorText ожидаемый текст ошибок авторизации пользователей
     * @return
     */
    public static Stream<Arguments> invalidUserAuthorizationDataAndExpectedErrorMessages() {
        RegisteredUser registeredUser = new RegisteredUserProvider().getRegisterRandomUser();
        User randomUser = RandomUserProvider.getRandomUser();
        String ERROR_MESSAGE_HEADER = "Login was unsuccessful. Please correct the errors and try again. ";
        String CUSTOMER_NOT_FOUND_ERROR_MESSAGE = "No customer account found";
        String INCORRECT_CREDENTIAL_ERROR_MESSAGE = "The credentials provided are incorrect";

        return Stream.of(
                Arguments.of("с зарегистрированным email и некорректным паролем",
                        registeredUser.getEmail(),
                        randomUser.getPassword(),
                        ERROR_MESSAGE_HEADER + INCORRECT_CREDENTIAL_ERROR_MESSAGE),
                Arguments.of("с некорректным email и зарегистрированным паролем",
                        randomUser.getEmail(),
                        registeredUser.getPassword(),
                        ERROR_MESSAGE_HEADER + CUSTOMER_NOT_FOUND_ERROR_MESSAGE),
                Arguments.of("с некорректным email и некорректным паролем",
                        randomUser.getEmail(),
                        randomUser.getPassword(),
                        ERROR_MESSAGE_HEADER + CUSTOMER_NOT_FOUND_ERROR_MESSAGE),
                Arguments.of("без email и зарегистрированным паролем",
                        "",
                        registeredUser.getPassword(),
                        ERROR_MESSAGE_HEADER + CUSTOMER_NOT_FOUND_ERROR_MESSAGE),
                Arguments.of("с зарегистрированным email и без пароля",
                        registeredUser.getEmail(),
                        "",
                        ERROR_MESSAGE_HEADER + INCORRECT_CREDENTIAL_ERROR_MESSAGE),
                Arguments.of("без email и пароля",
                        registeredUser.getEmail(),
                        randomUser.getPassword(),
                        ERROR_MESSAGE_HEADER + INCORRECT_CREDENTIAL_ERROR_MESSAGE)
        );
    }
}