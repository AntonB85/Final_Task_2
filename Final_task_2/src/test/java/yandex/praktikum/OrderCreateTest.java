package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.*;

import java.util.Arrays;

import static org.hamcrest.Matchers.*;

@DisplayName("Тесты создания заказа")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrderCreateTest {

    private final NewUser user = new NewUser();
    private final NewOrder order = new NewOrder();

    @BeforeEach
    @DisplayName("Регистрация пользователя перед каждым тестом")
    @Description("Создаём пользователя и сохраняем токены")
    public void registerBeforeEach() throws JsonProcessingException {

        // Выполняем запрос на регистрацию пользователя
        Response response = user.registerUser(TestData.REG_VALID_USER_REQUEST);
        // Сохраняем токены
        saveTokens(response);
    }

    @Step("Сохранение токенов из ответа регистрации")
    private void saveTokens(Response response) {
        String responseBody = response.asString();
        JSONObject jsonObject = new JSONObject(responseBody);

        // Сохраняем токены из ответа
        TestData.accessToken = jsonObject.getString("accessToken");
        TestData.refreshToken = jsonObject.getString("refreshToken");

        response.then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @Order(1)
    @DisplayName("Успешное создание заказа с авторизацией и ингредиентами")
    @Description("Авторизованный пользователь создаёт заказ с валидными ингредиентами (ожидается код 200)")
    public void testCreateOrderSuccessfullyWithAuthAndIngredients() throws JsonProcessingException {

        // Выполняем запрос на создание заказа
        Response response = order.createOrder(TestData.ORD_VALID_WITH_INGREDIENTS);

        // Проверяем успешное создание
        verifySuccessfulOrderCreation(response);
    }

    @Test
    @Order(2)
    @DisplayName("Успешное создание заказа без авторизации")
    @Description("Неавторизованный пользователь создаёт заказ (ожидается код 200)")
    public void testCreateOrderWithoutAuth() throws JsonProcessingException {

        // Выполняем запрос на создание заказа без токена
        Response response = order.createOrderWOAuth(TestData.ORD_VALID_WITH_INGREDIENTS);

        // Проверяем успешное создание
        verifySuccessfulOrderCreation(response);
    }

    @Test
    @Order(3)
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Авторизованный пользователь создаёт заказ с пустым списком ингредиентов (ожидается код 400)")
    public void testCreateOrderWithEmptyIngredients() throws JsonProcessingException {

        // Формируем запрос без ингредиентов
        TestData.OrderRequest request = new TestData.OrderRequest(Arrays.asList());

        // Выполняем запрос на создание заказа
        Response response = order.createOrder(request);

        // Проверяем результат (статус зависит от реализации API)
        verify400OrderRequest(response);
    }

    @Test
    @Order(4)
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Авторизованный пользователь создаёт заказ с невалидным хешем ингредиента (ошибка 500)")
    public void testCreateOrderWithInvalidIngredientHash() throws JsonProcessingException {

        // Выполняем запрос на создание заказа с невалидным хешем
        Response response = order.createOrder(TestData.ORD_INVALID_WITH_INGREDIENTS);

        // Проверяем ошибку невалидного запроса
        verify500OrderRequest(response);
    }

    @Test
    @Order(5)
    @DisplayName("Повторное создание заказа с авторизацией")
    @Description("Авторизованный пользователь создаёт второй заказ — заказ должен быть создан")
    public void testCreateSecondOrderSuccessfully() throws JsonProcessingException {

        // Первый заказ
        Response firstResponse = order.createOrder(TestData.ORD_VALID_WITH_INGREDIENTS);

        // Второй заказ
        Response secondResponse = order.createOrder(TestData.ORD_VALID_WITH_INGREDIENTS);

        // Оба заказа должны быть созданы
        verifySuccessfulOrderCreation(firstResponse);
        verifySuccessfulOrderCreation(secondResponse);
    }

    @Step("Проверка успешного создания заказа (статус 200 и поле success = true)")
    private void verifySuccessfulOrderCreation(Response response) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());

        // Временно
        System.out.println("=== Заказ успешно создан ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Order Number: " + response.jsonPath().getInt("order.number"));
        System.out.println("=============================");
    }



    @Step("Проверка создания заказа с пустым списком ингредиентов")
    private void verify400OrderRequest(Response response) {
        response.then()
                .statusCode(400)
                .body("success", is(false))
                .body("message", not(is("User already exists")));

        // Временно
        System.out.println("=== Создание заказа без ингредиентов ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("==========================================");
    }

    @Step("Проверка невалидного запроса с неверным хешем ингредиента (статус 400)")
    private void verify500OrderRequest(Response response) {
        response.then()
                .statusCode(500);

        // Временно
        System.out.println("=== Создание заказа с неверным хешем ингредиента (ошибка 400) ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("=======================================================================");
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

    @Step("Проверка успешного удаления учётной записи (статус 202)")
    private void verifySuccessfulDelete(Response response) {
        response.then()
                .statusCode(202)
                .body("success", is(true))
                .body("message", is("User successfully removed"));

        // Временно
        System.out.println("Очистка тестовых данных выполнена успешно");
        System.out.println("=========================================");
    }
}
