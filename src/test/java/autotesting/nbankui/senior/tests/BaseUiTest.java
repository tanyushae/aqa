package autotesting.nbankui.senior.tests;

import autotesting.configs.Config;
import autotesting.nbankapi.iteration2.senior.tests.BaseTest;
import autotesting.nbankui.senior.support.extensions.BrowserMatchExtension;
import autotesting.nbankui.senior.support.extensions.UserSessionExtension;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.junit5.TextReportExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;

@ExtendWith(TextReportExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(BrowserMatchExtension.class)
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
}
