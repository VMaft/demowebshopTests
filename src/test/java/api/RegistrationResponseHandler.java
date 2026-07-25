package api;

import io.restassured.response.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tests.data.enums.RegistrationMessages;

import java.util.Map;

/**
 * Класс-обработчик POST-запроса регистрации пользователей в demowebshop.
 * <p>
 * Решает проблему отсутствия в RestAssured автоматического следования редиректов по результату POST-запросов.
 * <p>
 * Исторически RestAssured поддерживает авторедирект только для Get-запросов.
 **/
public class RegistrationResponseHandler {
    private static final Logger log = LoggerFactory.getLogger(RegistrationResponseHandler.class);

    private final Registration registration;

    public RegistrationResponseHandler(Registration registration) {
        this.registration = registration;
    }

    /**
     * Метод валидации статус-кода ответа от сервера на POST/register
     * @param response объект Response вызова POST/register регистрации пользователя.
     **/
    public Response handleRegistrationResponse(Response response) {
        log.info("Получен ответ на запрос регистрации пользователя со статусом: {}", response.statusCode());
        log.info("Инициирована обработка ответа");
        switch (response.statusCode()) {
            case 200: {
                return handleFunctionalError(response);
            }
            case 302: {
                String redirectEndpoint = response.getHeader("Location");
                return handleRedirect(redirectEndpoint, response.getCookies());
            }
            case 400: {
                log.info("Получен Bad Request. Лог ответа сервера:");
                logResponseInfo(response);
                return response;
            }
            default: {
                log.info("Получен непредвиденный ответ от сервера. Status-code:{}", response.getStatusCode());
                logResponseInfo(response);
                return response;
            }
        }
    }

    /**
     * Метод для API-имитации редиректа в процессе регистрации пользователя в demodwebshop
     * Параметры:
     * @param redirectEndpoint принимает текст заголовка Location из ответа метода регистрации.
     * @param cookies сессионные куки.
     * @return Делегирует Response объект для последующей обработки в тестах.
     **/
    private Response handleRedirect(String redirectEndpoint, Map<String, String> cookies) {
        if (redirectEndpoint == null || redirectEndpoint.isEmpty()) {
            log.error("Не передана редирект ссылка.");
            log.error("Ошибка при регистрации пользователя");
            throw new IllegalArgumentException("Unexpected parameters received in handleRedirect methods." +
                    "RedirectEndpoint and cookies must not be null or empty.");
        }
        if (cookies.isEmpty()) {
            log.error("Не переданы cookie. Невозможно завершить редирект.");
            throw new IllegalArgumentException("Unexpected parameters received in handleRedirect methods." +
                    "RedirectEndpoint and cookies must not be null or empty.");
        }
        log.info("Перехожу по редирект-ссылке: /{}", redirectEndpoint);
        return registration.sendGetRequest(redirectEndpoint, cookies);
    }

    /**
     * Метод обертка для поиска ошибок валидации данных пользователя при регистрации через POST/register
     * <p>
     * @param response объект Response вызова POST/register регистрации пользователя.
     * @return Делегирует @Response обработку response для последующего использования в тестах
     **/
    public Response handleFunctionalError(Response response) {
        String validationError = searchValidRegisterError(response);
        log.info("Проверяем наличие ошибок.");
        log.info("Validation summary errors: \"{}\"", validationError);

        if (validationError == null) {
            log.info("Получена непредвиденная ошибка. Параметры ответа:");
            logResponseInfo(response);
        }
        return response;
    }

    /**
     * Метод для проверки успешности регистрации.
     * <p>
     * @param response объект Response вызова GET/register метода.
     * @return true в случае совпадения статус кода и наличия сообщения об успехе
     **/
    public boolean isRegistrationSuccessful(Response response) {
        if (response.getStatusCode() == 200) {
            String body = response.getBody().asString();
            return body.contains(RegistrationMessages.REGISTRATION_SUCCESS.message);
        }
        return false;
    }

    /**
     * Метод поиска и обработки валидных ошибок в случае если POST/register вернул статус-код 200, вместо редиректа
     * <p>
     * @param response объект Response вызова POST/register регистрации пользователя. Из response которого парсится
     *                 html страница ответа сервера. Далее по селекторам осуществляет поиск ошибок валидации данных
     *                 пользователя.
     * @return Возвращает текст ошибки в случае совпадения по селектору.
     **/
    private String searchValidRegisterError(Response response) {
        Document pageDocument = Jsoup.parse(response.getBody().asString());

        // Ищем валидные ошибки в теле ответа запроса.
        Element errorBlock = pageDocument.select(".validation-summary-errors").first();
        if (errorBlock != null) {
            return errorBlock.text();
        } else {
            String errorsTexts = pageDocument.select("[class*=error], [id*=error]").text();
            if (!errorsTexts.isBlank()) return errorsTexts;
        }
        return null;
    }

    private void logResponseInfo(Response response) {
        log.info("Status: {}", response.getStatusCode());
        log.info("Cookies: {}", response.getCookies());
        log.info("Headers: {}", response.getHeaders());
        log.info("Body preview: {}", response.getBody().asString());
    }

    /**
     * Метод поиска и обработки валидных ошибок в случае если POST/register вернул статус-код 200, вместо редиректа
     * <p>
     * @param response объект Response вызова POST/register регистрации пользователя. Из response которого парсится
     *                 html страница ответа сервера. По селектору осуществляет поиск результата регистарции
     *                 пользователя.
     * @return Возвращает текст блока result из html тела ответа.
     **/
    public String getRegistrationResultMessage(Response response) {
        Document resultDocument = Jsoup.parse(response.getBody().asString());
        return resultDocument.select(".result").text();
    }
}
