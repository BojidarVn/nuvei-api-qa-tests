package com.bojidar.nuvei.tests;

import com.bojidar.nuvei.base.BaseTest;
import com.bojidar.nuvei.models.CreateRepositoryRequestModel;
import com.bojidar.nuvei.testdata.RepositoryTestData;
import com.bojidar.nuvei.utils.Config;
import com.bojidar.nuvei.utils.RepositoryUtils;
import io.qameta.allure.*;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

@Epic("GitHub REST API")
@Feature("Repositories")
@Story("Negative repository creation scenarios")
public class CreateRepositoryNegativeTest extends BaseTest {

    private String createdRepoName;

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that repository creation fails with invalid authentication token")
    public void createRepositoryWithInvalidTokenShouldReturnUnauthorized() {
        CreateRepositoryRequestModel body = RepositoryTestData.validRepository();

        repositoryClient.createRepositoryWithInvalidToken(body)
                .then()
                .log().ifValidationFails()
                .statusCode(401)
                .body("message", equalTo("Bad credentials"));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that repository creation fails when required repository name is missing")
    public void createRepositoryWithoutNameShouldReturnValidationError() {
        requireAuthenticatedUser();

        CreateRepositoryRequestModel body = RepositoryTestData.withoutName();

        repositoryClient.createRepository(body)
                .then()
                .log().ifValidationFails()
                .statusCode(422)
                .body("message", equalTo("New repository name must not be blank"))
                .body("errors.field", hasItem("name"))
                .body("errors.code", hasItem("missing_field"));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that repository creation fails when repository name is empty")
    public void createRepositoryWithEmptyNameShouldReturnValidationError() {
        requireAuthenticatedUser();

        CreateRepositoryRequestModel body = RepositoryTestData.emptyName();

        repositoryClient.createRepository(body)
                .then()
                .log().ifValidationFails()
                .statusCode(422)
                .body("message", equalTo("New repository name must not be blank"))
                .body("errors.field", hasItem("name"))
                .body("errors.code", hasItem("missing_field"));
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that repository creation fails when repository name already exists")
    public void createRepositoryWithDuplicateNameShouldReturnValidationError() {
        requireAuthenticatedUser();

        String repoName = RepositoryTestData.randomRepoName();
        createdRepoName = repoName;

        CreateRepositoryRequestModel body = new CreateRepositoryRequestModel(
                repoName,
                RepositoryTestData.defaultDescription()
        );

        repositoryClient.createRepository(body)
                .then()
                .log().ifValidationFails()
                .statusCode(201);

        repositoryClient.createRepository(body)
                .then()
                .log().ifValidationFails()
                .statusCode(422)
                .body("message", equalTo("Repository creation failed."))
                .body("errors.field", hasItem("name"))
                .body("errors.message", hasItem(containsString("already exists")));
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that repository creation fails when the token does not have sufficient permissions")
    public void createRepositoryWithInsufficientPermissionsShouldReturnForbidden() {
        requireAuthenticatedUser();

        String limitedToken = Config.getLimitedToken();

        if (limitedToken == null) {
            throw new SkipException("GITHUB_LIMITED_TOKEN is not set");
        }

        CreateRepositoryRequestModel body = RepositoryTestData.validRepository();

        repositoryClient.createRepositoryWithToken(body, limitedToken)
                .then()
                .log().ifValidationFails()
                .statusCode(anyOf(is(403), is(404)))
                .body("message", not(blankOrNullString()));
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
