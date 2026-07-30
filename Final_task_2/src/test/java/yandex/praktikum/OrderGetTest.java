package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@DisplayName("Тесты получения списка заказов")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrderGetTest {

    private final NewUser user = new NewUser();
    private final NewOrder order = new NewOrder();

    @BeforeEach
    @DisplayName("Регистрация пользователя и создание 3 заказов перед каждым тестом")
    @Description("Создаём пользователя, сохраняем токены и формируем 3 заказа")
    public void registerBeforeEach() throws JsonProcessingException {

        // Выполняем запрос на регистрацию пользователя
        Response response = user.registerUser(TestData.REG_VALID_USER_REQUEST);
        // Сохраняем токены
        saveTokens(response);
        // Создаём 3 заказа для тестирования получения списка
        createThreeOrders();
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

    @Step("Создание 3 заказов для тестирования")
    private void createThreeOrders() throws JsonProcessingException {
        order.createOrder(TestData.ORD_VALID_WITH_INGREDIENTS);
        order.createOrder(TestData.ORD_VALID_WITH_INGREDIENTS);
        order.createOrder(TestData.ORD_VALID_WITH_INGREDIENTS);
    }

    @Test
    @Order(1)
    @DisplayName("Получение списка всех заказов с авторизацией")
    @Description("Авторизованный пользователь получает общий список заказов")
    public void testGetAllOrdersWithAuth() {

        // Получаем список всех заказов
        Response response = order.getOrdersList();

        // Проверяем успешный ответ и размер списка
        verifySuccessfulGetAllOrders(response);
    }

    @Test
    @Order(2)
    @DisplayName("Получение списка всех заказов без авторизации")
    @Description("Неавторизованный пользователь получает общий список заказов")
    public void testGetAllOrdersWithoutAuth() {

        // Получаем список всех заказов без токена
        Response response = order.getOrdersListWOAuth();

        // Проверяем успешный ответ и размер списка
        verifySuccessfulGetAllOrders(response);
    }

    @Test
    @Order(3)
    @DisplayName("Получение заказов конкретного пользователя с авторизацией")
    @Description("Авторизованный пользователь получает заказы по токену")
    public void testGetSpecificUserOrdersWithAuth() {

        // Получаем список заказов пользователя по userId (3 заказа созданы в BeforeEach)
        Response response = order.getUserOrders();

        // Проверяем успешный ответ и размер списка
        verifySuccessfulGetUserOrders(response);
    }

    @Test
    @Order(4)
    @DisplayName("Получение заказов конкретного пользователя без авторизации")
    @Description("Неавторизованный пользователь получает заказы по userId")
    public void testGetSpecificUserOrdersWithoutAuth() {

        // Получаем список заказов пользователя по userId без токена
        Response response = order.getUserOrdersWOAuth();

        // Проверяем ошибку отсутствия авторизации
        verifyUnauthorizedGetOrders(response);
    }

    @Step("Проверка успешного получения полного списка заказов (статус 200, размер <= 50)")
    private void verifySuccessfulGetAllOrders(Response response) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue())
                .body("orders.size()", notNullValue())
                .body("orders.size()", lessThanOrEqualTo(50));

        // Временно
        System.out.println("=== Полный список заказов успешно получен ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Orders Count: " + response.jsonPath().getList("orders").size());
        System.out.println("==================================================");
    }

    @Step("Проверка успешного получения списка заказов пользователя (статус 200, размер = 3)")
    private void verifySuccessfulGetUserOrders(Response response) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue())
                .body("orders.size()", is(3));

        // Временно
        System.out.println("=== Список заказов пользователя успешно получен ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Orders Count: " + response.jsonPath().getList("orders").size());
        System.out.println("=====================================================");
    }

    @Step("Проверка ошибки отсутствия авторизации (статус 401)")
    private void verifyUnauthorizedGetOrders(Response response) {
        response.then()
                .statusCode(401);

        // Временно
        System.out.println("=== Получение заказов без авторизации (ошибка 401) ===");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("============================================================");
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
