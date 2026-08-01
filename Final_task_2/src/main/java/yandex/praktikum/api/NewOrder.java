package yandex.praktikum.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import yandex.praktikum.TestData;

import static io.restassured.RestAssured.given;

public class NewOrder {
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Создание заказа с авторизацией
    public Response createOrder(TestData.OrderRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(TestData.BASE_URL + TestData.ORDERS_API)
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
                .post(TestData.BASE_URL + TestData.ORDERS_API)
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
                .get(TestData.BASE_URL + TestData.ORDERS_API + "/all")
                .then()
                .extract()
                .response();
    }

    // Получение списка всех заказов без авторизации
    public Response getOrdersListWOAuth() {
        return given()
                .contentType(ContentType.JSON)
                .when()
                .get(TestData.BASE_URL + TestData.ORDERS_API + "/all")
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
                .get(TestData.BASE_URL + TestData.ORDERS_API)
                .then()
                .extract()
                .response();
    }

    // Получение заказов конкретного пользователя без авторизации
    public Response getUserOrdersWOAuth() {
        return given()
                .contentType(ContentType.JSON)
                .when()
                .get(TestData.BASE_URL + TestData.ORDERS_API)
                .then()
                .extract()
                .response();
    }
}
