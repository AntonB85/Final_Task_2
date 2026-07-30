package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@DisplayName("Тесты авторизации пользователей")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserLoginTest {

    private final NewUser user = new NewUser();

    @BeforeEach
    @DisplayName("Регистрация пользователя перед каждым тестом")
    @Description("Создаём пользователя для тестов авторизации")
    public void registerBeforeEach() throws JsonProcessingException {

        // Выполняем запрос на регистрацию пользователя
        Response response = user.registerUser(TestData.REG_VALID_USER_REQUEST);
        // Проверяем успешность регистрации
        verifySuccessfulRegistration(response);
    }

    @Step("Проверка успешного создания учётной записи (статус 200 и поля не пустые)")
    private void verifySuccessfulRegistration(Response response) {
        String responseBody = response.asString();
        JSONObject jsonObject = new JSONObject(responseBody);

        // Сохраняем токены из ответа
        TestData.accessToken = jsonObject.getString("accessToken");
        TestData.refreshToken = jsonObject.getString("refreshToken");

        response.then()
                // Проверяем statusCode
                .statusCode(200)
                .body("user", notNullValue())
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        // Временно
        System.out.println("=== Создание учетной записи ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("===============================" );
    }

    @Test
    @Order(1)
    @DisplayName("Успешная авторизация пользователя")
    @Description("В запросе передаются валидные login и password")
    public void testLoginUserSuccessfully() throws JsonProcessingException {

        // Выполняем запрос на авторизацию пользователя
        Response response = user.loginUser(TestData.AUT_VALID_REQUEST);

        // Проверяем успешность авторизации
        verifyUserLogin(response);
    }

    @Step("Проверка успешной авторизации (статус 200 и поля не пустые)")
    private void verifyUserLogin(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        // Временно
        System.out.println("=== Авторизация пользователя ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("================================");
    }

    @Test
    @Order(2)
    @DisplayName("Авторизация с невалидным login")
    @Description("В запросе передаётся невалидный login")
    public void testLoginUserWithInvalidLogin() throws JsonProcessingException {

        // Выполняем запрос на авторизацию пользователя
        Response response = user.loginUser(TestData.AUT_INVALID_LOGIN_REQUEST);

        // Проверяем результат
        verifyLoginWithInvalidLogin(response);
    }

    @Step("Проверка авторизации с невалидным login (статус 401 и user: null)")
    private void verifyLoginWithInvalidLogin(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(401)
                .body("user", nullValue());

        // Временно
        System.out.println("=== Авторизация с невалидным login ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("=======================================");
    }

    @Test
    @Order(3)
    @DisplayName("Авторизация с невалидным password")
    @Description("В запросе передаётся невалидный password")
    public void testLoginUserWithInvalidPassword() throws JsonProcessingException {

        // Выполняем запрос на авторизацию пользователя
        Response response = user.loginUser(TestData.AUT_INVALID_PASSWORD_REQUEST);

        // Проверяем результат
        verifyLoginWithInvalidPassword(response);
    }

    @Step("Проверка авторизации с невалидным password (статус 401 и user: null)")
    private void verifyLoginWithInvalidPassword(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(401)
                .body("user", nullValue());

        // Временно
        System.out.println("=== Авторизация с невалидным password ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("==========================================");
    }

    @Test
    @Order(4)
    @DisplayName("Авторизация с отсутствующим login")
    @Description("В запросе не передается login")
    public void testLoginUserWOLogin() throws JsonProcessingException {

        // Выполняем запрос на авторизацию пользователя
        Response response = user.loginUser(TestData.AUT_WO_LOGIN_REQUEST);

        // Проверяем результат
        verifyLoginWOLogin(response);
    }

    @Step("Проверка авторизации с отсутствующим login (статус 401 и user: null)")
    private void verifyLoginWOLogin(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(401)
                .body("user", nullValue());

        // Временно
        System.out.println("=== Авторизация с отсутствующим login ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("===========================================");
    }

    @Test
    @Order(5)
    @DisplayName("Авторизация с отсутствующим password")
    @Description("В запросе не передается password")
    public void testLoginUserWOPassword() throws JsonProcessingException {

        // Выполняем запрос на авторизацию пользователя
        Response response = user.loginUser(TestData.AUT_WO_PASSWORD_REQUEST);

        // Проверяем результат
        verifyLoginWOPassword(response);
    }

    @Step("Проверка авторизации с отсутствующим password (статус 401 и user: null)")
    private void verifyLoginWOPassword(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(401)
                .body("user", nullValue());

        // Временно
        System.out.println("=== Авторизация с отсутствующим password ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("============================================");
    }

    @AfterEach
    @DisplayName("Удаление тестовых данных")
    @Description("Чистим тестовые данные, если создание учетной записи прошло успешно")
    public void clearUp() throws JsonProcessingException {

        // Проверяем, что токены были сохранены (значит пользователь был создан)
        if (TestData.accessToken == null || TestData.refreshToken == null) {
            System.out.println("Очистка тестовых данных не требуется");
            System.out.println("====================================");
            return;
        }

        // Выполняем запрос на удаление пользователя
        Response response = user.deleteUser();

        // Проверяем успешность удаления
        verifySuccessfulDelete(response);

        // Очищаем токены
        TestData.accessToken = null;
        TestData.refreshToken = null;
    }

    @Step("Проверка успешного удаления учётной записи (статус 202 и поля не пустые)")
    private void verifySuccessfulDelete(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(202)
                .body("success", is(true))
                .body("message", is("User successfully removed"));

        // Временно
        System.out.println("Очистка тестовых данных выполнена успешно");
        System.out.println("=========================================");
    }
}