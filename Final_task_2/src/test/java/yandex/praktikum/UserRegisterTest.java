package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

import yandex.praktikum.api.NewUser;

@DisplayName("Тесты регистрации пользователей")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserRegisterTest {

    private final NewUser user = new NewUser();

    @Test
    @Order(1)
    @DisplayName("Успешная регистрация пользователя")
    @Description("В запросе передаются валидные email, password и name")
    public void testRegisterUserSuccessfully() throws JsonProcessingException {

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
    }


    @Test
    @Order(2)
    @DisplayName("Попытка повторной регистрации пользователя")
    @Description("Выполняем два запроса с одинаковыми данными")
    public void testDoubleRegisterUser() throws JsonProcessingException {

        // Выполняем первый запрос на регистрацию пользователя
        Response firstResponse = user.registerUser(TestData.REG_VALID_USER_REQUEST);
        // Сохраняем токены для последующего удаления пользователя
        saveTokens(firstResponse);
        // Выполняем второй запрос на регистрацию пользователя
        Response secondResponse = user.registerUser(TestData.REG_VALID_USER_REQUEST);
        // Проверяем успешность регистрации
        verifyDoubleRegistration(secondResponse);

    }

    @Step("Сохранение токенов для последующего удаления пользователя")
    private void saveTokens(Response firstResponse) {
        String responseBody = firstResponse.asString();
        JSONObject jsonObject = new JSONObject(responseBody);

        // Сохраняем токены из ответа
        TestData.accessToken = jsonObject.getString("accessToken");
        TestData.refreshToken = jsonObject.getString("refreshToken");
    }

    @Step("Проверка создания учётной записи (статус 403 и message: User already exists)")
    private void verifyDoubleRegistration(Response secondResponse) {
        secondResponse.then()
                // Проверяем statusCode
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("User already exists"));
    }



    @Test
    @Order(3)
    @DisplayName("Регистрация пользователя с отсутствующим email")
    @Description("В запросе отсутствует email")
    public void testRegisterUserWOLogin() throws JsonProcessingException {

        // Выполняем запрос на регистрацию пользователя
        Response response = user.registerUser(TestData.REG_WO_LOGIN_REQUEST);
        // Проверяем успешность регистрации
        verifyRegisterUserWOFields(response);
    }

    @Test
    @Order(4)
    @DisplayName("Регистрация пользователя с отсутствующим password")
    @Description("В запросе отсутствует password")
    public void testRegisterUserWOPassword() throws JsonProcessingException {

        // Выполняем запрос на регистрацию пользователя
        Response response = user.registerUser(TestData.REG_WO_PASSWORD_REQUEST);
        // Проверяем успешность регистрации
        verifyRegisterUserWOFields(response);
    }

    @Test
    @Order(5)
    @DisplayName("Регистрация пользователя с отсутствующим name")
    @Description("В запросе отсутствует name")
    public void testRegisterUserWONAME() throws JsonProcessingException {

        // Выполняем запрос на регистрацию пользователя
        Response response = user.registerUser(TestData.REG_WO_NAME_REQUEST);
        // Проверяем успешность регистрации
        verifyRegisterUserWOFields(response);
    }

    @Step("Проверка создания учётной записи (статус 403 и поля не пустые)")
    private void verifyRegisterUserWOFields(Response response) {
        response.then()
                // Проверяем statusCode
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }


    @AfterEach
    @DisplayName("Удаление тестовых данных")
    @Description("Чистим тестовые данные, если создание учетной записи прошло успешно")
    public void clearUp() throws JsonProcessingException {

        // Проверяем, что токены были сохранены (значит пользователь был создан)
        if (TestData.accessToken == null || TestData.refreshToken == null) {
            return;
        }

        // Выполняем запрос на удаление пользователя
        Response response = user.deleteUser();

        // Проверяем успешность удаления
        user.verifySuccessfulDelete(response);

        // Очищаем токены
        TestData.accessToken = null;
        TestData.refreshToken = null;
    }


}
