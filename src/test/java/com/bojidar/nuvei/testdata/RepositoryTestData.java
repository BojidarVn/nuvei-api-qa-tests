package com.bojidar.nuvei.testdata;

import com.bojidar.nuvei.models.CreateRepositoryRequestModel;

public class RepositoryTestData {

    public static String randomRepoName() {
        return "repo-" + System.currentTimeMillis();
    }

    public static String defaultDescription() {
        return "Repository created via API test";
    }

    public static CreateRepositoryRequestModel validRepository() {
        return new CreateRepositoryRequestModel(
                randomRepoName(),
                defaultDescription()
        );
    }

    public static CreateRepositoryRequestModel withoutName() {
        return new CreateRepositoryRequestModel(
                null,
                defaultDescription()
        );
    }

    public static CreateRepositoryRequestModel emptyName() {
        return new CreateRepositoryRequestModel(
                "",
                defaultDescription()
        );
    }

    public static CreateRepositoryRequestModel privateRepository() {
        CreateRepositoryRequestModel model =
                new CreateRepositoryRequestModel(randomRepoName(), defaultDescription());
        model.setPrivate(true);
        return model;
    }
}
