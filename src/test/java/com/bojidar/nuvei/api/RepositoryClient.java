package com.bojidar.nuvei.api;

import com.bojidar.nuvei.models.CreateRepositoryRequestModel;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class RepositoryClient {

    private final RequestSpecification requestSpec;

    public RepositoryClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    @Step("Create repository with authenticated user")
    public Response createRepository(CreateRepositoryRequestModel request) {

        return RestAssured.given()
                .spec(requestSpec)
                .body(request)
                .when()
                .post("/user/repos");
    }

    @Step("Create repository with invalid token")
    public Response createRepositoryWithInvalidToken(CreateRepositoryRequestModel request) {

        return createRepositoryWithToken(request, "invalid_token");
    }

    @Step("Create repository with custom token")
    public Response createRepositoryWithToken(CreateRepositoryRequestModel request, String token) {

        return givenWithToken(token)
                .body(request)
                .when()
                .post("/user/repos");
    }

    @Step("Get authenticated GitHub user")
    public Response getAuthenticatedUser() {

        return RestAssured.given()
                .spec(requestSpec)
                .when()
                .get("/user");
    }

    private RequestSpecification givenWithToken(String token) {

        return RestAssured.given()
                .baseUri(RestAssured.baseURI)
                .config(RestAssured.config)
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .header("Content-Type", "application/json");
    }
}
