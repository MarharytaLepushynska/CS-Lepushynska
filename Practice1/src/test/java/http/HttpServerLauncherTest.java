package http;

import Db.StorageService;
import Db.UserService;
import Tools.Product;
import entities.User;
import io.restassured.RestAssured;

import io.restassured.parsing.Parser;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.io.IOException;

class HttpServerLauncherTest {
    private static final StorageService storageService = new StorageService();
    private static final UserService userService = new UserService();
    private HttpServerLauncher server;
    private String token;
    private int testProductId;

    @BeforeEach
    void start() throws IOException {
        server = new HttpServerLauncher();
        server.start(8080);

        RestAssured.port = 8080;

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.defaultParser = Parser.JSON;

        testProductId = storageService.insertReturnId(
                new Product("точилка", 10, 20.0, "канцелярія")
        );
        userService.insert(new User("user", "user"));

        token = RestAssured.given()
                .contentType("application/json")
                .body("{\"username\":\"user\",\"password\":\"user\"}")
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @AfterEach
    void cleanUp() {
        storageService.deleteAll();
        userService.deleteAll();
        server.stop();
    }

    @Test
    void shouldReturn401LetInWithoutToken() {
        RestAssured.given()
                .expect()
                .statusCode(401)
                .when()
                .get("/products/" + testProductId);
    }

    @Test
    void shouldReturn401WithBadToken() {
        RestAssured.given()
                .header("Authorization", "Bearer abracadabra")
                .expect()
                .statusCode(401)
                .when()
                .get("/products/" + testProductId);
    }

    @Test
    void shouldGetProductById() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .expect()
                .statusCode(200)
                .body("name", CoreMatchers.is("точилка"))
                .when()
                .get("/products/" + testProductId);
    }

    @Test
    void shouldReturn404ForNonexistingProduct() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .expect()
                .statusCode(404)
                .when()
                .get("/products/888888");
    }

    @Test
    void shouldCreateProduct() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("{\"name\":\"хубабуба\",\"amount\":5,\"price\":50.0,\"category\":\"канцелярія\"}")
                .expect()
                .statusCode(201)
                .body("name", CoreMatchers.is("хубабуба"))
                .when()
                .put("/products");
    }

    @Test
    void shouldUpdateProduct() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("{\"name\":\"фарба\",\"amount\":5,\"price\":50.0,\"category\":\"канцелярія\"}")
                .expect()
                .statusCode(200)
                .body("name", CoreMatchers.is("фарба"))
                .when()
                .post("/products/" + testProductId);
    }

    @Test
    void shouldDeleteProduct() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .expect()
                .statusCode(200)
                .when()
                .delete("/products/" + testProductId);

        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .expect()
                .statusCode(404)
                .when()
                .get("/products/" + testProductId);
    }

    @Test
    void shouldReturn409WhenProductAlreadyExists() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("{\"name\":\"точилка\",\"amount\":5,\"price\":50.0,\"category\":\"канцелярія\"}")
                .expect()
                .statusCode(409)
                .when()
                .put("/products");
    }
}
