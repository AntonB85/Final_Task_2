package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@DisplayName("Тесты обновления пользователя")
@TestMethodOrder(org.junit.jupiter.api.MethodOrderer.OrderAnnotation.class)
public class UserUpdateTest {

    private final NewUser user = new NewUser();

    @BeforeEach
    @DisplayName("Регистрация пользователя перед каждым тестом")
    @Description("Создаём пользователя для тестов обновления")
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
    @DisplayName("Успешное обновление email")
    @Description("Обновляем email существующего пользователя")
    public void testUpdateUserSuccessfullyWithEmail() throws JsonProcessingException {

        // Выполняем запрос на обновление данных
        Response response = user.updateUser(TestData.UPD_NEW_LOGIN_REQUEST);

        // Проверяем успешность обновления и сверяем данные
        verifyUpdateSuccessful(response, TestData.UPD_NEW_LOGIN_REQUEST);
    }

    @Test
    @Order(2)
    @DisplayName("Успешное обновление password")
    @Description("Обновляем password существующего пользователя")
    public void testUpdateUserSuccessfullyWithPassword() throws JsonProcessingException {

        // Выполняем запрос на обновление данных
        Response response = user.updateUser(TestData.UPD_NEW_PASSWORD_REQUEST);

        // Проверяем успешность обновления и сверяем данные
        verifyUpdateSuccessful(response, TestData.UPD_NEW_PASSWORD_REQUEST);
    }

    @Test
    @Order(3)
    @DisplayName("Успешное обновление name")
    @Description("Обновляем name существующего пользователя")
    public void testUpdateUserSuccessfullyWithName() throws JsonProcessingException {

        // Выполняем запрос на обновление данных
        Response response = user.updateUser(TestData.UPD_NEW_NAME_REQUEST);

        // Проверяем успешность обновления и сверяем данные
        verifyUpdateSuccessful(response, TestData.UPD_NEW_NAME_REQUEST);
    }

    @Test
    @Order(4)
    @DisplayName("Обновление email без авторизации")
    @Description("Попытка обновить email без токена авторизации должна завершиться ошибкой 401")
    public void testUpdateUserWithEmailWithoutAuth() throws JsonProcessingException {

        // Выполняем запрос на обновление данных без авторизации
        Response response = user.updateWOAuth(TestData.UPD_NEW_LOGIN_REQUEST);

        // Проверяем ошибку отсутствия авторизации
        verifyUnauthorizedError(response);
    }

    @Test
    @Order(5)
    @DisplayName("Обновление password без авторизации")
    @Description("Попытка обновить password без токена авторизации должна завершиться ошибкой 401")
    public void testUpdateUserWithPasswordWithoutAuth() throws JsonProcessingException {

        // Выполняем запрос на обновление данных без авторизации
        Response response = user.updateWOAuth(TestData.UPD_NEW_PASSWORD_REQUEST);

        // Проверяем ошибку отсутствия авторизации
        verifyUnauthorizedError(response);
    }

    @Test
    @Order(6)
    @DisplayName("Обновление name без авторизации")
    @Description("Попытка обновить name без токена авторизации должна завершиться ошибкой 401")
    public void testUpdateUserWithNameWithoutAuth() throws JsonProcessingException {

        // Выполняем запрос на обновление данных без авторизации
        Response response = user.updateWOAuth(TestData.UPD_NEW_NAME_REQUEST);

        // Проверяем ошибку отсутствия авторизации
        verifyUnauthorizedError(response);
    }

    @Step("Проверка успешного обновления и сверка данных")
    private void verifyUpdateSuccessful(Response response, TestData.UpdateRequest expected) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.email", is(expected.getEmail()))
                .body("user.name", is(expected.getName()));

        // Временно
        System.out.println("=== Обновление пользователя успешно ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("==========================================");
    }

    @AfterEach
    @DisplayName("Удаление тестовых данных")
    @Description("Чистим тестовые данные после каждого теста")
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

    @Step("Проверка успешного удаления учётной записи (статус 202 и поля)")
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

    @Step("Проверка ошибки отсутствия авторизации (статус 401)")
    private void verifyUnauthorizedError(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(401);

        // Временно
        System.out.println("=== Обновление без авторизации (ошибка 401) ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("==================================================");
    }
}
