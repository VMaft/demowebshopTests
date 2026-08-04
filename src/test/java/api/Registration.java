package api;

import config.DemoWebShopConfiguration;
import dto.RandomUserProvider;
import dto.users.User;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class Registration {
    private static final Logger log = LoggerFactory.getLogger(Registration.class);

    private static final String BASE_URL = DemoWebShopConfiguration.BASE_URL;
    private static final Map<String, String> REQUEST_HEADERS = DemoWebShopConfiguration.BASE_REQUEST_HEADERS;
    private static final String REGISTER_ENDPOINT = DemoWebShopConfiguration.REGISTER_ENDPOINT;

    private String csrfToken;
    private RequestSpecBuilder requestSpecBuilder;

    private void initSession() {
        Response initRequestResponse = sendGetRequest();
        csrfToken = getCSRFTokenFrom(initRequestResponse);

        if (log.isInfoEnabled()) {
            log.info("Получен CSRF-токен. Token:{}", csrfToken);
        }

        requestSpecBuilder = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .addCookies(initRequestResponse.getCookies())
                .addHeaders(REQUEST_HEADERS);

        log.info("Сессия инициализирована. Установлены Cookie: {}", initRequestResponse.getCookies());
    }

    private Response sendGetRequest() {
        return sendGetRequest(REGISTER_ENDPOINT, new HashMap<>());
    }

    public Response sendGetRequest(String endpoint, Map<String, String> cookies) {
        return given()
                .cookies(cookies != null ? cookies : new HashMap<>())
                .baseUri(BASE_URL)
                .get(endpoint)
                .then()
                .statusCode(200)
                .extract().response();
    }

    public Response sendRegisterUserRequest(User user) {
        initSession();
        return given()
                .redirects().follow(true)
                .spec(requestSpecBuilder.build())
                .formParam("__RequestVerificationToken", csrfToken)
                .formParam("FirstName", user.getFirstName())
                .formParam("LastName", user.getLastName())
                .formParam("Email", user.getEmail())
                .formParam("Password", user.getPassword())
                .formParam("ConfirmPassword", user.getPassword())
                .formParam("Gender", user.getGender().getApiValue())
                .formParam("register-button", "Register")
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .extract().response();
    }

    // Токен CSRF генерируется сервером автоматически и отправляется в ответ на Get запрос в виде HTML-кода.
    private String getCSRFTokenFrom(Response response) {
        // Извлекаем HTML из респонса
        String htmlResponse = response.getBody().asString();
        Document pageDocument = Jsoup.parse(htmlResponse);

        Element __requestVerificationToken = pageDocument
                .select("input[name='__RequestVerificationToken']").first();

        assertNotNull(__requestVerificationToken);
        return __requestVerificationToken.attr("value");
    }
}