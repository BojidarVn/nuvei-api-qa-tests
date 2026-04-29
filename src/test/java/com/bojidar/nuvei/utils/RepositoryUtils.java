package com.bojidar.nuvei.utils;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

public class RepositoryUtils {

    @Step("Delete repository: {repoName}")
    public static void deleteRepository(RequestSpecification requestSpec, String owner, String repoName) {
        RestAssured.given()
                .spec(requestSpec)
                .when()
                .delete("/repos/" + owner + "/" + repoName)
                .then()
                .log().ifValidationFails()
                .statusCode(anyOf(is(204), is(404)));
    }
}
