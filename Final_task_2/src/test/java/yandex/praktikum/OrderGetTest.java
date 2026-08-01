package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

import yandex.praktikum.api.NewOrder;
import yandex.praktikum.api.NewUser;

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
    }

    @Step("Проверка успешного получения списка заказов пользователя (статус 200, размер = 3)")
    private void verifySuccessfulGetUserOrders(Response response) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue())
                .body("orders.size()", is(3));
    }

    @Step("Проверка ошибки отсутствия авторизации (статус 401)")
    private void verifyUnauthorizedGetOrders(Response response) {
        response.then()
                .statusCode(401);
    }

    @AfterEach
    @DisplayName("Удаление тестовых данных")
    @Description("Чистим тестовые данные после каждого теста")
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
