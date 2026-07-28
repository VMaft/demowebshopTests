package dto;

import api.Registration;
import api.RegistrationResponseHandler;
import dto.users.RegisteredUser;
import dto.users.User;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class RegisteredUserProvider {
    private static final Logger log = LoggerFactory.getLogger(RegisteredUserProvider.class);
    private final Registration registration = new Registration();
    private final RegistrationResponseHandler registrationHandler = new RegistrationResponseHandler(registration);

    private RegisteredUser.Builder registerUser(User user) {
        // Отправляем POST-запрос на создание пользователя
        Response postResponse = registration.sendRegisterUserRequest(user);

        // Валидируем ответ POST-запроса и возвращаем респонс редиректа с результатом регистрации
        Response redirectedResponse = registrationHandler.handleRegistrationResponse(postResponse);

        String registrationResultMessage = registrationHandler.getRegistrationResultMessage(redirectedResponse);
        assertThat(registrationHandler.isRegistrationSuccessful(redirectedResponse)).isTrue();
        log.info("Пользователь успешно зарегистрирован. UserData: {}", user);

        return RegisteredUser.Builder.with()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .password(user.getPassword())
                .cookies(redirectedResponse.getCookies())
                .headers(redirectedResponse.getHeaders())
                .registrationResult(registrationResultMessage);
    }

    public RegisteredUser getRegisterRandomUser() {
        return registerUser(RandomUserProvider.getRandomUser()).build();
    }


    public RegisteredUser getRegisterUser(User user){
        return registerUser(user).build();
    }
}
