package base;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

public class BaseTest {


    protected static final String BASE_URL = "https://demoqa.com";
    protected static String token;

    static {

        // Configuração inicial executada uma única vez
        RestAssured.baseURI = BASE_URL;
    }

    public RequestSpecification request() {
        return RestAssured.given()
                .header("Content-Type", "application/json");
    }

    public RequestSpecification requestWithAuth() {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token);
    }
}

