package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static yandex.praktikum.TestData.BASE_URL;
import static yandex.praktikum.TestData.ORDERS_API;

public class NewOrder {
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Создание заказа с авторизацией
    public Response createOrder(TestData.OrderRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(BASE_URL + ORDERS_API)
                .then()
                .extract()
                .response();
    }

    // Создание заказа без авторизации
    public Response createOrderWOAuth(TestData.OrderRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(BASE_URL + ORDERS_API)
                .then()
                .extract()
                .response();
    }

    // Получение списка всех заказов
    public Response getOrdersList() {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .when()
                .get(BASE_URL + ORDERS_API + "/all")
                .then()
                .extract()
                .response();
    }

    // Получение списка всех заказов без авторизации
    public Response getOrdersListWOAuth() {
        return given()
                .contentType(ContentType.JSON)
                .when()
                .get(BASE_URL + ORDERS_API + "/all")
                .then()
                .extract()
                .response();
    }

    // Получение заказов конкретного пользователя с авторизацией
    public Response getUserOrders() {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .when()
                .get(BASE_URL + ORDERS_API)
                .then()
                .extract()
                .response();
    }

    // Получение заказов конкретного пользователя без авторизации
    public Response getUserOrdersWOAuth() {
        return given()
                .contentType(ContentType.JSON)
                .when()
                .get(BASE_URL + ORDERS_API)
                .then()
                .extract()
                .response();
    }
}
