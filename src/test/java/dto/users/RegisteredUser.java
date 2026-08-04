package dto.users;

import dto.enums.Gender;
import io.restassured.http.Headers;

import java.util.Map;

public class RegisteredUser extends User {
    private final Map<String, String> cookies;
    private final Headers headers;
    private final String registrationResult;

    public RegisteredUser(
            String firstName,
            String lastName,
            String email,
            String password,
            Gender gender,
            Map<String, String> cookies,
            Headers headers,
            String registrationResult
    ) {
        super(firstName, lastName, email, password, gender);

        if (firstName == null || firstName.trim().isEmpty()
                || lastName == null || lastName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || gender == null) {
            throw new IllegalArgumentException(
                    String.format("""
                                    Невозможно зарегистрировать пользователя без обязательных данных. User {" +
                                    firstName: %s
                                    lastName: %s
                                    email: %s
                                    gender: %s
                                    password: %s
                                    """,
                            firstName, lastName, email, gender, password)
            );
        }
        this.cookies = cookies;
        this.headers = headers;
        this.registrationResult = registrationResult;
    }

    public Map<String, String> getCookies() {
        return cookies;
    }

    public Headers getHeaders() {
        return headers;
    }

    public String getRegistrationResult() {
        return registrationResult;
    }

    @Override
    public String toString() {
        return "{ RegisteredUser = [Gender: " + getGender() +
                ", FirstName: \"" + getFirstName() +
                "\", LastName: \"" + getLastName() +
                "\", Email: \"" + getEmail() +
                "\", Password: \"" + getPassword() +
                "\", Cookies: \"" + cookies +
                "\", Response Headers: \"" + headers +
                "\", Registration result: \"" + registrationResult +
                "\"] }";
    }
}