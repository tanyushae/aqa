package autotesting.nbankui.senior.support.extensions;

import autotesting.nbankapi.iteration2.senior.generators.RandomModelGenerator;
import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import autotesting.nbankapi.iteration2.senior.steps.AdminSteps;
import autotesting.nbankui.senior.auth.UiAuth;
import autotesting.nbankui.senior.support.annotations.UserSession;
import autotesting.nbankui.senior.support.storage.SessionStorage;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.LinkedList;
import java.util.List;

public class UserSessionExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) {
        SessionStorage.clear();
        UserSession annotation = extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation != null) {
            int userCount = annotation.value();
            int authAsUser = annotation.auth();
            List<CreateUserRequestDto> users = new LinkedList<>();
            for (int i = 0; i < userCount; i++) {
                CreateUserRequestDto user = RandomModelGenerator.generate(CreateUserRequestDto.class);
                AdminSteps.createUser(user);
                users.add(user);
            }
            SessionStorage.addUsers(users);
            UiAuth.authAsUser(SessionStorage.getUser(authAsUser));
        }
    }
}
