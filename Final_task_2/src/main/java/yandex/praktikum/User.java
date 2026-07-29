package yandex.praktikum;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static yandex.praktikum.TestData.*;
import static io.restassured.RestAssured.given;

public class User {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Response registerUser(TestData.RegistrationRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(TestData.BASE_URL + REGISTER_API)
                .then()
                .extract()
                .response();
    }

    public Response loginUser(TestData.AuthorizationRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(TestData.BASE_URL + LOGIN_API)
                .then()
                .extract()
                .response();
    }

    public Response updateUser(TestData.UpdateRequest request) throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .patch(TestData.BASE_URL + UPDATE_API)
                .then()
                .extract()
                .response();
    }

    public Response deleteUser() throws JsonProcessingException {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", TestData.accessToken)
                .body("{}")
                .when()
                .delete(TestData.BASE_URL + UPDATE_API)
                .then()
                .extract()
                .response();
    }
}