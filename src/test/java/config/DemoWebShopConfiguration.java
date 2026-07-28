package config;

import java.util.Map;

public class DemoWebShopConfiguration {
    public static final String BASE_URL = "https://demowebshop.tricentis.com";
    public static final String REGISTER_ENDPOINT = "/register";
    public static final String LOGIN_ENDPOINT = "/login";

    public static final Map<String, String> BASE_REQUEST_HEADERS = Map.of(
            "Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7",
            "Content-Type", "application/x-www-form-urlencoded"
    );
}
