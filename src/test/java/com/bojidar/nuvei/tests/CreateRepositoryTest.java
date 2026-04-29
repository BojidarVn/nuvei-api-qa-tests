package com.bojidar.nuvei.tests;

import com.bojidar.nuvei.base.BaseTest;
import com.bojidar.nuvei.models.CreateRepositoryRequestModel;
import com.bojidar.nuvei.testdata.RepositoryTestData;
import com.bojidar.nuvei.utils.RepositoryUtils;
import io.qameta.allure.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

@Epic("GitHub REST API")
@Feature("Repositories")
public class CreateRepositoryTest extends BaseTest {

    private String createdRepoName;

    @Test
    @Story("Create repository")
    @Description("Verify that an authenticated user can create a GitHub repository successfully")
    public void createRepositorySuccessfully() {
        requireAuthenticatedUser();

        CreateRepositoryRequestModel body = RepositoryTestData.validRepository();
        String repoName = body.getName();
        createdRepoName = repoName;

        repositoryClient.createRepository(body)
                .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("name", equalTo(repoName))
                .body("description", equalTo(RepositoryTestData.defaultDescription()))
                .body("private", equalTo(false))
                .body("owner.login", equalTo(authenticatedUsername))
                .body("visibility", equalTo("public"));
    }

    @Test
    @Story("Create private repository")
    @Description("Verify that an authenticated user can create a private GitHub repository successfully")
    public void createPrivateRepositoryShouldSucceed() {
        requireAuthenticatedUser();

        CreateRepositoryRequestModel body = RepositoryTestData.privateRepository();
        String repoName = body.getName();
        createdRepoName = repoName;

        repositoryClient.createRepository(body)
                .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("name", equalTo(repoName))
                .body("description", equalTo(RepositoryTestData.defaultDescription()))
                .body("private", equalTo(true))
                .body("owner.login", equalTo(authenticatedUsername));
    }

    @AfterMethod(alwaysRun = true)
    @Step("Clean up created repository")
    public void cleanup() {
        if (createdRepoName != null) {
            RepositoryUtils.deleteRepository(requestSpec, authenticatedUsername, createdRepoName);
            createdRepoName = null;
        }
    }
}
