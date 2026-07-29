package yandex.praktikum;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Random;

public class TestData {

    // ОБЩЕЕ:
    public static final String BASE_URL = "https://qa-stellarburgers.education-services.ru/";
    public static final String REGISTER_API = "api/auth/register";
    public static final String LOGIN_API = "api/auth/login";
    public static final String UPDATE_API = "api/auth/user";

    public static final String VALID_EMAIL = "login_007@yandex.ru";
    public static final String INVALID_EMAIL = "login_000";
    public static final String UPD_EMAIL = "login_new@yandex.ru";
    public static final String VALID_PASSWORD = "Password_001";
    public static final String INVALID_PASSWORD = "Password_000";
    public static final String UPD_PASSWORD = "Password_new";
    public static final String VALID_NAME = "Илларион";
    public static final String UPD_NAME = "Митрофан";

    public static String accessToken;
    public static String refreshToken;



    // Классы-модели с Lombok
    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegistrationRequest {
        private String email;
        private String password;
        private String name;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorizationRequest {
        private String email;
        private String password;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String email;
        private String password;
        private String name;
    }

    // Тест на регистрацию

    public static final RegistrationRequest REG_VALID_USER_REQUEST =
            new RegistrationRequest(VALID_EMAIL, VALID_PASSWORD, VALID_NAME);

    public static final RegistrationRequest REG_WO_LOGIN_REQUEST =
            new RegistrationRequest(null, VALID_PASSWORD, VALID_NAME);

    public static final RegistrationRequest REG_WO_PASSWORD_REQUEST =
            new RegistrationRequest(VALID_EMAIL, null, VALID_NAME);

    public static final RegistrationRequest REG_WO_NAME_REQUEST =
            new RegistrationRequest(VALID_EMAIL, VALID_PASSWORD, null);

    // Тест на авторизацию

    public static final AuthorizationRequest AUT_VALID_REQUEST =
            new AuthorizationRequest(VALID_EMAIL, VALID_PASSWORD);

    public static final AuthorizationRequest AUT_INVALID_LOGIN_REQUEST =
            new AuthorizationRequest(INVALID_EMAIL, VALID_PASSWORD);

    public static final AuthorizationRequest AUT_INVALID_PASSWORD_REQUEST =
            new AuthorizationRequest(VALID_EMAIL, INVALID_PASSWORD);

    public static final AuthorizationRequest AUT_WO_LOGIN_REQUEST =
            new AuthorizationRequest(null, VALID_PASSWORD);

    public static final AuthorizationRequest AUT_WO_PASSWORD_REQUEST =
            new AuthorizationRequest(VALID_EMAIL, null);

    // Тест на обновление данных

    public static final UpdateRequest UPD_NEW_LOGIN_REQUEST =
            new UpdateRequest(UPD_EMAIL, VALID_PASSWORD, VALID_NAME);

    public static final UpdateRequest UPD_NEW_PASSWORD_REQUEST =
            new UpdateRequest(VALID_EMAIL, UPD_PASSWORD, VALID_NAME);

    public static final UpdateRequest UPD_NEW_NAME_REQUEST =
            new UpdateRequest(VALID_EMAIL, VALID_PASSWORD, UPD_NAME);
}
