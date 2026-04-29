package com.bojidar.nuvei.base;

import com.bojidar.nuvei.api.RepositoryClient;
import com.bojidar.nuvei.utils.Config;
import io.restassured.RestAssured;
import io.restassured.config.LogConfig;
import io.restassured.specification.RequestSpecification;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected RequestSpecification requestSpec;
    protected RepositoryClient repositoryClient;
    protected String authenticatedUsername;

    @BeforeClass
    public void setup() {
        String token = Config.getOptionalToken();

        RestAssured.baseURI = "https://api.github.com";
        RestAssured.config = RestAssured.config()
                .logConfig(LogConfig.logConfig().blacklistHeader("Authorization"));

        requestSpec = RestAssured
                .given()
                .header("Accept", "application/vnd.github+json")
                .header("Content-Type", "application/json");

        if (token != null) {
            requestSpec.header("Authorization", "Bearer " + token);
        }

        repositoryClient = new RepositoryClient(requestSpec);

        if (token != null) {
            authenticatedUsername = repositoryClient.getAuthenticatedUser()
                    .then()
                    .log().ifValidationFails()
                    .statusCode(200)
                    .extract()
                    .path("login");
        }
    }

    protected void requireAuthenticatedUser() {
        if (authenticatedUsername == null || authenticatedUsername.isBlank()) {
            throw new SkipException("GITHUB_TOKEN is not set");
        }
    }
}
