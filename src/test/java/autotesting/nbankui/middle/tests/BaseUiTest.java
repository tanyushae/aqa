package autotesting.nbankui.middle.tests;

import autotesting.configs.Config;
import autotesting.nbankapi.iteration2.senior.auth.TokenStorage;
import autotesting.nbankapi.iteration2.senior.generators.RandomModelGenerator;
import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import autotesting.nbankapi.iteration2.senior.steps.AdminSteps;
import autotesting.nbankapi.iteration2.senior.tests.BaseTest;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.junit5.TextReportExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;

import static com.codeborne.selenide.Selenide.executeJavaScript;

@ExtendWith(TextReportExtension.class)
public class BaseUiTest extends BaseTest {
    protected static final String NONAME_TEXT = "Noname";
    protected static final String ZERO_BALANCE_UI = "0.00";

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = Config.getProperty("ui.remote");
        Configuration.baseUrl = Config.getProperty("ui.baseUrl");
        Configuration.browser = Config.getProperty("ui.browser");
        Configuration.browserSize = Config.getProperty("ui.browserSize");
        Configuration.browserCapabilities.setCapability("selenoid:options",
                Map.of("enableVNC", true, "enableLog", true));
        Configuration.reportsFolder = "target/selenide-reports";
        Configuration.screenshots = true;
        Configuration.savePageSource = true;
    }

    @AfterEach
    public void closeBrowser() {
        Selenide.closeWebDriver();
    }

    protected CreateUserRequestDto createUser() {
        CreateUserRequestDto user = RandomModelGenerator.generate(CreateUserRequestDto.class);
        AdminSteps.createUser(user);
        return user;
    }

    protected void authAsUser(String username, String password) {
        Selenide.open("/");
        String userAuthHeader = TokenStorage.getToken(username, password);
        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", userAuthHeader);
    }

    protected void authAsUser(CreateUserRequestDto user) {
        authAsUser(user.getUsername(), user.getPassword());
    }
}
