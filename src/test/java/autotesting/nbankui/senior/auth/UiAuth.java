package autotesting.nbankui.senior.auth;

import autotesting.nbankapi.iteration2.senior.auth.TokenStorage;
import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import com.codeborne.selenide.Selenide;

import static com.codeborne.selenide.Selenide.executeJavaScript;

public class UiAuth {
    private UiAuth() {
    }

    public static void authAsUser(String username, String password) {
        Selenide.open("/");
        String userAuthHeader = TokenStorage.getToken(username, password);
        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);
    }

    public static void authAsUser(CreateUserRequestDto user) {
        authAsUser(user.getUsername(), user.getPassword());
    }
}
