package http;

import io.restassured.RestAssured;

import org.hamcrest.Matcher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.org.hamcrest.CoreMatchers;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class HttpServerLauncherTest {
    private HttpServerLauncher server;
    private String token;

    @BeforeEach
    void start() throws IOException {
        server = new HttpServerLauncher();
        server.start(8080);

        RestAssured.port = 8080;

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        token = RestAssured.given()
                .contentType("application/json")
                .body("{\"username\":\"admin\",\"password\":\"admin\"}")
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @AfterEach
    void cleanUp() {
        server.stop();
    }

    @Test
    void shoundntLetInWithoutToken() {
        RestAssured.given()
                .expect()
                .statusCode(401)
                .when()
                .get("/products/1");
    }

    @Test
    void shouldGetProductById() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .expect()
                .statusCode(200)
                .body("name", (Matcher<?>) CoreMatchers.is("ручка"))
                .when()
                .get("/products/541");
    }

    @Test
    void shouldCreateProduct() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("{\"name\":\"олівець\",\"amount\":5,\"price\":50.0,\"category\":\"канцелярія\"}")
                .expect()
                .statusCode(201)
                .body("name", (Matcher<?>) CoreMatchers.is("олівець"))
                .when()
                .put("/products");
    }

}
