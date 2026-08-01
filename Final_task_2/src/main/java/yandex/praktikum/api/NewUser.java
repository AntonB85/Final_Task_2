package yandex.praktikum.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import yandex.praktikum.TestData;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

public class NewUser {
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Регистрация нового пользователя
    public Response registerUser(TestData.RegistrationRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(TestData.BASE_URL + TestData.REGISTER_API)
                .then()
                .extract()
                .response();
    }

    // Авторизация пользователя по email и паролю
    public Response loginUser(TestData.AuthorizationRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(TestData.BASE_URL + TestData.LOGIN_API)
                .then()
                .extract()
                .response();
    }

    // Обновление данных пользователя с авторизацией
    public Response updateUser(TestData.UpdateRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .patch(TestData.BASE_URL + TestData.UPDATE_API)
                .then()
                .extract()
                .response();
    }

    // Обновление данных пользователя без авторизации
    public Response updateWOAuth(TestData.UpdateRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .patch(TestData.BASE_URL + TestData.UPDATE_API)
                .then()
                .extract()
                .response();
    }

    // Удаление пользователя с авторизацией
    public Response deleteUser() throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .body("{}")
                .when()
                .delete(TestData.BASE_URL + TestData.UPDATE_API)
                .then()
                .extract()
                .response();
    }

    // Проверка успешного удаления учётной записи (статус 202)
    public void verifySuccessfulDelete(Response response) {
        response.then()
                .statusCode(202)
                .body("success", is(true))
                .body("message", is("User successfully removed"));
    }
}
